import { createRouter, createWebHistory } from 'vue-router'

// 🟢 Public
import TrangChu from '../pages/public/TrangChu.vue'
import ChiTietSanPham from '../pages/public/ChiTietSanPham.vue'
import LienHe from '../pages/public/LienHe.vue'
import DanhMuc from '../pages/public/DanhMuc.vue'

// 🟢 Auth
import Auth from '../pages/auth/Auth.vue'

// 🟢 Admin
import BangDieuKhien from '../pages/admin/BangDieuKhien.vue'
import SanPham from '../pages/admin/SanPham.vue'
import DanhMucSanPham from '../pages/admin/DanhMucSanPham.vue'
import ThuongHieuSanPham from '../pages/admin/ThuongHieuSanPham.vue'
import ThongTinSanPham from '../pages/admin/ThongTinSanPham.vue'
import MediaSanPham from '../pages/admin/MediaSanPham.vue'
import DanhMucThongSo from '../pages/admin/DanhMucThongSo.vue'
import ThongSoSanPham from '../pages/admin/ThongSoSanPham.vue'
import QuanLyDonHang from '../pages/admin/QuanLyDonHang.vue'

// 🟢 Nhân viên
import XuLyDonHang from '../pages/nhanvien/XuLyDonHang.vue'
import HoTroKhachHang from '../pages/nhanvien/HoTroKhachHang.vue'

// 🟢 Khách hàng
import DonHangCuaToi from '../pages/khachhang/DonHangCuaToi.vue'
import ThongTinCaNhan from '../pages/khachhang/ThongTinCaNhan.vue'
import GioHang from '../pages/khachhang/GioHang.vue'

const routes = [
  // 🌟 Public
  { path: '/', component: TrangChu },
  { path: '/san-pham/:id', component: ChiTietSanPham },
  { path: '/lien-he', component: LienHe },
  { path: '/danh-muc', component: DanhMuc },

  // 🌟 Auth
  { path: '/auth', component: Auth },

  // 🌟 Admin
  { path: '/admin', component: BangDieuKhien },
  { path: '/admin/san-pham', component: SanPham },
  { path: '/admin/danh-muc', component: DanhMucSanPham },
  { path: '/admin/thuong-hieu', component: ThuongHieuSanPham },
  { path: '/admin/thong-tin-san-pham', component: ThongTinSanPham },
  { path: '/admin/media-san-pham', component: MediaSanPham },
  { path: '/admin/danh-muc-thong-so', component: DanhMucThongSo },
  { path: '/admin/thong-so-san-pham', component: ThongSoSanPham },
  { path: '/admin/don-hang', component: QuanLyDonHang },

  // 🌟 Nhân viên
  { path: '/nhan-vien/xu-ly-don-hang', component: XuLyDonHang },
  { path: '/nhan-vien/ho-tro', component: HoTroKhachHang },

  // 🌟 Khách hàng
  { path: '/don-hang', component: DonHangCuaToi },
  { path: '/thong-tin', component: ThongTinCaNhan },
  { path: '/gio-hang', component: GioHang },

  // 🌟 Fallback
  { path: '/:pathMatch(.*)*', redirect: '/' },
]

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes,
})

export default router
