import { Link } from 'react-router-dom';
import AuthLayout from '../../layouts/AuthLayout';

export default function ForbiddenPage() {
  return (
    <AuthLayout>
      <h2>Access denied</h2>
      <p className="muted" style={{ margin: '10px 0 20px' }}>
        Your role does not have permission to view this page.</p>
      <Link to="/" className="btn btn-primary">Go to my workspace</Link>
    </AuthLayout>
  );
}
