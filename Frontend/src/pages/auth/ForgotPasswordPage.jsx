import { useState } from 'react';
import { Link } from 'react-router-dom';
import AuthLayout from '../../layouts/AuthLayout';
import { Field, Input, Button, Alert } from '../../components/common/ui';
import { authApi } from '../../api/endpoints';

export default function ForgotPasswordPage() {
  const [email, setEmail] = useState('');
  const [done, setDone] = useState(false);
  const [busy, setBusy] = useState(false);

  async function submit(e) {
    e.preventDefault(); setBusy(true);
    try { await authApi.resetRequest({ email }); } catch { /* neutral */ }
    setDone(true); setBusy(false);
  }

  return (
    <AuthLayout>
      <h2>Reset your password</h2>
      <p className="muted small" style={{ margin: '6px 0 20px' }}>
        Enter your email and we'll send reset instructions if the address is registered.</p>
      {done ? (
        <Alert type="ok">If that address is registered, reset instructions have been sent.</Alert>
      ) : (
        <form onSubmit={submit}>
          <Field label="Email address" required>
            <Input type="email" value={email} onChange={(e) => setEmail(e.target.value)} required autoFocus />
          </Field>
          <Button type="submit" block disabled={busy}>{busy ? 'Sending…' : 'Send reset instructions'}</Button>
        </form>
      )}
      <p className="small" style={{ marginTop: 16 }}><Link to="/login">Back to sign in</Link></p>
    </AuthLayout>
  );
}
