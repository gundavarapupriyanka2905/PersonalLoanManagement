import { useEffect, useState } from 'react';
import { Link, useNavigate, useOutletContext } from 'react-router-dom';
import { PageHeader, Card, Button, Spinner, EmptyState, StatusBadge } from '../../components/common/ui';
import { applicationApi, notificationApi } from '../../api/endpoints';
import { money, dateTime } from '../../utils/format';
import { apiError } from '../../api/client';
import { useToast } from '../../components/common/Toast';

export default function CustomerDashboard() {
  const nav = useNavigate();
  const { refreshNotifications } = useOutletContext();
  const toast = useToast();
  const [summary, setSummary] = useState(null);
  const [apps, setApps] = useState([]);
  const [notes, setNotes] = useState([]);
  const [loading, setLoading] = useState(true);
  const [markingRead, setMarkingRead] = useState(false);

  useEffect(() => {
    Promise.all([
      applicationApi.summary().catch(() => ({ total: 0, draft: 0, submitted: 0, underReview: 0, approved: 0, active: 0 })),
      applicationApi.mine(0, 5).catch(() => ({ content: [] })),
      notificationApi.mine().catch(() => []),
    ]).then(([s, a, n]) => { setSummary(s); setApps(a.content || []); setNotes(n.slice(0, 5)); })
      .finally(() => setLoading(false));
  }, []);

  async function markRead(id) {
    setMarkingRead(true);
    try {
      await notificationApi.markRead(id);
      setNotes((ns) => ns.map((x) => x.id === id ? { ...x, read: true } : x));
      refreshNotifications();
    } catch (err) {
      toast.error(apiError(err, 'Could not mark notification as read.'));
    } finally {
      setMarkingRead(false);
    }
  }

  if (loading) return <Spinner />;

  return (
    <>
      <PageHeader title="Welcome back" subtitle="Here is a snapshot of your loan activity."
        actions={<Button onClick={() => nav('/app/applications/new')}>+ New application</Button>} />

      <div className="grid cols-4" style={{ marginBottom: 18 }}>
        <div className="stat"><div className="label">Total applications</div><div className="value">{summary.total}</div></div>
        <div className="stat"><div className="label">In review</div><div className="value">{summary.underReview + summary.submitted}</div></div>
        <div className="stat"><div className="label">Approved</div><div className="value">{summary.approved}</div></div>
        <div className="stat"><div className="label">Active loans</div><div className="value">{summary.active}</div></div>
      </div>

      <div className="grid cols-2">
        <Card title="Recent applications" actions={<Link to="/app/applications" className="small">View all</Link>}>
          {apps.length === 0 ? <EmptyState icon="🗎" title="No applications yet" hint="Start one to see it here." />
            : apps.map((a) => (
              <div key={a.id} className="spread" style={{ padding: '10px 0', borderBottom: '1px solid var(--line)' }}>
                <div>
                  <div style={{ fontWeight: 600 }}>{money(a.requestedAmount)} · {a.requestedMonths} mo</div>
                  <div className="small muted">{a.purpose} · {dateTime(a.createdAt)}</div>
                </div>
                <div className="row">
                  <StatusBadge status={a.status} />
                  <Link to={`/app/applications/${a.id}`} className="small">Open</Link>
                </div>
              </div>
            ))}
        </Card>

        <Card title="Notifications">
          {notes.length === 0 ? <EmptyState icon="🔔" title="You're all caught up" />
            : notes.map((n) => (
              <div key={n.id} className="spread" style={{ padding: '10px 0', borderBottom: '1px solid var(--line)' }}>
                <div>
                  <div style={{ fontWeight: n.read ? 500 : 700 }}>{n.title}</div>
                  <div className="small muted">{n.message}</div>
                </div>
                {!n.read && <Button variant="ghost" size="sm" disabled={markingRead} onClick={() => markRead(n.id)}>Mark read</Button>}
              </div>
            ))}
        </Card>
      </div>
    </>
  );
}
