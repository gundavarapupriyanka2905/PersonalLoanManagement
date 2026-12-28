import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { PageHeader, Card, Spinner, EmptyState, StatusBadge, Select, Field } from '../../components/common/ui';
import { applicationApi } from '../../api/endpoints';
import { money, dateTime } from '../../utils/format';

const STATUSES = ['SUBMITTED', 'UNDER_REVIEW', 'RETURNED_FOR_CORRECTION', 'APPROVED', 'REJECTED'];

export default function ReviewQueue() {
  const nav = useNavigate();
  const [status, setStatus] = useState('SUBMITTED');
  const [rows, setRows] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    setLoading(true);
    applicationApi.queue(status, 0, 50).then((r) => setRows(r.content || [])).finally(() => setLoading(false));
  }, [status]);

  return (
    <>
      <PageHeader title="Application queue" subtitle="Prioritise and work applications by status." />
      <Card pad={false}>
        <div className="card-pad" style={{ maxWidth: 280 }}>
          <Field label="Filter by status">
            <Select value={status} onChange={(e) => setStatus(e.target.value)}>
              {STATUSES.map((s) => <option key={s} value={s}>{s.replace(/_/g, ' ')}</option>)}
            </Select>
          </Field>
        </div>
        {loading ? <div className="card-pad"><Spinner /></div>
          : rows.length === 0 ? <div className="card-pad"><EmptyState icon="🗂" title="Queue is empty" /></div> : (
            <div className="table-wrap">
              <table className="tbl">
                <thead><tr><th>Application</th><th>Amount</th><th>Tenure</th><th>Purpose</th><th>Status</th><th>Submitted</th><th></th></tr></thead>
                <tbody>
                  {rows.map((a) => (
                    <tr key={a.id} style={{ cursor: 'pointer' }} onClick={() => nav(`/staff/applications/${a.id}`)}>
                      <td className="small muted">{a.id.slice(0, 8)}</td>
                      <td style={{ fontWeight: 600 }}>{money(a.requestedAmount)}</td>
                      <td>{a.requestedMonths} mo</td>
                      <td>{a.purpose}</td>
                      <td><StatusBadge status={a.status} /></td>
                      <td className="small muted">{dateTime(a.submittedAt)}</td>
                      <td><span className="small">Open →</span></td>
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
