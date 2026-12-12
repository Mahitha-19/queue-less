import { Navigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export default function ProtectedRoute({ role, children }) {
  const { isAuthenticated, role: userRole } = useAuth();

  if (!isAuthenticated) {
    return <Navigate to={role === 'CLINIC_OWNER' ? '/owner/login' : '/patient/login'} replace />;
  }
  if (userRole !== role) return <Navigate to="/" replace />;
  return children;
}