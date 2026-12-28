import { useEffect, useState } from 'react';
import { PageHeader, Card, Button, Spinner, Field, Input, Select, MoneyInput, Alert } from '../../components/common/ui';
import { customerApi } from '../../api/endpoints';
import { apiError } from '../../api/client';
import { useToast } from '../../components/common/Toast';

const EMPLOYMENT = ['SALARIED', 'SELF_EMPLOYED', 'BUSINESS', 'RETIRED', 'STUDENT', 'OTHER'];

export default function Profile() {
  const toast = useToast();
  const [form, setForm] = useState(null);
  const [err, setErr] = useState('');
  const [busy, setBusy] = useState(false);

  useEffect(() => {
    customerApi.me().then((p) => setForm({
      fullName: p.fullName || '', dateOfBirth: p.dateOfBirth || '', phone: p.phone || '',
      address: p.address || '', employmentType: p.employmentType || 'SALARIED',
      monthlyIncome: p.monthlyIncome != null ? String(p.monthlyIncome) : '',
      existingMonthlyObligations: p.existingMonthlyObligations != null ? String(p.existingMonthlyObligations) : '0',
      completeness: p.completeness || 0,
    }));
  }, []);

  const set = (k, v) => setForm((f) => ({ ...f, [k]: v }));

  async function save(e) {
    e.preventDefault(); setErr(''); setBusy(true);
    try {
      const saved = await customerApi.update({
        fullName: form.fullName, dateOfBirth: form.dateOfBirth, phone: form.phone, address: form.address,
        employmentType: form.employmentType, monthlyIncome: Number(form.monthlyIncome),
        existingMonthlyObligations: Number(form.existingMonthlyObligations || 0),
      });
      setForm((f) => ({ ...f, completeness: saved.completeness }));
      toast.success('Profile saved.');
    } catch (e2) { setErr(apiError(e2)); } finally { setBusy(false); }
  }

  if (!form) return <Spinner />;

  return (
    <>
      <PageHeader title="My profile" subtitle={`Profile completeness: ${form.completeness}%`} />
      <Alert type="err">{err}</Alert>
      <form onSubmit={save}>
        <Card title="Personal & contact">
          <div className="form-row">
            <Field label="Full name" required><Input value={form.fullName} onChange={(e) => set('fullName', e.target.value)} /></Field>
            <Field label="Date of birth" required><Input type="date" value={form.dateOfBirth} onChange={(e) => set('dateOfBirth', e.target.value)} /></Field>
          </div>
          <div className="form-row">
            <Field label="Phone" required><Input value={form.phone} onChange={(e) => set('phone', e.target.value)} placeholder="+91…" /></Field>
            <Field label="Address" required><Input value={form.address} onChange={(e) => set('address', e.target.value)} /></Field>
          </div>
        </Card>
        <div style={{ height: 18 }} />
        <Card title="Employment & income">
          <div className="form-row">
            <Field label="Employment type" required>
              <Select value={form.employmentType} onChange={(e) => set('employmentType', e.target.value)}>
                {EMPLOYMENT.map((x) => <option key={x} value={x}>{x.replace('_', ' ')}</option>)}
              </Select>
            </Field>
            <Field label="Monthly income" required><MoneyInput value={form.monthlyIncome} onChange={(v) => set('monthlyIncome', v)} /></Field>
          </div>
          <Field label="Existing monthly obligations" hint="Total of your current EMIs / fixed obligations.">
            <MoneyInput value={form.existingMonthlyObligations} onChange={(v) => set('existingMonthlyObligations', v)} />
          </Field>
          <Button type="submit" disabled={busy}>{busy ? 'Saving…' : 'Save changes'}</Button>
        </Card>
      </form>
    </>
  );
}
