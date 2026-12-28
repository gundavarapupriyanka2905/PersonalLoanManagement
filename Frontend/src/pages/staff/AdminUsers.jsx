import { useState } from 'react';
import { PageHeader, Card, Button, Field, Input, Select, Alert, KV } from '../../components/common/ui';
import { authApi } from '../../api/endpoints';
import { apiError } from '../../api/client';
import { useToast } from '../../components/common/Toast';
import { roleLabel } from '../../utils/roles';

const ROLES = ['LOAN_OFFICER', 'CREDIT_ANALYST', 'DOCUMENT_VERIFIER', 'LOAN_APPROVER', 'FINANCE_OFFICER', 'ADMIN'];

export default function AdminUsers() {
  const toast = useToast();
  const [form, setForm] = useState({ email: '', password: '', role: 'LOAN_OFFICER' });
  const [created, setCreated] = useState([]);
  const [busy, setBusy] = useState(false);
  const [err, setErr] = useState('');
  const set = (k) => (e) => setForm({ ...form, [k]: e.target.value });

  async function submit(e) {
    e.preventDefault(); setBusy(true); setErr('');
    try {
      const res = await authApi.createStaff(form);
      toast.success('Staff account created.');
      setCreated((c) => [{ email: res.email, role: form.role }, ...c]);
      setForm({ email: '', password: '', role: form.role });
    } catch (e2) { setErr(apiError(e2)); } finally { setBusy(false); }
  }

  return (
    <>
      <PageHeader title="Staff users" subtitle="Create staff accounts and assign a role." />
      <div className="grid cols-2">
        <Card title="Create staff account">
          <Alert type="err">{err}</Alert>
          <form onSubmit={submit}>
            <Field label="Email" required><Input type="email" value={form.email} onChange={set('email')} required /></Field>
            <Field label="Temporary password" required hint="At least 8 characters.">
              <Input type="password" value={form.password} onChange={set('password')} required />
            </Field>
            <Field label="Role" required>
              <Select value={form.role} onChange={set('role')}>
                {ROLES.map((r) => <option key={r} value={r}>{roleLabel(r)}</option>)}
              </Select>
            </Field>
            <Button type="submit" disabled={busy}>{busy ? 'Creating…' : 'Create account'}</Button>
          </form>
        </Card>
        <Card title="Created this session">
          {created.length === 0 ? <p className="small muted">Accounts you create will appear here.</p>
            : created.map((c, i) => <KV key={i} k={c.email}>{roleLabel(c.role)}</KV>)}
        </Card>
      </div>
    </>
  );
}
