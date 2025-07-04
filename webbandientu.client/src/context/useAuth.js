import { ref } from 'vue';

const user = ref(JSON.parse(localStorage.getItem('user') || 'null'));

export function useAuth() {
  function login(userData) {
    user.value = userData;
    localStorage.setItem('user', JSON.stringify(userData));
  }

  function logout() {
    user.value = null;
    localStorage.removeItem('user');
    localStorage.removeItem('token');
    localStorage.removeItem('role');
    localStorage.removeItem('maTaiKhoan');
    window.location.reload();
  }

  return {
    user,
    login,
    logout,
  };
}


