// Map domain statuses to a visual tone and a customer-safe label.
const MAP = {
  DRAFT: ['muted', 'Draft'],
  SUBMITTED: ['info', 'Submitted'],
  UNDER_REVIEW: ['info', 'Under review'],
  RETURNED_FOR_CORRECTION: ['warn', 'Returned for correction'],
  APPROVED: ['ok', 'Approved'],
  REJECTED: ['err', 'Rejected'],
  DISBURSEMENT_PENDING: ['info', 'Disbursement pending'],
  ACTIVE: ['ok', 'Active'],
  CLOSED: ['muted', 'Closed'],
  WITHDRAWN: ['muted', 'Withdrawn'],
  // eligibility
  ELIGIBLE: ['ok', 'Eligible'],
  NOT_ELIGIBLE: ['err', 'Not eligible'],
  MANUAL_REVIEW: ['warn', 'Manual review'],
  // rules / credit / docs / payments
  PASS: ['ok', 'Pass'], FAIL: ['err', 'Fail'], REVIEW: ['warn', 'Review'], PENDING: ['warn', 'Pending'],
  COMPLETED: ['ok', 'Completed'],
  PENDING_REVIEW: ['warn', 'Pending review'],
  VERIFIED: ['ok', 'Verified'],
  RESUBMISSION_REQUIRED: ['warn', 'Resubmission required'],
  SUCCEEDED: ['ok', 'Succeeded'], SUCCESS: ['ok', 'Success'],
  FAILED: ['err', 'Failed'], UNKNOWN: ['warn', 'Unknown'],
  DUE: ['info', 'Due'], PAID: ['ok', 'Paid'], OVERDUE: ['err', 'Overdue'],
  EXCELLENT: ['ok', 'Excellent'], GOOD: ['ok', 'Good'], FAIR: ['warn', 'Fair'], POOR: ['err', 'Poor'],
};

export function statusTone(status) { return (MAP[status] || ['muted', status])[0]; }
export function statusLabel(status) { return (MAP[status] || ['muted', status])[1]; }
