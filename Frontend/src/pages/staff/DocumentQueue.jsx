import { useEffect, useState } from 'react';
import { PageHeader, Card, Button, Spinner, EmptyState, StatusBadge, Modal, Field, Select, Input, Alert } from '../../components/common/ui';
import { documentApi } from '../../api/endpoints';
import { titleCase, dateTime } from '../../utils/format';
import { apiError } from '../../api/client';
import { useToast } from '../../components/common/Toast';
import DocumentLink from '../../components/common/DocumentLink';

const DECISIONS = ['VERIFIED', 'REJECTED', 'RESUBMISSION_REQUIRED'];

export default function DocumentQueue() {
  const toast = useToast();
  const [rows, setRows] = useState([]);
  const [loading, setLoading] = useState(true);
  const [active, setActive] = useState(null);
  const [decision, setDecision] = useState('VERIFIED');
  const [reasonCode, setReasonCode] = useState('');
  const [comment, setComment] = useState('');
  const [busy, setBusy] = useState(false);
  const [err, setErr] = useState('');

  const load = () => { setLoading(true); documentApi.queue('PENDING_REVIEW', 0, 50)
    .then((r) => setRows(r.content || [])).finally(() => setLoading(false)); };
  useEffect(() => { load(); }, []);

  async function decide() {
    if (decision !== 'VERIFIED' && !reasonCode) return setErr('A reason code is required.');
    setBusy(true); setErr('');
    try {
      await documentApi.decide(active.id, { decision, reasonCode, comment });
      toast.success('Decision recorded.');
      setActive(null); setReasonCode(''); setComment(''); setDecision('VERIFIED');
      load();
    } catch (e) { setErr(apiError(e)); } finally { setBusy(false); }
  }

  return (
    <>
      <PageHeader title="Document verification queue" subtitle="Review uploaded documents and record a decision." />
      <Card pad={false}>
        {loading ? <div className="card-pad"><Spinner /></div>
          : rows.length === 0 ? <div className="card-pad"><EmptyState icon="📄" title="No documents awaiting review" /></div> : (
            <div className="table-wrap">
              <table className="tbl">
                <thead><tr><th>Application</th><th>Category</th><th>File</th><th>Version</th><th>Uploaded</th><th>Status</th><th></th></tr></thead>
                <tbody>
                  {rows.map((d) => (
                    <tr key={d.id}>
                      <td className="small muted">{d.applicationId.slice(0, 8)}</td>
                      <td>{titleCase(d.category)}</td>
                      <td className="small"><DocumentLink document={d} /></td>
                      <td>v{d.version}</td>
                      <td className="small muted">{dateTime(d.uploadedAt)}</td>
                      <td><StatusBadge status={d.status} /></td>
                      <td><Button size="sm" onClick={() => setActive(d)}>Review</Button></td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
      </Card>

      <Modal open={!!active} title="Document decision" onClose={() => setActive(null)}
        footer={<>
          <Button variant="ghost" onClick={() => setActive(null)} disabled={busy}>Cancel</Button>
          <Button onClick={decide} disabled={busy}>{busy ? 'Saving…' : 'Record decision'}</Button>
        </>}>
        <Alert type="err">{err}</Alert>
        {active && <p className="small muted" style={{ marginBottom: 12 }}>{titleCase(active.category)} · <DocumentLink document={active} /></p>}
        <Field label="Decision" required>
          <Select value={decision} onChange={(e) => setDecision(e.target.value)}>
            {DECISIONS.map((d) => <option key={d} value={d}>{titleCase(d)}</option>)}
          </Select>
        </Field>
        {decision !== 'VERIFIED' && (
          <Field label="Reason code" required>
            <Input value={reasonCode} onChange={(e) => setReasonCode(e.target.value)} placeholder="e.g. IMAGE_UNREADABLE" />
          </Field>
        )}
        <Field label="Comment">
          <Input value={comment} onChange={(e) => setComment(e.target.value)} placeholder="Optional note to the customer" />
        </Field>
      </Modal>
    </>
  );
}
