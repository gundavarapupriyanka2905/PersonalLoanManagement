import { api } from './client';

export const authApi = {
  register: (body) => api.post('/api/v1/auth/register', body).then(r => r.data),
  login: (body) => api.post('/api/v1/auth/login', body).then(r => r.data),
  logout: () => api.post('/api/v1/auth/logout').then(r => r.data),
  createStaff: (body) => api.post('/api/v1/auth/users', body).then(r => r.data),
  resetRequest: (body) => api.post('/api/v1/auth/password-reset/request', body).then(r => r.data),
  resetConfirm: (body) => api.post('/api/v1/auth/password-reset/confirm', body).then(r => r.data),
};

export const customerApi = {
  me: () => api.get('/api/v1/customers/me').then(r => r.data),
  update: (body) => api.put('/api/v1/customers/me', body).then(r => r.data),
  byUser: (userId) => api.get(`/api/v1/customers/${userId}`).then(r => r.data),
};

export const productApi = {
  list: (page = 0, size = 12) => api.get('/api/v1/loan-products', { params: { page, size } }).then(r => r.data),
  get: (id) => api.get(`/api/v1/loan-products/${id}`).then(r => r.data),
  create: (body) => api.post('/api/v1/loan-products', body).then(r => r.data),
  update: (id, body) => api.put(`/api/v1/loan-products/${id}`, body).then(r => r.data),
  deactivate: (id) => api.delete(`/api/v1/loan-products/${id}`).then(r => r.data),
  emiQuote: (body) => api.post('/api/v1/emi/quote', body).then(r => r.data),
};

export const applicationApi = {
  create: (body) => api.post('/api/v1/applications', body).then(r => r.data),
  patch: (id, body) => api.patch(`/api/v1/applications/${id}`, body).then(r => r.data),
  submit: (id) => api.post(`/api/v1/applications/${id}/submit`).then(r => r.data),
  withdraw: (id) => api.post(`/api/v1/applications/${id}/withdraw`).then(r => r.data),
  changeStatus: (id, body) => api.post(`/api/v1/applications/${id}/status`, body).then(r => r.data),
  get: (id) => api.get(`/api/v1/applications/${id}`).then(r => r.data),
  history: (id) => api.get(`/api/v1/applications/${id}/history`).then(r => r.data),
  mine: (page = 0, size = 20) => api.get('/api/v1/applications', { params: { mine: true, page, size } }).then(r => r.data),
  queue: (status, page = 0, size = 20) => api.get('/api/v1/applications', { params: { status, page, size } }).then(r => r.data),
  summary: () => api.get('/api/v1/applications/me/summary').then(r => r.data),
};

export const eligibilityApi = {
  evaluate: (body) => api.post('/api/v1/eligibility/evaluations', body).then(r => r.data),
  latest: (applicationId) => api.get('/api/v1/eligibility/assessments', { params: { applicationId } }).then(r => r.data),
};

export const creditApi = {
  assess: (body) => api.post('/api/v1/credit-assessments', body).then(r => r.data),
  latest: (applicationId) => api.get('/api/v1/credit-assessments', { params: { applicationId } }).then(r => r.data),
};

export const documentApi = {
  upload: (applicationId, category, file) => {
    const fd = new FormData();
    fd.append('applicationId', applicationId);
    fd.append('category', category);
    fd.append('file', file);
    return api.post('/api/v1/documents', fd, { headers: { 'Content-Type': 'multipart/form-data' } }).then(r => r.data);
  },
  forApplication: (applicationId) => api.get('/api/v1/documents', { params: { applicationId } }).then(r => r.data),
  download: (id) => api.get(`/api/v1/documents/${encodeURIComponent(id)}/download`, { responseType: 'blob' }).then(r => r.data),
  queue: (status = 'PENDING_REVIEW', page = 0, size = 20) =>
    api.get('/api/v1/documents/queue', { params: { status, page, size } }).then(r => r.data),
  decide: (id, body) => api.post(`/api/v1/documents/${id}/decision`, body).then(r => r.data),
};

export const approvalApi = {
  recommend: (applicationId, body) => api.post(`/api/v1/approvals/${applicationId}/recommendation`, body).then(r => r.data),
  decide: (applicationId, body) => api.post(`/api/v1/approvals/${applicationId}/decision`, body).then(r => r.data),
  summary: (applicationId) => api.get(`/api/v1/approvals/${applicationId}`).then(r => r.data),
};

export const disbursementApi = {
  create: (body, idempotencyKey) =>
    api.post('/api/v1/disbursements', body, { headers: { 'Idempotency-Key': idempotencyKey } }).then(r => r.data),
  list: (applicationId) => api.get('/api/v1/disbursements', { params: { applicationId } }).then(r => r.data),
};

export const loanAccountApi = {
  create: (body) => api.post('/api/v1/loan-accounts', body).then(r => r.data),
  get: (id) => api.get(`/api/v1/loan-accounts/${id}`).then(r => r.data),
  schedule: (id) => api.get(`/api/v1/loan-accounts/${id}/schedule`).then(r => r.data),
  mine: () => api.get('/api/v1/loan-accounts/mine').then(r => r.data),
  overdue: () => api.get('/api/v1/loan-accounts/overdue').then(r => r.data),
  close: (id) => api.post(`/api/v1/loan-accounts/${id}/closure`).then(r => r.data),
  repayments: (id) => api.get(`/api/v1/loan-accounts/${id}/repayments`).then(r => r.data),
  repay: (body, idempotencyKey) =>
    api.post('/api/v1/repayments', body, { headers: { 'Idempotency-Key': idempotencyKey } }).then(r => r.data),
};

export const notificationApi = {
  mine: () => api.get('/api/v1/notifications').then(r => r.data),
  unread: () => api.get('/api/v1/notifications/unread-count').then(r => r.data),
  markRead: (id) => api.post(`/api/v1/notifications/${id}/read`).then(r => r.data),
  create: (body) => api.post('/api/v1/notifications', body).then(r => r.data),
};

export const auditApi = {
  list: (params) => api.get('/api/v1/audit-events', { params }).then(r => r.data),
};
