<!-- src/components/TawkWidget.vue -->
<template>
  <!-- Không cần UI, chỉ để mount logic -->
  <div style="display:none"></div>
</template>

<script setup>
import { onMounted, onBeforeUnmount } from 'vue'

/** Giữ đồng bộ với phần bạn đang dùng */
const TAWK_PROPERTY_ID = '68a6217691c399191fe15a22'
const TAWK_WIDGET_ID   = '1j34f5eid'
const SCRIPT_ID        = 'tawk_script'

/** Trạng thái khung chat (mở/thu nhỏ) */
let isChatOpen = false

/** ====== Utils lấy user từ localStorage ====== */
function toAbsoluteUrl(path = '') {
  if (!path) return ''
  if (/^https?:\/\//i.test(path)) return path
  return `${window.location.origin}/${String(path).replace(/^\/+/, '')}`
}

function readLocalUser() {
  try {
    const raw = localStorage.getItem('user')
    if (!raw) return null
    const u = JSON.parse(raw)

    const rawPhone = (u.soDienThoai || u.phone || '').toString().trim()
    const phone = rawPhone.replace(/[^\d+]/g, '')

    const avatar = toAbsoluteUrl(u.anhDaiDien || u.avatar || '')

    return {
      name: (u.username || u.fullName || 'Khách TechStore').toString().trim(),
      email: (u.email || '').toString().trim(),
      phone,
      avatar,
      role: u.role || '',
      userId: u.maTaiKhoan || u.id || '',
      gioiTinh: (u.gioiTinh || u.gender || '').toString().trim()
    }
  } catch {
    return null
  }
}

const isValidEmail = (e) => !!e && /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(e)

/** Đẩy attributes + tags vào Tawk */
function applyTawkVisitor() {
  if (!window.Tawk_API || typeof window.Tawk_API.setAttributes !== 'function') return
  const u = readLocalUser()

  const attrs = { name: 'Khách TechStore' }
  if (u?.name) attrs.name = u.name
  if (isValidEmail(u?.email)) attrs.email = u.email
  if (u?.phone) {
    attrs.phone = u.phone
    attrs.soDienThoai = u.phone       // custom key để lọc trong dashboard
  }
  if (u?.userId) attrs.userId = u.userId
  if (u?.avatar) {
    attrs.avatar = u.avatar
    attrs.anhDaiDien = u.avatar       // custom key phụ
  }
  if (u?.gioiTinh) attrs.gioiTinh = u.gioiTinh
  if (u?.role) attrs.role = u.role

  window.Tawk_API.setAttributes(attrs, () => {})

  if (typeof window.Tawk_API.addTags === 'function') {
    const tags = ['source:web']
    if (u?.role)    tags.push(`role:${u.role}`)
    if (u?.gioiTinh)tags.push(`gender:${u.gioiTinh}`)
    if (u?.phone)   tags.push(`phone:${u.phone}`)
    if (u?.userId)  tags.push(`userId:${u.userId}`)
    if (u?.avatar)  tags.push('hasAvatar')
    window.Tawk_API.addTags(tags, () => {})
  }
}

/** Expose để sau login cập nhật lại dễ dàng */
window.__updateTawkVisitor = applyTawkVisitor

/** Theo dõi thay đổi localStorage key 'user' (login/logout/update) */
const onStorage = (e) => {
  if (e.key === 'user') applyTawkVisitor()
}

/** ====== Tawk script loader ====== */
function loadTawkScript() {
  if (document.getElementById(SCRIPT_ID)) return
  const s = document.createElement('script')
  s.id = SCRIPT_ID
  s.async = true
  s.src = `https://embed.tawk.to/${TAWK_PROPERTY_ID}/${TAWK_WIDGET_ID}`
  s.charset = 'UTF-8'
  s.setAttribute('crossorigin', '*')
  document.body.appendChild(s)
}

/** Lấy iframe chat của Tawk */
function getTawkIframe() {
  const scriptEl = document.getElementById(SCRIPT_ID)
  if (scriptEl && scriptEl.nextElementSibling instanceof HTMLIFrameElement) {
    return scriptEl.nextElementSibling
  }
  const iframes = Array.from(document.querySelectorAll('iframe'))
  return iframes.find(f => /tawk|chat/i.test(f.title || '') || /tawk/.test(f.src || '')) || null
}

/** Thu nhỏ chat nếu đang mở */
function minimizeChat() {
  if (isChatOpen && window.Tawk_API && typeof window.Tawk_API.minimize === 'function') {
    window.Tawk_API.minimize()
  }
}

/** Click/touch/pointer ngoài cửa sổ chat -> thu nhỏ */
function handleOutsidePointer(event) {
  if (!isChatOpen) return
  const iframe = getTawkIframe()
  if (!iframe) return

  // Nếu nhận pointer ngoài bounding box của iframe => minimize
  const rect = iframe.getBoundingClientRect()
  const { clientX: x, clientY: y } = event
  const inside = x >= rect.left && x <= rect.right && y >= rect.top && y <= rect.bottom
  if (!inside) minimizeChat()
}

function bindPointerListeners() {
  document.addEventListener('pointerdown', handleOutsidePointer, true)
}

function unbindPointerListeners() {
  document.removeEventListener('pointerdown', handleOutsidePointer, true)
}

/** 1) Helper: ép thu nhỏ ngay khi widget sẵn sàng */
function forceMinimizeOnLoad() {
  if (!window.Tawk_API || typeof window.Tawk_API.minimize !== 'function') return
  window.Tawk_API.minimize()
  // nudge lần 2 đề phòng auto-open từ trigger/restore state
  setTimeout(() => {
    try { window.Tawk_API.minimize() } catch {}
  }, 300)
}

onMounted(() => {
  loadTawkScript()


  window.Tawk_API = window.Tawk_API || {}
  window.Tawk_LoadStart = new Date()

// Khi widget load xong
  window.Tawk_API.onLoad = () => {
    bindPointerListeners()
    applyTawkVisitor()
    forceMinimizeOnLoad()  
  }
  // Đồng bộ trạng thái chat
  window.Tawk_API.onChatMaximized = () => { isChatOpen = true }
  window.Tawk_API.onChatMinimized = () => { isChatOpen = false }
  window.Tawk_API.onChatEnded     = () => { isChatOpen = false }


  const tryMinimize = setInterval(() => {
    if (window.Tawk_API && typeof window.Tawk_API.minimize === 'function') {
      forceMinimizeOnLoad()
      clearInterval(tryMinimize)
    }
  }, 100)
  setTimeout(() => clearInterval(tryMinimize), 3000) 
  


  // Fallback bind
  bindPointerListeners()

  // Nghe thay đổi user trong localStorage
  window.addEventListener('storage', onStorage)

  // Lần đầu mount cũng push info luôn (nếu script đã sẵn sàng)
  applyTawkVisitor()
})

onBeforeUnmount(() => {
  unbindPointerListeners()
  window.removeEventListener('storage', onStorage)
})
</script>
