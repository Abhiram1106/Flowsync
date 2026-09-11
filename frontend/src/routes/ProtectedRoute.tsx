import { Navigate, Outlet, useLocation } from 'react-router-dom';
import { useAuthStore } from '../store/authStore';
import { LoadingSkeleton } from '../components/common/DataStates';
export function ProtectedRoute() {
  const { ready, user } = useAuthStore();
  const location = useLocation();
  if (!ready) return <LoadingSkeleton />;
  return user ? (
    <Outlet />
  ) : (
    <Navigate
      replace
      to={'/login?next=' + encodeURIComponent(location.pathname + location.search)}
    />
  );
}
