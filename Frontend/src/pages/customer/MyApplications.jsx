import { useEffect, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { PageHeader, Card, Button, Spinner, EmptyState, StatusBadge } from '../../components/common/ui';
import { applicationApi } from '../../api/endpoints';
import { money, dateTime } from '../../utils/format';

export default function MyApplications() {
  const nav = useNavigate();
  const [apps, setApps] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    applicationApi.mine(0, 50).then((p) => setApps(p.content || [])).finally(() => setLoading(false));
  }, []);

  if (loading) return <Spinner />;

  return (
    <>
      <PageHeader title="My applications" subtitle="Track every application from draft to decision."
        actions={<Button onClick={() => nav('/app/applications/new')}>+ New application</Button>} />
      <Card pad={false}>
        {apps.length === 0 ? <div className="card-pad"><EmptyState icon="🗎" title="No applications yet"
          hint="Create your first application to get started." /></div> : (
          <div className="table-wrap">
            <table className="tbl">
              <thead><tr><th>Amount</th><th>Tenure</th><th>Purpose</th><th>Status</th><th>Created</th><th></th></tr></thead>
              <tbody>
                {apps.map((a) => (
                  <tr key={a.id}>
                    <td style={{ fontWeight: 600 }}>{money(a.requestedAmount)}</td>
                    <td>{a.requestedMonths} mo</td>
                    <td>{a.purpose}</td>
                    <td><StatusBadge status={a.status} /></td>
                    <td className="small muted">{dateTime(a.createdAt)}</td>
                    <td><Link to={`/app/applications/${a.id}`}>Open</Link></td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </Card>
    </>
  );
}
