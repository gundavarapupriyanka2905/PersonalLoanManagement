import { useEffect, useRef, useState } from 'react';
import { useParams } from 'react-router-dom';
import { PageHeader, Card, Button, Spinner, StatusBadge, KV, EmptyState, Alert, Field, Select } from '../../components/common/ui';
import { applicationApi, documentApi, eligibilityApi } from '../../api/endpoints';
import { money, dateTime, titleCase } from '../../utils/format';
import { apiError } from '../../api/client';
import { useToast } from '../../components/common/Toast';
import DocumentLink from '../../components/common/DocumentLink';

const CATEGORIES = ['IDENTITY_PROOF', 'INCOME_PROOF', 'BANK_STATEMENT', 'ADDRESS_PROOF'];

export default function ApplicationDetail() {
  const { id } = useParams();
  const toast = useToast();
  const fileRef = useRef();
  const [app, setApp] = useState(null);
  const [history, setHistory] = useState([]);
  const [docs, setDocs] = useState([]);
  const [eligibility, setEligibility] = useState(null);
  const [category, setCategory] = useState(CATEGORIES[0]);
  const [loading, setLoading] = useState(true);
  const [busy, setBusy] = useState(false);
  const [err, setErr] = useState('');

  const load = () => Promise.all([
    applicationApi.get(id),
    applicationApi.history(id).catch(() => []),
    documentApi.forApplication(id).catch(() => []),
    eligibilityApi.latest(id).catch(() => null),
  ]).then(([a, h, d, e]) => { setApp(a); setHistory(h); setDocs(d); setEligibility(e); });

  useEffect(() => { load().finally(() => setLoading(false)); }, [id]);

  async function act(fn, ok) {
    setBusy(true); setErr('');
    try { await fn(); toast.success(ok); await load(); }
    catch (e) { setErr(apiError(e)); } finally { setBusy(false); }
  }

  async function upload() {
    const file = fileRef.current?.files?.[0];
    if (!file) return setErr('Choose a file first.');
    await act(() => documentApi.upload(id, category, file), 'Document uploaded.');
    if (fileRef.current) fileRef.current.value = '';
  }

  if (loading) return <Spinner />;
  if (!app) return <EmptyState title="Application not found" />;

  const canEdit = app.status === 'DRAFT' || app.status === 'RETURNED_FOR_CORRECTION';

  return (
    <>
      <PageHeader title="Application details"
        subtitle={`${money(app.requestedAmount)} · ${app.requestedMonths} months · ${app.purpose}`}
        actions={<>
          <StatusBadge status={app.status} />
          {canEdit && <Button disabled={busy} onClick={() => act(() => applicationApi.submit(id), 'Submitted.')}>Submit</Button>}
          {(app.status === 'DRAFT' || app.status === 'SUBMITTED') &&
            <Button variant="ghost" disabled={busy} onClick={() => act(() => applicationApi.withdraw(id), 'Withdrawn.')}>Withdraw</Button>}
        </>} />
      <Alert type="err">{err}</Alert>

      <div className="grid cols-2">
        <div className="stack">
          <Card title="Summary">
            <KV k="Status"><StatusBadge status={app.status} /></KV>
            <KV k="Amount">{money(app.requestedAmount)}</KV>
            <KV k="Tenure">{app.requestedMonths} months</KV>
            <KV k="Purpose">{app.purpose}</KV>
            <KV k="Policy version">{app.policyVersion || '-'}</KV>
            <KV k="Submitted">{dateTime(app.submittedAt)}</KV>
          </Card>

          <Card title="Eligibility outcome">
            {!eligibility ? <EmptyState icon="⏳" title="Not assessed yet"
              hint="Eligibility is assessed after submission." />
              : <>
                <KV k="Outcome"><StatusBadge status={eligibility.outcome} /></KV>
                <div className="divider" />
                {eligibility.rules.map((r) => (
                  <div key={r.code} className="spread" style={{ padding: '6px 0' }}>
                    <div><div style={{ fontWeight: 600 }}>{titleCase(r.code)}</div><div className="small muted">{r.reason}</div></div>
                    <StatusBadge status={r.result} />
                  </div>
                ))}
              </>}
          </Card>
        </div>

        <div className="stack">
          <Card title="Documents">
            <div className="row" style={{ marginBottom: 12 }}>
              <div style={{ flex: 1 }}>
                <Select value={category} onChange={(e) => setCategory(e.target.value)}>
                  {CATEGORIES.map((c) => <option key={c} value={c}>{titleCase(c)}</option>)}
                </Select>
              </div>
              <input ref={fileRef} type="file" accept=".pdf,.jpg,.jpeg,.png" />
              <Button size="sm" disabled={busy} onClick={upload}>Upload</Button>
            </div>
            {docs.length === 0 ? <EmptyState icon="📄" title="No documents uploaded" />
              : docs.map((d) => (
                <div key={d.id} className="spread" style={{ padding: '8px 0', borderBottom: '1px solid var(--line)' }}>
                  <div><div style={{ fontWeight: 600 }}>{titleCase(d.category)} <span className="small muted">v{d.version}</span></div>
                    <div className="small muted"><DocumentLink document={d} />{d.reasonCode ? ` · ${titleCase(d.reasonCode)}` : ''}</div></div>
                  <StatusBadge status={d.status} />
                </div>
              ))}
            <p className="small muted" style={{ marginTop: 10 }}>Accepted: PDF, JPG, PNG. Max 5 MB. Files are stored privately.</p>
          </Card>

          <Card title="Timeline">
            {history.length === 0 ? <EmptyState icon="🕐" title="No history yet" /> : (
              <ul className="timeline">
                {history.map((h, i) => (
                  <li key={i}>
                    <div className="t-title">{h.fromStatus ? `${titleCase(h.fromStatus)} → ` : ''}{titleCase(h.toStatus)}</div>
                    <div className="t-meta">{h.note || ''} · {dateTime(h.changedAt)}</div>
                  </li>
                ))}
              </ul>
            )}
          </Card>
        </div>
      </div>
    </>
  );
}
