import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { PageHeader, Card, Spinner } from '../../components/common/ui';
import { applicationApi, documentApi, loanAccountApi } from '../../api/endpoints';
import { useAuth } from '../../context/AuthContext';
import { hasAny, roleLabel } from '../../utils/roles';

export default function StaffDashboard() {
  const { roles } = useAuth();
  const nav = useNavigate();
  const [stats, setStats] = useState(null);

  useEffect(() => {
    const jobs = {
      submitted: applicationApi.queue('SUBMITTED', 0, 1).then((r) => r.totalElements).catch(() => 0),
      review: applicationApi.queue('UNDER_REVIEW', 0, 1).then((r) => r.totalElements).catch(() => 0),
      approved: applicationApi.queue('APPROVED', 0, 1).then((r) => r.totalElements).catch(() => 0),
      docs: documentApi.queue('PENDING_REVIEW', 0, 1).then((r) => r.totalElements).catch(() => 0),
      overdue: hasAny(roles, 'FINANCE_OFFICER', 'ADMIN') ? loanAccountApi.overdue().then((r) => r.length).catch(() => 0) : Promise.resolve(0),
    };
    Promise.all(Object.values(jobs)).then(([submitted, review, approved, docs, overdue]) =>
      setStats({ submitted, review, approved, docs, overdue }));
  }, [roles]);

  if (!stats) return <Spinner />;

  const tiles = [];
  if (hasAny(roles, 'LOAN_OFFICER', 'CREDIT_ANALYST', 'ADMIN'))
    tiles.push({ label: 'New submissions', value: stats.submitted, to: '/staff/queue' });
  if (hasAny(roles, 'LOAN_OFFICER', 'CREDIT_ANALYST', 'LOAN_APPROVER', 'ADMIN'))
    tiles.push({ label: 'Under review', value: stats.review, to: '/staff/queue' });
  if (hasAny(roles, 'DOCUMENT_VERIFIER', 'ADMIN'))
    tiles.push({ label: 'Documents pending', value: stats.docs, to: '/staff/documents' });
  if (hasAny(roles, 'FINANCE_OFFICER', 'ADMIN')) {
    tiles.push({ label: 'Awaiting funding', value: stats.approved, to: '/staff/finance' });
    tiles.push({ label: 'Overdue installments', value: stats.overdue, to: '/staff/overdue' });
  }

  return (
    <>
      <PageHeader title={`${roleLabel(roles[0])} dashboard`} subtitle="Your work queues at a glance." />
      <div className="grid cols-4">
        {tiles.map((t) => (
          <div key={t.label} className="stat" style={{ cursor: 'pointer' }} onClick={() => nav(t.to)}>
            <div className="label">{t.label}</div>
            <div className="value">{t.value}</div>
            <div className="hint">Open queue →</div>
          </div>
        ))}
      </div>
      <div style={{ height: 18 }} />
      <Card title="Working in PLMS">
        <p className="muted small">Pick a queue from the sidebar. Open an application to review eligibility and credit,
          record a recommendation, or make a decision. Maker-checker prevents the same person from recommending and approving.</p>
      </Card>
    </>
  );
}
