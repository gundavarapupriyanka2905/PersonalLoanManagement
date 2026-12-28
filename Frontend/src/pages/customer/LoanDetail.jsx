import { useEffect, useState } from 'react';
import { useParams } from 'react-router-dom';
import { PageHeader, Card, Button, Spinner, StatusBadge, KV, EmptyState, Modal, Alert } from '../../components/common/ui';
import { loanAccountApi } from '../../api/endpoints';
import { money, date } from '../../utils/format';
import { apiError } from '../../api/client';
import { useToast } from '../../components/common/Toast';

export default function LoanDetail() {
  const { id } = useParams();
  const toast = useToast();
  const [account, setAccount] = useState(null);
  const [repayments, setRepayments] = useState([]);
  const [loading, setLoading] = useState(true);
  const [payFor, setPayFor] = useState(null);
  const [busy, setBusy] = useState(false);
  const [err, setErr] = useState('');

  const load = () => Promise.all([
    loanAccountApi.get(id),
    loanAccountApi.repayments(id).catch(() => []),
  ]).then(([a, r]) => { setAccount(a); setRepayments(r); });

  useEffect(() => { load().finally(() => setLoading(false)); }, [id]);

  async function pay() {
    setBusy(true); setErr('');
    const key = `repay-${id}-${payFor.installmentNo}-${account.applicationId}`;
    try {
      const res = await loanAccountApi.repay(
        { loanAccountId: id, installmentNo: payFor.installmentNo, amount: Number(payFor.totalDue), paymentMethod: 'SIMULATED' },
        key,
      );
      if (res.status === 'SUCCESS') toast.success(`Payment successful. Ref ${res.reference}`);
      else toast.error('Payment failed. The installment remains due.');
      setPayFor(null);
      await load();
    } catch (e) { setErr(apiError(e)); } finally { setBusy(false); }
  }

  if (loading) return <Spinner />;
  if (!account) return <EmptyState title="Loan account not found" />;

  const nextDue = account.schedule.find((s) => s.status !== 'PAID');

  return (
    <>
      <PageHeader title="Loan account" subtitle={`${money(account.principal)} · ${account.tenureMonths} months`}
        actions={<StatusBadge status={account.status} />} />
      <Alert type="err">{err}</Alert>

      <div className="grid cols-4" style={{ marginBottom: 18 }}>
        <div className="stat"><div className="label">Monthly EMI</div><div className="value" style={{ fontSize: 22 }}>{money(account.monthlyEmi)}</div></div>
        <div className="stat"><div className="label">Outstanding</div><div className="value" style={{ fontSize: 22 }}>{money(account.outstandingBalance)}</div></div>
        <div className="stat"><div className="label">Interest rate</div><div className="value" style={{ fontSize: 22 }}>{Number(account.annualRate)}%</div></div>
        <div className="stat"><div className="label">Next due</div><div className="value" style={{ fontSize: 22 }}>{nextDue ? date(nextDue.dueDate) : '—'}</div></div>
      </div>

      <Card title="Amortization schedule" pad={false}
        actions={nextDue && <Button size="sm" onClick={() => setPayFor(nextDue)}>Pay next EMI</Button>}>
        <div className="table-wrap">
          <table className="tbl">
            <thead><tr><th>#</th><th>Due date</th><th>Principal</th><th>Interest</th><th>Total</th><th>Balance</th><th>Status</th><th></th></tr></thead>
            <tbody>
              {account.schedule.map((s) => (
                <tr key={s.installmentNo}>
                  <td>{s.installmentNo}</td>
                  <td>{date(s.dueDate)}</td>
                  <td>{money(s.principalDue)}</td>
                  <td>{money(s.interestDue)}</td>
                  <td style={{ fontWeight: 600 }}>{money(s.totalDue)}</td>
                  <td>{money(s.principalBalance)}</td>
                  <td><StatusBadge status={s.status} /></td>
                  <td>{s.status !== 'PAID' && <Button size="sm" variant="ghost" onClick={() => setPayFor(s)}>Pay</Button>}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </Card>

      {repayments.length > 0 && (
        <>
          <div style={{ height: 18 }} />
          <Card title="Repayment history" pad={false}>
            <div className="table-wrap">
              <table className="tbl">
                <thead><tr><th>Installment</th><th>Amount</th><th>Status</th><th>Reference</th></tr></thead>
                <tbody>
                  {repayments.map((r) => (
                    <tr key={r.repaymentId}><td>{r.installmentNo}</td><td>{money(r.amount)}</td>
                      <td><StatusBadge status={r.status} /></td><td className="small muted">{r.reference || '-'}</td></tr>
                  ))}
                </tbody>
              </table>
            </div>
          </Card>
        </>
      )}

      <Modal open={!!payFor} title="Confirm repayment" onClose={() => setPayFor(null)}
        footer={<>
          <Button variant="ghost" onClick={() => setPayFor(null)} disabled={busy}>Cancel</Button>
          <Button onClick={pay} disabled={busy}>{busy ? 'Processing…' : 'Confirm payment'}</Button>
        </>}>
        {payFor && <>
          <KV k="Installment">#{payFor.installmentNo}</KV>
          <KV k="Due date">{date(payFor.dueDate)}</KV>
          <KV k="Amount">{money(payFor.totalDue)}</KV>
          <p className="small muted" style={{ marginTop: 10 }}>This is a simulated payment for training. Idempotency prevents duplicate charges.</p>
        </>}
      </Modal>
    </>
  );
}
