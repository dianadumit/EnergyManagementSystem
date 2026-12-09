import { Navigate } from 'react-router-dom';
import { getRole, isLoggedIn } from './auth';

export default function RequireRole({ role, children }) {
  if (!isLoggedIn()) {
    return <Navigate to="/login" replace />;
  }

  const r = getRole();

  if (r !== role) {
    return <Navigate to="/" replace />;
  }

  return children;
}
