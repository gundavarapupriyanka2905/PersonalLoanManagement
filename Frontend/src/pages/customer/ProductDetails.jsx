import { useEffect, useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { PageHeader, Card, Button, Spinner, Field, Input, MoneyInput, KV, Alert } from '../../components/common/ui';
import { productApi } from '../../api/endpoints';
import { money } from '../../utils/format';
import { apiError } from '../../api/client';

export default function ProductDetails() {
  const { id } = useParams();
  const nav = useNavigate();
  const [product, setProduct] = useState(null);
  const [amount, setAmount] = useState('');
  const [months, setMonths] = useState('');
  const [quote, setQuote] = useState(null);
  const [err, setErr] = useState('');
  const [busy, setBusy] = useState(false);

  useEffect(() => {
    productApi.get(id).then((p) => {
      setProduct(p);
      setAmount(String(p.minAmount));
      setMonths(String(p.minMonths));
    });
  }, [id]);

  async function calc(e) {
    e.preventDefault(); setErr(''); setBusy(true);
    try {
      const q = await productApi.emiQuote({ productId: id, amount: Number(amount), months: Number(months) });
      setQuote(q);
    } catch (e2) { setErr(apiError(e2)); } finally { setBusy(false); }
  }

  if (!product) return <Spinner />;

  return (
    <>
      <PageHeader title={product.name} subtitle={`${Number(product.annualRate)}% p.a. · reducing balance`}
        actions={<Button onClick={() => nav(`/app/applications/new?productId=${id}`)}>Apply for this loan</Button>} />
      <div className="grid cols-2">
        <Card title="Product overview">
          <p className="muted" style={{ marginBottom: 14 }}>{product.description}</p>
          <KV k="Amount range">{money(product.minAmount)} – {money(product.maxAmount)}</KV>
          <KV k="Tenure range">{product.minMonths} – {product.maxMonths} months</KV>
          <KV k="Interest rate">{Number(product.annualRate)}% per annum</KV>
          <KV k="Interest method">Reducing balance</KV>
          <KV k="Processing fee">{Number(product.processingFeePercent)}%</KV>
          <KV k="Policy version">{product.policyVersion}</KV>
        </Card>

        <Card title="EMI calculator">
          <Alert type="err">{err}</Alert>
          <form onSubmit={calc}>
            <Field label="Loan amount" required>
              <MoneyInput value={amount} onChange={setAmount} />
            </Field>
            <Field label="Tenure (months)" required>
              <Input type="number" value={months} onChange={(e) => setMonths(e.target.value)}
                     min={product.minMonths} max={product.maxMonths} />
            </Field>
            <Button type="submit" disabled={busy}>{busy ? 'Calculating…' : 'Calculate EMI'}</Button>
          </form>
          {quote && (
            <div style={{ marginTop: 16 }}>
              <div className="grid cols-3">
                <div className="stat"><div className="label">Monthly EMI</div><div className="value" style={{ fontSize: 22 }}>{money(quote.monthlyEmi)}</div></div>
                <div className="stat"><div className="label">Total interest</div><div className="value" style={{ fontSize: 22 }}>{money(quote.totalInterest)}</div></div>
                <div className="stat"><div className="label">Total payable</div><div className="value" style={{ fontSize: 22 }}>{money(quote.totalPayment)}</div></div>
              </div>
              <div className="divider" />
              <KV k="Processing fee">{money(quote.processingFee)}</KV>
              <KV k="Net disbursal (est.)">{money(quote.netDisbursal)}</KV>
              <p className="small muted" style={{ marginTop: 10 }}>{quote.disclaimer}</p>
            </div>
          )}
        </Card>
      </div>
    </>
  );
}
