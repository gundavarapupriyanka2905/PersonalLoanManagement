import { Navigate, Route, Routes } from 'react-router-dom';
import { useAuth } from './context/AuthContext';
import { isStaff } from './utils/roles';
import { ProtectedRoute } from './routes/ProtectedRoute';
import AppLayout from './layouts/AppLayout';
import DocumentViewer from './pages/DocumentViewer';

import LoginPage from './pages/auth/LoginPage';
import RegisterPage from './pages/auth/RegisterPage';
import ForgotPasswordPage from './pages/auth/ForgotPasswordPage';
import ForbiddenPage from './pages/auth/ForbiddenPage';

import CustomerDashboard from './pages/customer/CustomerDashboard';
import MyApplications from './pages/customer/MyApplications';
import NewApplication from './pages/customer/NewApplication';
import ApplicationDetail from './pages/customer/ApplicationDetail';
import Products from './pages/customer/Products';
import ProductDetails from './pages/customer/ProductDetails';
import MyLoans from './pages/customer/MyLoans';
import LoanDetail from './pages/customer/LoanDetail';
import Profile from './pages/customer/Profile';

import StaffDashboard from './pages/staff/StaffDashboard';
import ReviewQueue from './pages/staff/ReviewQueue';
import ApplicationWorkspace from './pages/staff/ApplicationWorkspace';
import DocumentQueue from './pages/staff/DocumentQueue';
import FinanceWorkbench from './pages/staff/FinanceWorkbench';
import OverduePage from './pages/staff/OverduePage';
import AdminProducts from './pages/staff/AdminProducts';
import AdminUsers from './pages/staff/AdminUsers';
import AuditPage from './pages/staff/AuditPage';

const STAFF = ['LOAN_OFFICER', 'CREDIT_ANALYST', 'DOCUMENT_VERIFIER', 'LOAN_APPROVER', 'FINANCE_OFFICER', 'ADMIN'];

function Landing() {
  const { isAuthenticated, roles } = useAuth();
  if (!isAuthenticated) return <Navigate to="/login" replace />;
  return <Navigate to={isStaff(roles) ? '/staff' : '/app'} replace />;
}

export default function App() {
  return (
    <Routes>
      <Route path="/" element={<Landing />} />
      <Route path="/login" element={<LoginPage />} />
      <Route path="/register" element={<RegisterPage />} />
      <Route path="/forgot-password" element={<ForgotPasswordPage />} />
      <Route path="/forbidden" element={<ForbiddenPage />} />
      <Route path="/documents/:id/view" element={<ProtectedRoute><DocumentViewer /></ProtectedRoute>} />

      <Route element={<ProtectedRoute roles={['CUSTOMER']}><AppLayout /></ProtectedRoute>}>
        <Route path="/app" element={<CustomerDashboard />} />
        <Route path="/app/applications" element={<MyApplications />} />
        <Route path="/app/applications/new" element={<NewApplication />} />
        <Route path="/app/applications/:id" element={<ApplicationDetail />} />
        <Route path="/app/products" element={<Products />} />
        <Route path="/app/products/:id" element={<ProductDetails />} />
        <Route path="/app/loans" element={<MyLoans />} />
        <Route path="/app/loans/:id" element={<LoanDetail />} />
        <Route path="/app/profile" element={<Profile />} />
      </Route>

      <Route element={<ProtectedRoute roles={STAFF}><AppLayout /></ProtectedRoute>}>
        <Route path="/staff" element={<StaffDashboard />} />
        <Route path="/staff/queue" element={<ReviewQueue />} />
        <Route path="/staff/applications/:id" element={<ApplicationWorkspace />} />
        <Route path="/staff/documents" element={<DocumentQueue />} />
        <Route path="/staff/finance" element={<FinanceWorkbench />} />
        <Route path="/staff/overdue" element={<OverduePage />} />
        <Route path="/admin/products" element={<AdminProducts />} />
        <Route path="/admin/users" element={<AdminUsers />} />
        <Route path="/admin/audit" element={<AuditPage />} />
      </Route>

      <Route path="*" element={<Landing />} />
    </Routes>
  );
}
