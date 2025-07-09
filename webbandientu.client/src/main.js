import { createApp } from 'vue';
import App from './App.vue';
import router from './router';

import "bootstrap/dist/css/bootstrap.min.css";
import "bootstrap";

import Toast from "vue-toastification";
import "vue-toastification/dist/index.css";

import axios from 'axios';

// ✅ Thiết lập mặc định token cho mọi request
axios.defaults.headers.common['Authorization'] = 'Bearer ' + localStorage.getItem('token');

const toastOptions = {
  position: "bottom-right",
  timeout: 3000,
  closeOnClick: true,
  pauseOnHover: true,
  draggable: true,
  transitionDuration: 200,
  transition: "Vue-Toastification__fade",
  showCloseButtonOnHover: false,
  hideProgressBar: false,
  toastClassName: "custom-toast-no-bg",
  bodyClassName: "custom-toast-body-no-bg"
};

// ✅ Tạo app trước
const app = createApp(App);

// ✅ Cung cấp router để Toast và các component không thuộc route dùng được
app.provide('router', router); // 👈 Thêm dòng này

app.use(router);
app.use(Toast, toastOptions);

// ✅ Mount cuối cùng
app.mount('#app');
