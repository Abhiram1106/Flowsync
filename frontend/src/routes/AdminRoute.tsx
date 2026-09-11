import { Outlet } from 'react-router-dom';
import { useAuthStore } from '../store/authStore';
import ForbiddenPage from '../pages/ForbiddenPage';
export function AdminRoute() {
  return useAuthStore((s) => s.user?.role) === 'ADMIN' ? <Outlet /> : <ForbiddenPage />;
}
