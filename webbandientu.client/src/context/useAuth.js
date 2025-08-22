import { ref, computed } from 'vue';
import { parseJwt, isTokenExpired } from '@/context/jwtHelper';

const user = ref(JSON.parse(localStorage.getItem('user') || 'null'));
const token = ref(localStorage.getItem('token') || null);

export function useAuth() {
  function login(userData, tokenData) {
    user.value = userData;
    token.value = tokenData;

    localStorage.setItem('user', JSON.stringify(userData));
    if (tokenData) localStorage.setItem('token', tokenData);
  }

  function logout() {
    user.value = null;
    token.value = null;

    localStorage.removeItem('user');
    localStorage.removeItem('token');
    localStorage.removeItem('role');
    localStorage.removeItem('maTaiKhoan');
    // window.location.reload();
  }

  function updateUser(updatedData) {
    user.value = { ...user.value, ...updatedData };
    localStorage.setItem('user', JSON.stringify(user.value));
  }

  const isLoggedIn = computed(() => {
    if (!token.value) return false;
    if (isTokenExpired(token.value)) {
      logout(); // tự logout nếu token hết hạn
      return false;
    }
    return true;
  });

  const decodedToken = computed(() => {
    if (!token.value) return null;
    return parseJwt(token.value);
  });
  const decoded = parseJwt(token.value);
  // console.log("🎯 Payload từ token:", decoded);


  const userRole = computed(() => decodedToken.value?.role || null);

  return {
    user,
    role: userRole,
    token,
    isLoggedIn,
    userRole,
    login,
    logout,
    updateUser,
  };
}
