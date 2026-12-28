-- Run against product_db. A fixed-id product the seeded applications reference.
USE product_db;
INSERT INTO loan_product
  (id,code,name,description,min_amount,max_amount,min_months,max_months,annual_rate,processing_fee_percent,interest_method,policy_version,active)
VALUES
  ('22222222-2222-2222-2222-222222220001','PERSONAL-FLEX-SEED','Personal Flex Loan (seed)','Fixed-id product for seeded test applications.',
   50000.00,1500000.00,6,60,12.000,1.000,'REDUCING_BALANCE','PERSONAL-2026.1',TRUE);
