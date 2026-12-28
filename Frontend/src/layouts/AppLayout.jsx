import { useEffect, useState } from 'react';
import { NavLink, Outlet, useLocation, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { isStaff, hasAny, roleLabel } from '../utils/roles';
import { notificationApi } from '../api/endpoints';
import { apiError } from '../api/client';
import { useToast } from '../components/common/Toast';

function navForRoles(roles) {
  if (!isStaff(roles)) {
    return [
      { to: '/app', label: 'Dashboard', ic: '▦', end: true },
      { to: '/app/applications', label: 'My Applications', ic: '🗎' },
      { to: '/app/products', label: 'Loan Products', ic: '🏷' },
      { to: '/app/loans', label: 'My Loans', ic: '₹' },
      { to: '/app/profile', label: 'My Profile', ic: '☺' },
    ];
  }
  const items = [{ to: '/staff', label: 'Dashboard', ic: '▦', end: true }];
  if (hasAny(roles, 'LOAN_OFFICER', 'CREDIT_ANALYST', 'LOAN_APPROVER', 'ADMIN'))
    items.push({ to: '/staff/queue', label: 'Application Queue', ic: '🗂' });
  if (hasAny(roles, 'DOCUMENT_VERIFIER', 'ADMIN'))
    items.push({ to: '/staff/documents', label: 'Document Queue', ic: '📄' });
  if (hasAny(roles, 'FINANCE_OFFICER', 'ADMIN')) {
    items.push({ to: '/staff/finance', label: 'Disbursement', ic: '💸' });
    items.push({ to: '/staff/overdue', label: 'Overdue', ic: '⏰' });
  }
  if (hasAny(roles, 'ADMIN')) {
    items.push({ to: '/admin/products', label: 'Products', ic: '🏷' });
    items.push({ to: '/admin/users', label: 'Staff Users', ic: '👥' });
    items.push({ to: '/admin/audit', label: 'Audit Log', ic: '🛡' });
  }
  return items;
}

export default function AppLayout() {
  const { user, roles, logout } = useAuth();
  const nav = useNavigate();
  const location = useLocation();
  const toast = useToast();
  const [unread, setUnread] = useState(0);
  const [notificationRevision, setNotificationRevision] = useState(0);
  const staff = isStaff(roles);
  const items = navForRoles(roles);

  useEffect(() => {
    let active = true;
    if (!staff) {
      notificationApi.unread().then((r) => {
        if (active) setUnread(r.unread);
      }).catch((err) => {
        if (active) toast.error(apiError(err, 'Could not load unread notification count.'));
      });
    }
    return () => { active = false; };
  }, [staff, location.pathname, notificationRevision]);

  const initials = (user?.email || '?').slice(0, 2).toUpperCase();
  const primaryRole = roleLabel(roles[0]);

  async function handleLogout() {
    await logout();
    nav('/login', { replace: true });
  }

  return (
    <div className="app-shell">
      <aside className="sidebar">
        <div className="logo">● PLMS<small>{staff ? 'Staff workspace' : 'Customer portal'}</small></div>
        {items.map((it) => (
          <NavLink key={it.to} to={it.to} end={it.end}
            className={({ isActive }) => `nav-item ${isActive ? 'active' : ''}`}>
            <span className="ic">{it.ic}</span>{it.label}
          </NavLink>
        ))}
        <div style={{ marginTop: 'auto' }}>
          <button className="nav-item" onClick={handleLogout}><span className="ic">⎋</span>Sign out</button>
        </div>
      </aside>
      <div className="main">
        <header className="topbar">
          <div className="crumbs">{primaryRole} workspace</div>
          <div className="right">
            {!staff && (
              <button className="bell" title="Notifications" onClick={() => nav('/app')}>
                🔔{unread > 0 && <span className="dot">{unread}</span>}
              </button>
            )}
            <div className="avatar" title={user?.email}>{initials}</div>
          </div>
        </header>
        <div className="content"><Outlet context={{ refreshNotifications: () => setNotificationRevision((n) => n + 1) }} /></div>
      </div>
    </div>
  );
}
