INSERT INTO loan_product
  (id, code, name, description, min_amount, max_amount, min_months, max_months, annual_rate, processing_fee_percent, interest_method, policy_version, active)
VALUES
  (UUID(), 'PERSONAL-FLEX', 'Personal Flex Loan',
   'Flexible unsecured personal loan for everyday needs with a wide tenure range.',
   50000.00, 1500000.00, 6, 60, 12.000, 1.000, 'REDUCING_BALANCE', 'PERSONAL-2026.1', TRUE),
  (UUID(), 'PERSONAL-PLUS', 'Personal Plus Loan',
   'Higher-value personal loan with competitive rates for salaried applicants.',
   100000.00, 3000000.00, 12, 72, 10.500, 1.250, 'REDUCING_BALANCE', 'PERSONAL-2026.1', TRUE),
  (UUID(), 'DEBT-CONSOLIDATION', 'Debt Consolidation Loan',
   'Consolidate existing obligations into a single predictable monthly payment.',
   75000.00, 2000000.00, 12, 60, 13.500, 1.500, 'REDUCING_BALANCE', 'PERSONAL-2026.1', TRUE);
