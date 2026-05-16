import { Navigate } from 'react-router-dom';

export default function ProtectedRoute({ requiredRole, children }) {
  const token = localStorage.getItem('token');
  const role = localStorage.getItem('role');

  if (!token || role !== requiredRole) {
    return <Navigate to="/login" replace />;
  }

  return children;
}
