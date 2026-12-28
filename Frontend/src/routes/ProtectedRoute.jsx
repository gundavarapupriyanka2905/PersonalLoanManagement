import { Navigate, useLocation } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { hasAny } from '../utils/roles';

export function ProtectedRoute({ children, roles }) {
  const { isAuthenticated, roles: userRoles } = useAuth();
  const location = useLocation();
  if (!isAuthenticated) return <Navigate to="/login" replace state={{ from: location }} />;
  if (roles && !hasAny(userRoles, ...roles)) return <Navigate to="/forbidden" replace />;
  return children;
}
