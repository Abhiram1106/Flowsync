import { useAuthStore } from '../store/authStore';
import { authApi } from '../api/auth';
import { queryClient } from '../api/queryClient';
export function useAuth() {
  const state = useAuthStore();
  return {
    ...state,
    logout: async () => {
      try {
        await authApi.logout();
      } finally {
        useAuthStore.getState().clear();
        await queryClient.cancelQueries();
        queryClient.clear();
      }
    },
  };
}
