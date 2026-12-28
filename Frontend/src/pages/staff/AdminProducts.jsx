import { useEffect, useState } from 'react';
import { PageHeader, Card, Button, Spinner, EmptyState, StatusBadge, Modal, Field, Input, Alert } from '../../components/common/ui';
import { productApi } from '../../api/endpoints';
import { money } from '../../utils/format';
import { apiError } from '../../api/client';
import { useToast } from '../../components/common/Toast';

const BLANK = {
  code: '', name: '', description: '', minAmount: '50000', maxAmount: '1000000',
  minMonths: '6', maxMonths: '60', annualRate: '12', processingFeePercent: '1',
  policyVersion: 'PERSONAL-2026.1', active: true,
};

export default function AdminProducts() {
  const toast = useToast();
  const [rows, setRows] = useState([]);
  const [loading, setLoading] = useState(true);
  const [editing, setEditing] = useState(null);
  const [form, setForm] = useState(BLANK);
  const [busy, setBusy] = useState(false);
  const [err, setErr] = useState('');

  const load = () => { setLoading(true); productApi.list(0, 50).then((r) => setRows(r.content || [])).finally(() => setLoading(false)); };
  useEffect(() => { load(); }, []);

  function openNew() { setEditing('new'); setForm(BLANK); setErr(''); }
  function openEdit(p) {
    setEditing(p.id);
    setForm({ code: p.code, name: p.name, description: p.description || '', minAmount: String(p.minAmount),
      maxAmount: String(p.maxAmount), minMonths: String(p.minMonths), maxMonths: String(p.maxMonths),
      annualRate: String(p.annualRate), processingFeePercent: String(p.processingFeePercent),
      policyVersion: p.policyVersion, active: p.active });
    setErr('');
  }
  const set = (k) => (e) => setForm({ ...form, [k]: e.target.value });

  async function save() {
    setBusy(true); setErr('');
    const body = {
      code: form.code, name: form.name, description: form.description,
      minAmount: Number(form.minAmount), maxAmount: Number(form.maxAmount),
      minMonths: Number(form.minMonths), maxMonths: Number(form.maxMonths),
      annualRate: Number(form.annualRate), processingFeePercent: Number(form.processingFeePercent),
      interestMethod: 'REDUCING_BALANCE', policyVersion: form.policyVersion, active: form.active,
    };
    try {
      if (editing === 'new') await productApi.create(body);
      else await productApi.update(editing, body);
      toast.success('Product saved.'); setEditing(null); load();
    } catch (e) { setErr(apiError(e)); } finally { setBusy(false); }
  }

  async function deactivate(id) {
    await productApi.deactivate(id).then(() => { toast.success('Product deactivated.'); load(); }).catch((e) => toast.error(apiError(e)));
  }

  if (loading) return <Spinner />;

  return (
    <>
      <PageHeader title="Loan products" subtitle="Create and maintain the product catalogue."
        actions={<Button onClick={openNew}>+ New product</Button>} />
      <Card pad={false}>
        {rows.length === 0 ? <div className="card-pad"><EmptyState icon="🏷" title="No products" /></div> : (
          <div className="table-wrap">
            <table className="tbl">
              <thead><tr><th>Code</th><th>Name</th><th>Range</th><th>Tenure</th><th>Rate</th><th>Status</th><th></th></tr></thead>
              <tbody>
                {rows.map((p) => (
                  <tr key={p.id}>
                    <td className="small muted">{p.code}</td>
                    <td style={{ fontWeight: 600 }}>{p.name}</td>
                    <td className="small">{money(p.minAmount)}–{money(p.maxAmount)}</td>
                    <td>{p.minMonths}–{p.maxMonths} mo</td>
                    <td>{Number(p.annualRate)}%</td>
                    <td><StatusBadge status={p.active ? 'ACTIVE' : 'CLOSED'} /></td>
                    <td className="row">
                      <Button size="sm" variant="ghost" onClick={() => openEdit(p)}>Edit</Button>
                      {p.active && <Button size="sm" variant="ghost" onClick={() => deactivate(p.id)}>Deactivate</Button>}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </Card>

      <Modal open={!!editing} title={editing === 'new' ? 'New product' : 'Edit product'} onClose={() => setEditing(null)}
        footer={<><Button variant="ghost" onClick={() => setEditing(null)} disabled={busy}>Cancel</Button>
          <Button onClick={save} disabled={busy}>{busy ? 'Saving…' : 'Save'}</Button></>}>
        <Alert type="err">{err}</Alert>
        <div className="form-row">
          <Field label="Code" required><Input value={form.code} onChange={set('code')} /></Field>
          <Field label="Name" required><Input value={form.name} onChange={set('name')} /></Field>
        </div>
        <Field label="Description"><Input value={form.description} onChange={set('description')} /></Field>
        <div className="form-row">
          <Field label="Min amount"><Input type="number" value={form.minAmount} onChange={set('minAmount')} /></Field>
          <Field label="Max amount"><Input type="number" value={form.maxAmount} onChange={set('maxAmount')} /></Field>
        </div>
        <div className="form-row">
          <Field label="Min months"><Input type="number" value={form.minMonths} onChange={set('minMonths')} /></Field>
          <Field label="Max months"><Input type="number" value={form.maxMonths} onChange={set('maxMonths')} /></Field>
        </div>
        <div className="form-row">
          <Field label="Annual rate %"><Input type="number" step="0.001" value={form.annualRate} onChange={set('annualRate')} /></Field>
          <Field label="Processing fee %"><Input type="number" step="0.001" value={form.processingFeePercent} onChange={set('processingFeePercent')} /></Field>
        </div>
        <Field label="Policy version"><Input value={form.policyVersion} onChange={set('policyVersion')} /></Field>
      </Modal>
    </>
  );
}
