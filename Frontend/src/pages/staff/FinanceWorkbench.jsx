import { useEffect, useState } from 'react';
import { PageHeader, Card, Button, Spinner, EmptyState, StatusBadge, Modal, KV, Alert } from '../../components/common/ui';
import { applicationApi, approvalApi, disbursementApi, loanAccountApi, notificationApi } from '../../api/endpoints';
import { money, dateTime } from '../../utils/format';
import { apiError } from '../../api/client';
import { useToast } from '../../components/common/Toast';

export default function FinanceWorkbench() {
  const toast = useToast();
  const [rows, setRows] = useState([]);
  const [pending, setPending] = useState([]);
  const [loading, setLoading] = useState(true);
  const [active, setActive] = useState(null);
  const [terms, setTerms] = useState(null);
  const [busy, setBusy] = useState(false);
  const [err, setErr] = useState('');

  const load = () => {
    setLoading(true);
    Promise.all([
      applicationApi.queue('APPROVED', 0, 50).then((r) => r.content || []),
      applicationApi.queue('DISBURSEMENT_PENDING', 0, 50).then((r) => r.content || []).catch(() => []),
    ]).then(([a, p]) => { setRows(a); setPending(p); }).finally(() => setLoading(false));
  };
  useEffect(() => { load(); }, []);

  async function openProcess(app) {
    setErr(''); setActive(app); setTerms(null);
    try {
      const summary = await approvalApi.summary(app.id);
      const decision = (summary.decisions || []).find((d) => d.decision === 'APPROVE');
      const snap = app.termsSnapshot || {};
      const gross = Number(decision?.approvedAmount ?? app.requestedAmount);
      const months = Number(decision?.approvedMonths ?? app.requestedMonths);
      const feePct = Number(snap.processingFeePercent ?? 0);
      const fee = Math.round(gross * feePct) / 100;
      setTerms({ gross, months, fee, net: gross - fee, annualRate: Number(snap.annualRate ?? 0), customerId: app.customerId });
    } catch (e) { setErr(apiError(e)); }
  }

  async function process() {
    const app = active; const t = terms;
    setBusy(true); setErr('');
    const key = `disb-${app.id}-${t.gross}`;
    try {
      if (app.status === 'APPROVED') {
        await applicationApi.changeStatus(app.id, { toStatus: 'DISBURSEMENT_PENDING', note: 'Queued for funding' });
      }
      const disb = await disbursementApi.create(
        { applicationId: app.id, grossAmount: t.gross, feeAmount: t.fee }, key);
      if (disb.status !== 'SUCCEEDED') {
        toast.error(`Transfer ${disb.status.toLowerCase()} — reconcile before retry.`);
        setActive(null); load(); return;
      }
      await loanAccountApi.create({
        applicationId: app.id, customerId: t.customerId, principal: t.gross,
        annualRate: t.annualRate, tenureMonths: t.months,
      });
      await applicationApi.changeStatus(app.id, { toStatus: 'ACTIVE', note: 'Loan account activated' });
      await notificationApi.create({
        userId: t.customerId, type: 'DISBURSEMENT',
        title: 'Loan disbursed', message: `Your loan of ${money(t.net)} has been disbursed and your EMI schedule is ready.`,
      }).catch(() => {});
      toast.success('Disbursed and loan account activated.');
      setActive(null); load();
    } catch (e) { setErr(apiError(e)); } finally { setBusy(false); }
  }

  if (loading) return <Spinner />;
  const all = [...rows, ...pending];

  return (
    <>
      <PageHeader title="Disbursement workbench" subtitle="Fund approved loans and activate loan accounts." />
      <Card pad={false}>
        {all.length === 0 ? <div className="card-pad"><EmptyState icon="💸" title="No approved loans awaiting funding" /></div> : (
          <div className="table-wrap">
            <table className="tbl">
              <thead><tr><th>Application</th><th>Requested</th><th>Tenure</th><th>Status</th><th>Submitted</th><th></th></tr></thead>
              <tbody>
                {all.map((a) => (
                  <tr key={a.id}>
                    <td className="small muted">{a.id.slice(0, 8)}</td>
                    <td style={{ fontWeight: 600 }}>{money(a.requestedAmount)}</td>
                    <td>{a.requestedMonths} mo</td>
                    <td><StatusBadge status={a.status} /></td>
                    <td className="small muted">{dateTime(a.submittedAt)}</td>
                    <td><Button size="sm" onClick={() => openProcess(a)}>Process funding</Button></td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </Card>

      <Modal open={!!active} title="Process disbursement" onClose={() => setActive(null)}
        footer={<>
          <Button variant="ghost" onClick={() => setActive(null)} disabled={busy}>Cancel</Button>
          <Button onClick={process} disabled={busy || !terms}>{busy ? 'Processing…' : 'Confirm & disburse'}</Button>
        </>}>
        <Alert type="err">{err}</Alert>
        {!terms ? <Spinner /> : <>
          <KV k="Gross amount">{money(terms.gross)}</KV>
          <KV k="Processing fee">{money(terms.fee)}</KV>
          <KV k="Net disbursal">{money(terms.net)}</KV>
          <KV k="Tenure">{terms.months} months</KV>
          <KV k="Interest rate">{terms.annualRate}% p.a.</KV>
          <p className="small muted" style={{ marginTop: 10 }}>
            Simulated transfer with an idempotency key. On success the loan account and EMI schedule are created automatically.</p>
        </>}
      </Modal>
    </>
  );
}
