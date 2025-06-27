import { createRouter, createWebHistory } from 'vue-router';
import axios from 'axios';


import TrangChu from '../pages/public/TrangChu.vue'
import ChiTietSanPham from '../pages/public/ChiTietSanPham.vue'
import LienHe from '../pages/public/LienHe.vue'

import DangNhap from '../pages/auth/DangNhap.vue'
import DangKy from '../pages/auth/DangKy.vue'


import BangDieuKhien from '../pages/admin/BangDieuKhien.vue'
import QuanLySanPham from '../pages/admin/QuanLySanPham.vue'
import QuanLyDonHang from '../pages/admin/QuanLyDonHang.vue'


import XuLyDonHang from '../pages/nhanvien/XuLyDonHang.vue'
import HoTroKhachHang from '../pages/nhanvien/HoTroKhachHang.vue'


import DonHangCuaToi from '../pages/khachhang/DonHangCuaToi.vue'
import ThongTinCaNhan from '../pages/khachhang/ThongTinCaNhan.vue'

const routes = [
  { path: '/', component: TrangChu },
  { path: '/san-pham/:id', component: ChiTietSanPham },
  { path: '/lien-he', component: LienHe },

  { path: '/dang-nhap', component: DangNhap },
  { path: '/dang-ky', component: DangKy },

  { path: '/admin', component: BangDieuKhien },
  { path: '/admin/san-pham', component: QuanLySanPham },
  { path: '/admin/don-hang', component: QuanLyDonHang },

  { path: '/nhan-vien/xu-ly-don-hang', component: XuLyDonHang },
  { path: '/nhan-vien/ho-tro', component: HoTroKhachHang },

  { path: '/khach-hang/don-hang', component: DonHangCuaToi },
  { path: '/khach-hang/thong-tin', component: ThongTinCaNhan },

  { path: '/:pathMatch(.*)*', redirect: '/' }, // fallback
]

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes,
})

export default router
