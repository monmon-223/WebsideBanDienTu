
import { createRouter, createWebHistory } from 'vue-router';
import axios from 'axios';

import TrangChu from '../pages/public/TrangChu.vue';
import ChiTietSanPham from '../pages/public/ChiTietSanPham.vue';
import LienHe from '../pages/public/LienHe.vue';

import DangNhap from '../pages/auth/DangNhap.vue';
import DangKy from '../pages/auth/DangKy.vue';
import Auth from '../pages/auth/Auth.vue';
import SanPham from '../pages/admin/SanPham.vue';
import DanhMuc from '../pages/admin/DanhMucSanPham.vue';
import ThuongHieuSanPham from '../pages/admin/ThuongHieuSanPham.vue';
import ThongTinSanPham from '../pages/admin/ThongTinSanPham.vue';
import MediaSanPham from '../pages/admin/MediaSanPham.vue';
import DanhMucThongSo from '../pages/admin/DanhMucThongSo.vue';
import BangDieuKhien from '../pages/admin/BangDieuKhien.vue';
import ThongSoSanPham from '../pages/admin/ThongSoSanPham.vue';
import QuanLyDonHang from '../pages/admin/QuanLyDonHang.vue';
import QuanLyBanner from '../pages/admin/QuanLyBanner.vue';
import XuLyDonHang from '../pages/nhanvien/XuLyDonHang.vue';
import HoTroKhachHang from '../pages/nhanvien/HoTroKhachHang.vue';
import DonHangCuaToi from '../pages/khachhang/DonHangCuaToi.vue';
import ThongTinCaNhan from '../pages/khachhang/ThongTinCaNhan.vue';

const routes = [
  {
    path: '/',
    component: TrangChu,
    meta: { layout: 'public' }
  },
  {
    path: '/san-pham/:id',
    component: ChiTietSanPham,
    meta: { layout: 'public' }
  },
  {
    path: '/lien-he',
    component: LienHe,
    meta: { layout: 'public' }
  },
  {
    path: '/auth',
    component: Auth,
    meta: { layout: 'public' }
  },
  {
    path: '/dang-nhap',
    component: DangNhap,
    meta: { layout: 'public' }
  },
  {
    path: '/dang-ky',
    component: DangKy,
    meta: { layout: 'public' }
  },
  {
    path: '/admin',
    component: BangDieuKhien,
    meta: { layout: 'manager', requiresAuth: true }
  },
  {
    path: '/admin/thong-so-san-pham',
    component: ThongSoSanPham,
    meta: { layout: 'manager', requiresAuth: true }
  },
  {
    path: '/admin/don-hang',
    component: QuanLyDonHang,
    meta: { layout: 'manager', requiresAuth: true }
  },
  {
    path: '/admin/danh-muc',
    component: DanhMuc,
    meta: { layout: 'manager', requiresAuth: true }
  },
  {
    path: '/admin/thuong-hieu',
    component: ThuongHieuSanPham,
    meta: { layout: 'manager', requiresAuth: true }
  },
  {
    path: '/admin/san-pham',
    component: SanPham,
    meta: { layout: 'manager', requiresAuth: true }
  },
  {
    path: '/admin/media-san-pham',
    component: MediaSanPham,
    meta: { layout: 'manager', requiresAuth: true }
  },
  {
    path: '/admin/danh-muc-thong-so',
    component: DanhMucThongSo,
    meta: { layout: 'manager', requiresAuth: true }
  },
  {
    path: '/admin/banner',
    component: QuanLyBanner,
    meta: { layout: 'manager', requiresAuth: true }
  },
  {
    path: '/admin/thong-tin-san-pham',
    component: ThongTinSanPham,
    meta: { layout: 'manager', requiresAuth: true }
  },
  {
    path: '/nhan-vien/xu-ly-don-hang',
    component: XuLyDonHang,
    meta: { layout: 'manager', requiresAuth: true }
  },
  {
    path: '/nhan-vien/ho-tro',
    component: HoTroKhachHang,
    meta: { layout: 'manager', requiresAuth: true }
  },
  {
    path: '/khach-hang/don-hang',
    component: DonHangCuaToi,
    meta: { layout: 'public' }
  },
  {
    path: '/khach-hang/thong-tin',
    component: ThongTinCaNhan,
    meta: { layout: 'public' }
  },
  { path: '/:pathMatch(.*)*', redirect: '/' } // fallback
];

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes
});

router.beforeEach((to, from, next) => {
  const isAuthenticated = !!localStorage.getItem('token');
  if (to.meta.requiresAuth && !isAuthenticated) {
    next('/dang-nhap');
  } else if ((to.path === '/dang-nhap' || to.path === '/dang-ky') && isAuthenticated) {
    next('/admin');
  } else {
    next();
  }
});

export default router;

// import { createRouter, createWebHistory } from 'vue-router';
// import axios from 'axios';


// import TrangChu from '../pages/public/TrangChu.vue'
// import ChiTietSanPham from '../pages/public/ChiTietSanPham.vue'
// import LienHe from '../pages/public/LienHe.vue'

// import DangNhap from '../pages/auth/DangNhap.vue'
// import DangKy from '../pages/auth/DangKy.vue'
// import Auth from '../pages/auth/Auth.vue'
// import SanPham from '../pages/admin/SanPham.vue';
// import DanhMuc from '../pages/admin/DanhMucSanPham.vue'
// import ThuongHieuSanPham from '../pages/admin/ThuongHieuSanPham.vue';

// import ThongTinSanPham from '../pages/admin/ThongTinSanPham.vue';
// import MediaSanPham from '../pages/admin/MediaSanPham.vue';
// import DanhMucThongSo from '../pages/admin/DanhMucThongSo.vue';
// // import KhuyenMai from '../pages/admin/KhuyenMai.vue';
// import BangDieuKhien from '../pages/admin/BangDieuKhien.vue'
// import ThongSoSanPham from '../pages/admin/ThongSoSanPham.vue';
// import QuanLyDonHang from '../pages/admin/QuanLyDonHang.vue'
// import QuanLyBanner from '../pages/admin/QuanLyBanner.vue';
// import Sidebar from '../layouts/Sidebar.vue';
// import Quanlyheader from '../layouts/Quanlyheader.vue';
// import XuLyDonHang from '../pages/nhanvien/XuLyDonHang.vue'
// import HoTroKhachHang from '../pages/nhanvien/HoTroKhachHang.vue'


// import DonHangCuaToi from '../pages/khachhang/DonHangCuaToi.vue'
// import ThongTinCaNhan from '../pages/khachhang/ThongTinCaNhan.vue'

// const routes = [
//   { path: '/', component: TrangChu },
//   { path: '/san-pham/:id', component: ChiTietSanPham },
//   { path: '/lien-he', component: LienHe },

 
//   { path: '/auth', component: Auth },

//   { path: '/admin', component: BangDieuKhien },
// { path: '/admin/thong-so-san-pham', component: ThongSoSanPham },
//   { path: '/admin/don-hang', component: QuanLyDonHang },
//   { path: '/dang-nhap', component: DangNhap },

//   { path: '/admin/1', component: Sidebar },
//   { path: '/admin/2', component: Quanlyheader },
//   { path: '/admin/danh-muc', component: DanhMuc },
//   { path: '/admin/thuong-hieu', component: ThuongHieuSanPham },
//   // { path: '/admin/khuyen-mai', component: KhuyenMai },
//    { path: '/admin/san-pham', component: SanPham },
//    { path: '/admin/media-san-pham', component: MediaSanPham },
// { path: '/admin/danh-muc-thong-so', component: DanhMucThongSo },
// { path: '/admin/banner', component: QuanLyBanner },
//   { path: '/admin/thong-tin-san-pham', component: ThongTinSanPham },

//   { path: '/nhan-vien/xu-ly-don-hang', component: XuLyDonHang },
//   { path: '/nhan-vien/ho-tro', component: HoTroKhachHang },

//   { path: '/khach-hang/don-hang', component: DonHangCuaToi },
//   { path: '/khach-hang/thong-tin', component: ThongTinCaNhan },

//   { path: '/:pathMatch(.*)*', redirect: '/' }, // fallback
// ]

// const router = createRouter({
//   history: createWebHistory(import.meta.env.BASE_URL),
//   routes,
// })

// export default router


