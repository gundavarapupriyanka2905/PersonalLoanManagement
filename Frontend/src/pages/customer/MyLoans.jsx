import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { PageHeader, Card, Spinner, EmptyState, StatusBadge } from '../../components/common/ui';
import { loanAccountApi } from '../../api/endpoints';
import { money } from '../../utils/format';

export default function MyLoans() {
  const [accounts, setAccounts] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    loanAccountApi.mine().then(setAccounts).catch(() => setAccounts([])).finally(() => setLoading(false));
  }, []);

  if (loading) return <Spinner />;

  return (
    <>
      <PageHeader title="My loans" subtitle="Your active and closed loan accounts." />
      {accounts.length === 0 ? <Card><EmptyState icon="₹" title="No loans yet"
        hint="Approved and disbursed applications appear here as loan accounts." /></Card> : (
        <div className="grid cols-2">
          {accounts.map((a) => (
            <Card key={a.id}>
              <div className="spread" style={{ marginBottom: 10 }}>
                <div style={{ fontWeight: 700 }}>{money(a.principal)}</div>
                <StatusBadge status={a.status} />
              </div>
              <div className="small muted">Monthly EMI {money(a.monthlyEmi)} · {a.tenureMonths} months · {Number(a.annualRate)}% p.a.</div>
              <div className="divider" />
              <div className="spread">
                <div><div className="small muted">Outstanding</div><div style={{ fontWeight: 700 }}>{money(a.outstandingBalance)}</div></div>
                <Link to={`/app/loans/${a.id}`} className="btn btn-ghost btn-sm">View schedule</Link>
              </div>
            </Card>
          ))}
        </div>
      )}
    </>
  );
}
