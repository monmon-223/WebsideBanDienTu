<template>
  <Layout>
    <!-- Overlay loading -->
    <div
      v-if="loading"
      class="loading-overlay d-flex flex-column align-items-center justify-content-center"
    >
      <div class="ai-spinner mb-3"></div>
      <div class="loading-text">Đang xử lý<span class="loading-dots">...</span></div>
      <div class="loading-quote text-muted mt-2">⚡ Vui lòng chờ hệ thống kết nối!</div>
    </div>

    <!-- Auth UI -->
    <div class="auth-wrapper container py-5">
      <div class="auth-container">
        <!-- Header -->
        <div class="auth-header text-center mb-4">
          <h1 class="text-3xl fw-bold text-dark">
            {{ activeTab === 'login' ? 'Chào mừng bạn quay lại' : 'Tạo tài khoản mới tại' }}
            <span class="text-primary">TechStore</span>
          </h1>
          <p class="auth-subtitle mt-2 text-muted">
            {{
              activeTab === 'login'
                ? 'Vui lòng đăng nhập để tiếp tục mua sắm các sản phẩm điện tử chất lượng cao.'
                : 'Tạo tài khoản để nhận ưu đãi và trải nghiệm mua sắm tiện lợi.'
            }}
          </p>
        </div>

        <!-- Tabs -->
        <div class="auth-tabs d-flex justify-content-center mb-4">
          <button
            :class="['tab-button', activeTab === 'login' ? 'active' : '']"
            @click="activeTab = 'login'"
          >
            Đăng nhập
          </button>
          <button
            :class="['tab-button', activeTab === 'register' ? 'active' : '']"
            @click="activeTab = 'register'"
          >
            Đăng ký
          </button>
        </div>

        <!-- Form -->
        <component
          :is="activeTab === 'login' ? DangNhap : DangKy"
          @switch-tab="activeTab = $event"
          @loading="loading = $event"
        />

        <!-- SVG -->
        <div class="text-center mt-5">
          <svg width="200" height="100" viewBox="0 0 200 100" fill="none">
            <path
              d="M100 10C88.9543 10 80 18.9543 80 30C80 41.0457 88.9543 50 100 50C111.046 50 120 41.0457 120 30C120 18.9543 111.046 10 100 10Z"
              fill="#0d6efd"
              fill-opacity="0.1"
            />
            <path
              d="M100 20C94.4772 20 90 24.4772 90 30C90 35.5228 94.4772 40 100 40C105.523 40 110 35.5228 110 30C110 24.4772 105.523 20 100 20Z"
              fill="#0d6efd"
            />
            <path
              d="M60 70C60 58.9543 68.9543 50 80 50H120C131.046 50 140 58.9543 140 70V90H60V70Z"
              fill="#0d6efd"
              fill-opacity="0.1"
            />
            <path d="M20 80L40 40L60 80H20Z" fill="#198754" fill-opacity="0.2" />
            <path d="M140 80L160 40L180 80H140Z" fill="#198754" fill-opacity="0.2" />
          </svg>
        </div>
      </div>
    </div>
  </Layout>
</template>

<script setup>
import { ref, watchEffect } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import DangNhap from './DangNhap.vue';
import DangKy from './DangKy.vue';
import Layout from '../../layouts/Layout.vue';
import { useAuth } from '@/context/useAuth';

const { login } = useAuth();

const route = useRoute();
const router = useRouter();

const activeTab = ref('login');
const loading = ref(false);

// Đồng bộ tab theo query param
watchEffect(() => {
  const tab = route.query.tab;
  if (tab === 'login' || tab === 'register') {
    activeTab.value = tab;
  }
});
</script>

