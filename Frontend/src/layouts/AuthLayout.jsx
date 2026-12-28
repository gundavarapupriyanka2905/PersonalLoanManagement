export default function AuthLayout({ children }) {
  return (
    <div className="auth-shell">
      <aside className="auth-aside">
        <h1>Personal Loan Portal</h1>
        <p>Apply, track and manage personal loans end to end — from application to EMI repayment —
           in one secure, role-aware workspace.</p>
        <div className="chips">
          <span>Fast eligibility</span><span>Transparent EMI</span>
          <span>Secure documents</span><span>Real-time status</span>
        </div>
      </aside>
      <main className="auth-main">
        <div className="auth-card">
          <div className="brand">● PLMS</div>
          {children}
        </div>
      </main>
    </div>
  );
}
