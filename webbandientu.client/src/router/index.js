import { createRouter, createWebHistory } from 'vue-router';
import Swal from 'sweetalert2';


// 🔹 Public pages
import TrangChu from '../pages/public/trangChu/TrangChu.vue';
import ChiTietSanPham from '../pages/public/ChiTietSanPham.vue';
import LienHe from '../pages/public/LienHe.vue';
import DanhMuc from '../pages/public/DanhMuc.vue';
import TimKiem from '../pages/public/TimKiem.vue';
import ChinhSachBaoHanh from '../pages/public/ChinhSachBaoHanh.vue';
import ChinhSachVanChuyen from '../pages/public/ChinhSachVanChuyen.vue';
import ChinhSachDoiTra from '../pages/public/ChinhSachDoiTra.vue';
import ChinhSachThanhToan from '../pages/public/ChinhSachThanhToan.vue';
import LienHeTrang from '../pages/public/LienHeTrang.vue';
import GopY from '../pages/public/GopY.vue';


// 🔹 Auth pages
import Auth from '../pages/auth/Auth.vue';
import DangNhap from '../pages/auth/DangNhap.vue';
import DangKy from '../pages/auth/DangKy.vue';
import QuenMatKhau from '../pages/auth/QuenMatKhau.vue';

// 🔹 Customer pages
import GioHang from '../pages/khachhang/GioHang.vue';
import ThanhToan from '../pages/khachhang/ThanhToan.vue';
import DonHangCuaToi from '../pages/khachhang/DonHangCuaToi.vue';
import ThongTinCaNhan from '../pages/khachhang/ThongTinCaNhan.vue';
import ThanhToanKetQua from '../pages/khachhang/ThanhToanKetQua.vue';

// 🔹 Admin pages
import BangDieuKhien from '../pages/admin/BangDieuKhien.vue';
import SanPham from '../pages/admin/SanPham.vue';
import QlDanhMuc from '../pages/admin/DanhMucSanPham.vue';
import ThuongHieuSanPham from '../pages/admin/ThuongHieuSanPham.vue';
import ThongTinSanPham from '../pages/admin/ThongTinSanPham.vue';
import MediaSanPham from '../pages/admin/MediaSanPham.vue';
import DanhMucThongSo from '../pages/admin/DanhMucThongSo.vue';
import ThongSoSanPham from '../pages/admin/ThongSoSanPham.vue';
import QuanLyDonHang from '../pages/admin/QuanLyDonHang.vue';
import QuanLyBanner from '../pages/admin/QuanLyBanner.vue';
import KhuyenMai from '../pages/admin/KhuyenMai.vue';
import DanhGia from '../pages/admin/DanhGia.vue';
import QuanLyTaiKhoan from '../pages/admin/QuanLyTaiKhoan.vue';
import ThongKe from '@/pages/admin/ThongKe.vue';

// 🔹 Staff pages
import XuLyDonHang from '../pages/nhanvien/XuLyDonHang.vue';
import HoTroKhachHang from '../pages/nhanvien/HoTroKhachHang.vue';

const routes = [
  // 🌟 Public
  { path: '/', component: TrangChu },
  { path: '/san-pham/:maSanPham', component: ChiTietSanPham, name: 'ChiTietSanPham' },
  { path: '/lien-he', component: LienHe },
  { path: '/gio-hang', component: GioHang },
  { path: '/thanh-toan', component: ThanhToan, meta: { layout: 'public' } },
  { path: '/auth', component: Auth },
  { path: '/dang-nhap', component: DangNhap },
  { path: '/dang-ky', component: DangKy },
  { path: '/quen-mat-khau', component: QuenMatKhau },
  
  { path: '/danh-muc', component: DanhMuc },
  { path: '/tim-kiem', component: TimKiem, meta: { layout: 'public' } },
  { path: '/chinh-sach-bao-hanh', component: ChinhSachBaoHanh },
  { path: '/chinh-sach-van-chuyen', component: ChinhSachVanChuyen },
  { path: '/chinh-sach-doi-tra', component: ChinhSachDoiTra },
  { path: '/chinh-sach-thanh-toan', component: ChinhSachThanhToan },
  { path: '/lien-he-trang', component: LienHeTrang },
  { path: '/gop-y', component: GopY },

  // 👤 Khách hàng
  {
    path: '/tai-khoan',
    component: ThongTinCaNhan,
    meta: { layout: 'public', requiresAuth: true, allowedRoles: ['KhachHang'] }
  },
  {
    path: '/khach-hang/don-hang',
    component: DonHangCuaToi,
    meta: { layout: 'public', requiresAuth: true, allowedRoles: ['KhachHang'] }
  },
  { 
    path: '/thanh-toan-ket-qua', 
    component: ThanhToanKetQua, 
    meta: { layout: 'public' } 
  },

  // 🛠 Admin
  { path: '/admin', component: BangDieuKhien, meta: { layout: 'Manager', requiresAuth: true, allowedRoles: ['QuanTri'] } },
  { path: '/admin/san-pham', component: SanPham, meta: { layout: 'Manager', requiresAuth: true, allowedRoles: ['QuanTri'] } },
  { path: '/admin/danh-muc', component: QlDanhMuc, meta: { layout: 'Manager', requiresAuth: true, allowedRoles: ['QuanTri'] } },
  { path: '/admin/thuong-hieu', component: ThuongHieuSanPham, meta: { layout: 'Manager', requiresAuth: true, allowedRoles: ['QuanTri'] } },
  { path: '/admin/thong-tin-san-pham', component: ThongTinSanPham, meta: { layout: 'Manager', requiresAuth: true, allowedRoles: ['QuanTri'] } },
  { path: '/admin/media-san-pham', component: MediaSanPham, meta: { layout: 'Manager', requiresAuth: true, allowedRoles: ['QuanTri'] } },
  { path: '/admin/danh-muc-thong-so', component: DanhMucThongSo, meta: { layout: 'Manager', requiresAuth: true, allowedRoles: ['QuanTri'] } },
  { path: '/admin/thong-so-san-pham', component: ThongSoSanPham, meta: { layout: 'Manager', requiresAuth: true, allowedRoles: ['QuanTri'] } },
  { path: '/admin/don-hang', component: QuanLyDonHang, meta: { layout: 'Manager', requiresAuth: true, allowedRoles: ['QuanTri'] } },
  { path: '/admin/banner', component: QuanLyBanner, meta: { layout: 'Manager', requiresAuth: true, allowedRoles: ['QuanTri'] } },
  { path: '/admin/khuyen-mai', component: KhuyenMai, meta: { layout: 'Manager', requiresAuth: true } },
  { path: '/admin/danh-gia', component: DanhGia, meta: { layout: 'Manager', requiresAuth: true } },
  { path: '/admin/tai-khoan', component: QuanLyTaiKhoan, meta: { layout: 'Manager', requiresAuth: true, allowedRoles: ['QuanTri'] } },
  { path: '/admin/thong-ke', component: ThongKe, meta: { layout: 'Manager', requiresAuth: true, allowedRoles: ['QuanTri'] } },

  // 👷 Nhân viên
  { path: '/nhan-vien/xu-ly-don-hang', component: XuLyDonHang, meta: { layout: 'Manager', requiresAuth: true, allowedRoles: ['NhanVien'] } },
  { path: '/nhan-vien/ho-tro', component: HoTroKhachHang, meta: { layout: 'Manager', requiresAuth: true, allowedRoles: ['NhanVien'] } },

  // 🚨 Fallback
  { path: '/:pathMatch(.*)*', redirect: '/' },
];

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes,
});

/**
 * 🌟 Global Guard: Xử lý bảo vệ route & role
 */
import { useToast } from "vue-toastification";
import { useAuth } from "@/context/useAuth";
import { parseJwt, isTokenExpired } from "@/context/jwtHelper";


const toast = useToast();


router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token');
  let role = null;

  if (token && !isTokenExpired(token)) {
    const decoded = parseJwt(token);
    role = decoded?.role;
  }

  // Nếu route yêu cầu login
  if (to.meta.requiresAuth) {
    if (!token || isTokenExpired(token)) {
      Swal.fire({
        icon: 'warning',
        title: 'Thông báo',
        text: 'Bạn cần đăng nhập để truy cập!',
        confirmButtonText: 'Đăng nhập ngay',
      }).then(() => {
        next('/auth?tab=login');
      });
      return;
    }

    if (to.meta.allowedRoles && !to.meta.allowedRoles.includes(role)) {
      // ✅ Quản trị: toàn quyền
      if (role === 'QuanTri') {
        return next();
      }

      // ✅ Nhân viên: giới hạn truy cập
      if (
        role === 'NhanVien' &&
        (to.path === '/admin/don-hang' || to.path === '/admin/danh-gia' || to.path === '/admin' || to.path === '/tai-khoan')
      ) {
        return next();
      }

<<<<<<< HEAD
      // Nhân viên: chỉ cho các trang thuộc /nhan-vien/*
      if (role === 'NhanVien') {
        if (to.path.startsWith('/nhan-vien')) {
          return next();
        }
        // Nếu không phải trang /nhan-vien thì chuyển hướng đúng về nhân viên
        Swal.fire({
          icon: 'error',
          title: 'Không có quyền',
          text: 'Bạn không có quyền truy cập trang này!',
          confirmButtonText: 'Trang của nhân viên',
        }).then(() => {
          next('/admin');
        });
        return;
      }

      // Các role khác thì chặn
=======
      // ❌ Còn lại: chặn, không redirect về trang chủ
>>>>>>> 26026e85e645973f7d6707227478b0175e1e58e0
      Swal.fire({
        icon: 'error',
        title: 'Không có quyền',
        text: 'Bạn không có quyền truy cập trang này!',
<<<<<<< HEAD
        confirmButtonText: 'Về trang chủ',
=======
        confirmButtonText: 'Đóng'
>>>>>>> 26026e85e645973f7d6707227478b0175e1e58e0
      }).then(() => {
        next(false); // Dừng lại, không chuyển trang
      });
      return;
    }
  }

<<<<<<< HEAD


  // Nếu đã login mà cố vào trang auth
  if ((to.fullPath.includes('/auth') || to.path === '/dang-ky' || to.path === '/dang-nhap') && token && !isTokenExpired(token)) {
    if (role === 'QuanTri') return next('/admin');
    if (role === 'NhanVien') return next('/admin');
    if (role === 'KhachHang') return next('/');
  }

=======
>>>>>>> 26026e85e645973f7d6707227478b0175e1e58e0
  next();
});

export default router;
