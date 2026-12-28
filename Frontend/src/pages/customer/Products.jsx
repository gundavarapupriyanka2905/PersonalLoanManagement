import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { PageHeader, Card, Button, Spinner, EmptyState } from '../../components/common/ui';
import { productApi } from '../../api/endpoints';
import { money } from '../../utils/format';

export default function Products() {
  const nav = useNavigate();
  const [products, setProducts] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    productApi.list(0, 12).then((p) => setProducts(p.content || [])).finally(() => setLoading(false));
  }, []);

  if (loading) return <Spinner />;

  return (
    <>
      <PageHeader title="Loan products" subtitle="Compare active products and preview an EMI before you apply." />
      {products.length === 0 ? <Card><EmptyState icon="🏷" title="No products available" /></Card> : (
        <div className="grid cols-3">
          {products.map((p) => (
            <Card key={p.id}>
              <div className="product">
                <div style={{ fontWeight: 700, fontSize: 16 }}>{p.name}</div>
                <div className="rate">{Number(p.annualRate)}%<span> p.a.</span></div>
                <p className="small muted">{p.description}</p>
                <div className="pill-row">
                  <span className="pill">{money(p.minAmount)} – {money(p.maxAmount)}</span>
                  <span className="pill">{p.minMonths}–{p.maxMonths} mo</span>
                  <span className="pill">Fee {Number(p.processingFeePercent)}%</span>
                </div>
                <Button variant="ghost" onClick={() => nav(`/app/products/${p.id}`)}>View details &amp; EMI</Button>
              </div>
            </Card>
          ))}
        </div>
      )}
      <p className="small muted" style={{ marginTop: 14 }}>Illustrative terms; final terms are subject to approved policy and review.</p>
    </>
  );
}
