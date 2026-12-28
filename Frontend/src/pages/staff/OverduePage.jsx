import { useEffect, useState } from 'react';
import { PageHeader, Card, Spinner, EmptyState } from '../../components/common/ui';
import { loanAccountApi } from '../../api/endpoints';
import { money, date } from '../../utils/format';

export default function OverduePage() {
  const [rows, setRows] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => { loanAccountApi.overdue().then(setRows).catch(() => setRows([])).finally(() => setLoading(false)); }, []);
  if (loading) return <Spinner />;

  return (
    <>
      <PageHeader title="Overdue installments" subtitle="Installments past their due date across active loans." />
      <Card pad={false}>
        {rows.length === 0 ? <div className="card-pad"><EmptyState icon="✅" title="No overdue installments" /></div> : (
          <div className="table-wrap">
            <table className="tbl">
              <thead><tr><th>Loan account</th><th>Installment</th><th>Due date</th><th>Amount due</th><th>Days overdue</th></tr></thead>
              <tbody>
                {rows.map((r, i) => (
                  <tr key={i}>
                    <td className="small muted">{r.loanAccountId.slice(0, 8)}</td>
                    <td>#{r.installmentNo}</td>
                    <td>{date(r.dueDate)}</td>
                    <td style={{ fontWeight: 600 }}>{money(r.totalDue)}</td>
                    <td><span className="badge err">{r.daysOverdue} days</span></td>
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
