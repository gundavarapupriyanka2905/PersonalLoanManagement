import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import AuthLayout from '../../layouts/AuthLayout';
import { Field, Input, Button, Alert } from '../../components/common/ui';
import { useAuth } from '../../context/AuthContext';
import { isStaff } from '../../utils/roles';
import { apiError } from '../../api/client';

export default function LoginPage() {
  const { login } = useAuth();
  const nav = useNavigate();
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [err, setErr] = useState('');
  const [busy, setBusy] = useState(false);

  async function submit(e) {
    e.preventDefault();
    setErr(''); setBusy(true);
    try {
      const s = await login(email, password);
      nav(isStaff(s.roles) ? '/staff' : '/app', { replace: true });
    } catch (e2) {
      setErr(apiError(e2, 'Invalid email or password.'));
    } finally { setBusy(false); }
  }

  return (
    <AuthLayout>
      <h2>Welcome back</h2>
      <p className="muted small" style={{ margin: '6px 0 20px' }}>Sign in to continue to your portal.</p>
      <Alert type="err">{err}</Alert>
      <form onSubmit={submit}>
        <Field label="Email address" required>
          <Input type="email" value={email} onChange={(e) => setEmail(e.target.value)}
                 placeholder="you@example.com" required autoFocus />
        </Field>
        <Field label="Password" required>
          <Input type="password" value={password} onChange={(e) => setPassword(e.target.value)}
                 placeholder="Your password" required />
        </Field>
        <Button type="submit" block disabled={busy}>{busy ? 'Signing in…' : 'Sign in'}</Button>
      </form>
      <div className="spread" style={{ marginTop: 16 }}>
        <Link to="/forgot-password" className="small">Forgot password?</Link>
        <Link to="/register" className="small">Create customer account</Link>
      </div>
      <div className="alert info" style={{ marginTop: 20 }}>
        <div>
          <strong>Demo accounts</strong> (password <code>Password@123</code>):<br />
          admin@plms.local, officer@plms.local, analyst@plms.local,<br />
          verifier@plms.local, approver@plms.local, finance@plms.local
        </div>
      </div>
      <p className="small muted" style={{ marginTop: 14 }}>Security note: never share your password or OTP.</p>
    </AuthLayout>
  );
}
