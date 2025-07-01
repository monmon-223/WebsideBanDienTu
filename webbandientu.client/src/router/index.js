import { createRouter, createWebHistory } from 'vue-router';
import axios from 'axios';


import TrangChu from '../pages/public/TrangChu.vue'
import ChiTietSanPham from '../pages/public/ChiTietSanPham.vue'
import LienHe from '../pages/public/LienHe.vue'
import DanhMuc from '../pages/public/DanhMuc.vue'

import DangNhap from '../pages/auth/DangNhap.vue'
import DangKy from '../pages/auth/DangKy.vue'
import Auth from '../pages/auth/Auth.vue'



import BangDieuKhien from '../pages/admin/BangDieuKhien.vue'
import QuanLySanPham from '../pages/admin/QuanLySanPham.vue'
import QuanLyDonHang from '../pages/admin/QuanLyDonHang.vue'


import XuLyDonHang from '../pages/nhanvien/XuLyDonHang.vue'
import HoTroKhachHang from '../pages/nhanvien/HoTroKhachHang.vue'


import DonHangCuaToi from '../pages/khachhang/DonHangCuaToi.vue'
import ThongTinCaNhan from '../pages/khachhang/ThongTinCaNhan.vue'
import GioHang from '../pages/khachhang/GioHang.vue'

const routes = [
  { path: '/', component: TrangChu },
  { path: '/san-pham/:id', component: ChiTietSanPham },
  { path: '/lien-he', component: LienHe },
  { path: '/danh-muc', component: DanhMuc },

 
  { path: '/auth', component: Auth },

  { path: '/admin', component: BangDieuKhien },
  { path: '/admin/san-pham', component: QuanLySanPham },
  { path: '/admin/don-hang', component: QuanLyDonHang },

  { path: '/nhan-vien/xu-ly-don-hang', component: XuLyDonHang },
  { path: '/nhan-vien/ho-tro', component: HoTroKhachHang },

  { path: '/don-hang', component: DonHangCuaToi },
  { path: '/thong-tin', component: ThongTinCaNhan },
  { path: '/gio-hang', component: GioHang },
  

  { path: '/:pathMatch(.*)*', redirect: '/' }, // fallback
]

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes,
})

export default router
