import { useEffect, useState } from 'react';
import { useNavigate, useSearchParams } from 'react-router-dom';
import { PageHeader, Card, Button, Spinner, Steps, Field, Input, Select, MoneyInput, KV, Alert } from '../../components/common/ui';
import { productApi, applicationApi, customerApi } from '../../api/endpoints';
import { money } from '../../utils/format';
import { apiError } from '../../api/client';
import { useToast } from '../../components/common/Toast';

const STEPS = ['Product', 'Loan details', 'Review & submit'];

export default function NewApplication() {
  const nav = useNavigate();
  const toast = useToast();
  const [params] = useSearchParams();
  const [step, setStep] = useState(0);
  const [products, setProducts] = useState([]);
  const [profile, setProfile] = useState(null);
  const [productId, setProductId] = useState(params.get('productId') || '');
  const [amount, setAmount] = useState('');
  const [months, setMonths] = useState('');
  const [purpose, setPurpose] = useState('');
  const [quote, setQuote] = useState(null);
  const [err, setErr] = useState('');
  const [busy, setBusy] = useState(false);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    Promise.all([productApi.list(0, 50), customerApi.me().catch(() => null)])
      .then(([p, prof]) => { setProducts(p.content || []); setProfile(prof); })
      .finally(() => setLoading(false));
  }, []);

  const product = products.find((p) => p.id === productId);

  useEffect(() => {
    if (product && !amount) setAmount(String(product.minAmount));
    if (product && !months) setMonths(String(product.minMonths));
  }, [product]);

  async function previewEmi() {
    try {
      const q = await productApi.emiQuote({ productId, amount: Number(amount), months: Number(months) });
      setQuote(q); return true;
    } catch (e) { setErr(apiError(e)); setQuote(null); return false; }
  }

  async function next() {
    setErr('');
    if (step === 0) { if (!productId) return setErr('Please choose a product.'); setStep(1); return; }
    if (step === 1) {
      if (!amount || !months || !purpose) return setErr('Fill in amount, tenure and purpose.');
      const ok = await previewEmi();
      if (ok) setStep(2);
      return;
    }
  }

  async function submit() {
    setErr(''); setBusy(true);
    try {
      const draft = await applicationApi.create({
        productId, requestedAmount: Number(amount), requestedMonths: Number(months), purpose,
      });
      const submitted = await applicationApi.submit(draft.id);
      toast.success('Application submitted.');
      nav(`/app/applications/${submitted.id}`, { replace: true });
    } catch (e) { setErr(apiError(e)); } finally { setBusy(false); }
  }

  if (loading) return <Spinner />;

  const incomplete = !profile || !profile.fullName || profile.completeness < 100;

  return (
    <>
      <PageHeader title="New loan application" subtitle="A few quick steps to submit your application." />
      <Steps steps={STEPS} current={step} />
      {incomplete && step === 0 && (
        <Alert type="warn">Your profile looks incomplete. We recommend completing it first so review goes smoothly —
          <a href="/app/profile"> go to profile</a>.</Alert>
      )}
      <Alert type="err">{err}</Alert>

      <Card>
        {step === 0 && (
          <Field label="Choose a loan product" required>
            <Select value={productId} onChange={(e) => { setProductId(e.target.value); setAmount(''); setMonths(''); }}>
              <option value="">Select a product…</option>
              {products.map((p) => <option key={p.id} value={p.id}>{p.name} — {Number(p.annualRate)}% p.a.</option>)}
            </Select>
            {product && <p className="small muted" style={{ marginTop: 10 }}>{product.description}</p>}
          </Field>
        )}

        {step === 1 && product && (
          <>
            <div className="form-row">
              <Field label="Loan amount" required hint={`${money(product.minAmount)} – ${money(product.maxAmount)}`}>
                <MoneyInput value={amount} onChange={setAmount} />
              </Field>
              <Field label="Tenure (months)" required hint={`${product.minMonths} – ${product.maxMonths} months`}>
                <Input type="number" value={months} onChange={(e) => setMonths(e.target.value)} />
              </Field>
            </div>
            <Field label="Purpose" required>
              <Input value={purpose} onChange={(e) => setPurpose(e.target.value)} placeholder="e.g. Home improvement" maxLength={120} />
            </Field>
          </>
        )}

        {step === 2 && (
          <>
            <h3 style={{ marginBottom: 12 }}>Review your application</h3>
            <KV k="Product">{product?.name}</KV>
            <KV k="Amount">{money(amount)}</KV>
            <KV k="Tenure">{months} months</KV>
            <KV k="Purpose">{purpose}</KV>
            {quote && <>
              <KV k="Estimated monthly EMI">{money(quote.monthlyEmi)}</KV>
              <KV k="Estimated total interest">{money(quote.totalInterest)}</KV>
            </>}
            <Alert type="info"><div style={{ marginTop: 2 }}>By submitting, you confirm the information is accurate and consent to assessment. Final terms are subject to approval.</div></Alert>
          </>
        )}

        <div className="divider" />
        <div className="spread">
          <Button variant="ghost" disabled={step === 0 || busy} onClick={() => setStep(step - 1)}>Back</Button>
          {step < 2
            ? <Button onClick={next}>Continue</Button>
            : <Button onClick={submit} disabled={busy}>{busy ? 'Submitting…' : 'Submit application'}</Button>}
        </div>
      </Card>
    </>
  );
}
