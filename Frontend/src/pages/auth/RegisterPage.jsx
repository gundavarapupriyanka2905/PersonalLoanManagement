import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import AuthLayout from '../../layouts/AuthLayout';
import { Field, Input, Button, Alert } from '../../components/common/ui';
import { authApi } from '../../api/endpoints';
import { useAuth } from '../../context/AuthContext';
import { apiError } from '../../api/client';
import { useToast } from '../../components/common/Toast';

export default function RegisterPage() {
  const nav = useNavigate();
  const { login } = useAuth();
  const toast = useToast();
  const [form, setForm] = useState({ email: '', password: '', confirm: '' });
  const [err, setErr] = useState('');
  const [busy, setBusy] = useState(false);
  const set = (k) => (e) => setForm({ ...form, [k]: e.target.value });

  async function submit(e) {
    e.preventDefault();
    setErr('');
    if (form.password.length < 8) return setErr('Password must be at least 8 characters.');
    if (form.password !== form.confirm) return setErr('Passwords do not match.');
    setBusy(true);
    try {
      await authApi.register({ email: form.email, password: form.password });
      await login(form.email, form.password);
      toast.success('Account created. Welcome!');
      nav('/app', { replace: true });
    } catch (e2) {
      setErr(apiError(e2, 'Could not create account.'));
    } finally { setBusy(false); }
  }

  return (
    <AuthLayout>
      <h2>Create your account</h2>
      <p className="muted small" style={{ margin: '6px 0 20px' }}>Open a customer account to apply for a loan.</p>
      <Alert type="err">{err}</Alert>
      <form onSubmit={submit}>
        <Field label="Email address" required>
          <Input type="email" value={form.email} onChange={set('email')} required autoFocus />
        </Field>
        <Field label="Password" required hint="At least 8 characters.">
          <Input type="password" value={form.password} onChange={set('password')} required />
        </Field>
        <Field label="Confirm password" required>
          <Input type="password" value={form.confirm} onChange={set('confirm')} required />
        </Field>
        <Button type="submit" block disabled={busy}>{busy ? 'Creating…' : 'Create account'}</Button>
      </form>
      <p className="small" style={{ marginTop: 16 }}>Already registered? <Link to="/login">Sign in</Link></p>
    </AuthLayout>
  );
}
