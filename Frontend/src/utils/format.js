const inr = new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR', maximumFractionDigits: 2 });

export const money = (v) => (v === null || v === undefined || v === '') ? '-' : inr.format(Number(v));
export const number = (v) => (v === null || v === undefined) ? '-' : new Intl.NumberFormat('en-IN').format(Number(v));

export function date(v) {
  if (!v) return '-';
  const d = new Date(v);
  return d.toLocaleDateString('en-IN', { day: '2-digit', month: 'short', year: 'numeric' });
}
export function dateTime(v) {
  if (!v) return '-';
  const d = new Date(v);
  return d.toLocaleString('en-IN', { day: '2-digit', month: 'short', year: 'numeric', hour: '2-digit', minute: '2-digit' });
}

export function titleCase(s) {
  if (!s) return '';
  return String(s).toLowerCase().replace(/_/g, ' ').replace(/\b\w/g, (c) => c.toUpperCase());
}
