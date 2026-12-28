export const ROLE = {
  CUSTOMER: 'CUSTOMER',
  LOAN_OFFICER: 'LOAN_OFFICER',
  CREDIT_ANALYST: 'CREDIT_ANALYST',
  DOCUMENT_VERIFIER: 'DOCUMENT_VERIFIER',
  LOAN_APPROVER: 'LOAN_APPROVER',
  FINANCE_OFFICER: 'FINANCE_OFFICER',
  ADMIN: 'ADMIN',
};

export const roleLabel = (r) => ({
  CUSTOMER: 'Customer', LOAN_OFFICER: 'Loan Officer', CREDIT_ANALYST: 'Credit Analyst',
  DOCUMENT_VERIFIER: 'Document Verifier', LOAN_APPROVER: 'Loan Approver',
  FINANCE_OFFICER: 'Finance Officer', ADMIN: 'Administrator',
}[r] || r);

export const hasAny = (roles, ...wanted) => (roles || []).some((r) => wanted.includes(r));
export const isStaff = (roles) => hasAny(roles, 'LOAN_OFFICER','CREDIT_ANALYST','DOCUMENT_VERIFIER','LOAN_APPROVER','FINANCE_OFFICER','ADMIN');
