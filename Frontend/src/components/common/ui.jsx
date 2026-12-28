import { statusTone, statusLabel } from '../../utils/status';

export function Spinner() { return <div className="center-screen"><div className="spinner" /></div>; }

export function Button({ variant = 'primary', size, block, children, ...rest }) {
  const cls = ['btn', `btn-${variant}`, size === 'sm' ? 'btn-sm' : '', block ? 'btn-block' : ''].join(' ').trim();
  return <button className={cls} {...rest}>{children}</button>;
}

export function Card({ title, actions, children, pad = true, className = '' }) {
  return (
    <div className={`card ${className}`}>
      {title && <div className="card-head"><h3>{title}</h3>{actions}</div>}
      <div className={pad ? 'card-pad' : ''}>{children}</div>
    </div>
  );
}

export function PageHeader({ title, subtitle, actions }) {
  return (
    <div className="page-head">
      <div>
        <h1>{title}</h1>
        {subtitle && <div className="sub">{subtitle}</div>}
      </div>
      {actions && <div className="row wrap">{actions}</div>}
    </div>
  );
}

export function StatusBadge({ status }) {
  return <span className={`badge ${statusTone(status)}`}>{statusLabel(status)}</span>;
}

export function EmptyState({ icon = '📭', title = 'Nothing here yet', hint }) {
  return <div className="empty"><div className="ic">{icon}</div><div style={{ fontWeight: 600 }}>{title}</div>{hint && <div className="small">{hint}</div>}</div>;
}

export function Alert({ type = 'info', children }) {
  return children ? <div className={`alert ${type}`}>{children}</div> : null;
}

export function Field({ label, required, error, hint, children }) {
  return (
    <div className="field">
      {label && <label>{label}{required && <span className="req"> *</span>}</label>}
      {children}
      {hint && !error && <div className="hint">{hint}</div>}
      {error && <div className="error">{error}</div>}
    </div>
  );
}

export function Input({ error, ...rest }) {
  return <input className={`input ${error ? 'err' : ''}`} {...rest} />;
}

export function Select({ children, ...rest }) {
  return <select className="select" {...rest}>{children}</select>;
}

export function MoneyInput({ value, onChange, ...rest }) {
  return (
    <div className="input-affix">
      <span className="prefix">₹</span>
      <input className="input" inputMode="decimal" value={value}
        onChange={(e) => onChange(e.target.value.replace(/[^0-9.]/g, ''))} {...rest} />
    </div>
  );
}

export function Modal({ open, title, children, onClose, footer }) {
  if (!open) return null;
  return (
    <div className="modal-overlay" onClick={onClose}>
      <div className="modal" onClick={(e) => e.stopPropagation()}>
        {title && <div className="m-head">{title}</div>}
        <div className="m-body">{children}</div>
        {footer && <div className="m-foot">{footer}</div>}
      </div>
    </div>
  );
}

export function Steps({ steps, current }) {
  return (
    <div className="steps">
      {steps.map((s, i) => {
        const cls = i === current ? 'active' : i < current ? 'done' : '';
        return <div key={s} className={`step ${cls}`}><span className="n">{i < current ? '✓' : i + 1}</span>{s}</div>;
      })}
    </div>
  );
}

export function KV({ k, children }) {
  return <div className="kv"><span className="k">{k}</span><span className="v">{children}</span></div>;
}
