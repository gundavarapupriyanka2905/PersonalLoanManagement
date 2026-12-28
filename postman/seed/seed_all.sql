-- PLMS seed test data. Run after the services have started (Flyway created the tables).
-- Order matters only for readability; each block selects its own schema.

-- Run against auth_db. Demo customers, password: Password@123
USE auth_db;
INSERT INTO users (id,email,password_hash,status) VALUES
  ('11111111-1111-1111-1111-111111110001','customer1@plms.local','$2b$10$JA2RO2CwcYLXTiqgcNxfXeMYuqwmGN52C8pR55QyF7J6ibry1pUQy','ACTIVE'),
  ('11111111-1111-1111-1111-111111110002','customer2@plms.local','$2b$10$JA2RO2CwcYLXTiqgcNxfXeMYuqwmGN52C8pR55QyF7J6ibry1pUQy','ACTIVE'),
  ('11111111-1111-1111-1111-111111110003','customer3@plms.local','$2b$10$JA2RO2CwcYLXTiqgcNxfXeMYuqwmGN52C8pR55QyF7J6ibry1pUQy','ACTIVE');
INSERT INTO user_roles (user_id,role_code) VALUES
  ('11111111-1111-1111-1111-111111110001','CUSTOMER'),('11111111-1111-1111-1111-111111110002','CUSTOMER'),('11111111-1111-1111-1111-111111110003','CUSTOMER');

-- Run against customer_db. Profiles for the demo customers.
USE customer_db;
INSERT INTO customer_profile
  (id,user_id,full_name,date_of_birth,phone,address,employment_type,monthly_income,existing_monthly_obligations,version)
VALUES
  ('11111111-1111-1111-1111-111111110001-p','11111111-1111-1111-1111-111111110001','Aarav Sharma','1992-04-10','+91 90000 00001','Gachibowli, Hyderabad','SALARIED',95000.00,15000.00,0),
  ('11111111-1111-1111-1111-111111110002-p','11111111-1111-1111-1111-111111110002','Diya Patel','1996-11-22','+91 90000 00002','Kondapur, Hyderabad','SELF_EMPLOYED',60000.00,8000.00,0),
  ('11111111-1111-1111-1111-111111110003-p','11111111-1111-1111-1111-111111110003','Rohan Mehta','1988-01-05','+91 90000 00003','Madhapur, Hyderabad','SALARIED',130000.00,40000.00,0);

-- Run against product_db. A fixed-id product the seeded applications reference.
USE product_db;
INSERT INTO loan_product
  (id,code,name,description,min_amount,max_amount,min_months,max_months,annual_rate,processing_fee_percent,interest_method,policy_version,active)
VALUES
  ('22222222-2222-2222-2222-222222220001','PERSONAL-FLEX-SEED','Personal Flex Loan (seed)','Fixed-id product for seeded test applications.',
   50000.00,1500000.00,6,60,12.000,1.000,'REDUCING_BALANCE','PERSONAL-2026.1',TRUE);

-- Run against application_db. Sample applications across states for customer1.
USE application_db;
INSERT INTO loan_application
  (id,customer_id,product_id,requested_amount,requested_months,purpose,status,policy_version,terms_snapshot,version,submitted_at)
VALUES
  ('33333333-0000-0000-0000-000000000001','11111111-1111-1111-1111-111111110001','22222222-2222-2222-2222-222222220001',200000.00,24,'Medical expenses','DRAFT',NULL,NULL,0,NULL),
  ('33333333-0000-0000-0000-000000000002','11111111-1111-1111-1111-111111110001','22222222-2222-2222-2222-222222220001',350000.00,36,'Home improvement','SUBMITTED','PERSONAL-2026.1','{"productId":"22222222-2222-2222-2222-222222220001","code":"PERSONAL-FLEX","name":"Personal Flex Loan","annualRate":12.0,"processingFeePercent":1.0,"interestMethod":"REDUCING_BALANCE","minAmount":50000,"maxAmount":1500000,"minMonths":6,"maxMonths":60,"policyVersion":"PERSONAL-2026.1"}',0,NOW()),
  ('33333333-0000-0000-0000-000000000003','11111111-1111-1111-1111-111111110001','22222222-2222-2222-2222-222222220001',500000.00,48,'Debt consolidation','UNDER_REVIEW','PERSONAL-2026.1','{"productId":"22222222-2222-2222-2222-222222220001","code":"PERSONAL-FLEX","name":"Personal Flex Loan","annualRate":12.0,"processingFeePercent":1.0,"interestMethod":"REDUCING_BALANCE","minAmount":50000,"maxAmount":1500000,"minMonths":6,"maxMonths":60,"policyVersion":"PERSONAL-2026.1"}',0,NOW()),
  ('33333333-0000-0000-0000-000000000004','11111111-1111-1111-1111-111111110001','22222222-2222-2222-2222-222222220001',300000.00,36,'Wedding','APPROVED','PERSONAL-2026.1','{"productId":"22222222-2222-2222-2222-222222220001","code":"PERSONAL-FLEX","name":"Personal Flex Loan","annualRate":12.0,"processingFeePercent":1.0,"interestMethod":"REDUCING_BALANCE","minAmount":50000,"maxAmount":1500000,"minMonths":6,"maxMonths":60,"policyVersion":"PERSONAL-2026.1"}',0,NOW()),
  ('33333333-0000-0000-0000-000000000005','11111111-1111-1111-1111-111111110001','22222222-2222-2222-2222-222222220001',250000.00,24,'Education','ACTIVE','PERSONAL-2026.1','{"productId":"22222222-2222-2222-2222-222222220001","code":"PERSONAL-FLEX","name":"Personal Flex Loan","annualRate":12.0,"processingFeePercent":1.0,"interestMethod":"REDUCING_BALANCE","minAmount":50000,"maxAmount":1500000,"minMonths":6,"maxMonths":60,"policyVersion":"PERSONAL-2026.1"}',0,NOW());

INSERT INTO application_status_history (id,application_id,from_status,to_status,note,actor_id) VALUES
  (UUID(),'33333333-0000-0000-0000-000000000001',NULL,'DRAFT','Seed: draft created','11111111-1111-1111-1111-111111110001'),
  (UUID(),'33333333-0000-0000-0000-000000000002',NULL,'DRAFT','Seed: draft created','11111111-1111-1111-1111-111111110001'),
  (UUID(),'33333333-0000-0000-0000-000000000002','DRAFT','SUBMITTED','Seed: submitted','11111111-1111-1111-1111-111111110001'),
  (UUID(),'33333333-0000-0000-0000-000000000003',NULL,'DRAFT','Seed: draft created','11111111-1111-1111-1111-111111110001'),
  (UUID(),'33333333-0000-0000-0000-000000000003','DRAFT','SUBMITTED','Seed: submitted','11111111-1111-1111-1111-111111110001'),
  (UUID(),'33333333-0000-0000-0000-000000000003','SUBMITTED','UNDER_REVIEW','Seed: review started',NULL),
  (UUID(),'33333333-0000-0000-0000-000000000004',NULL,'DRAFT','Seed: draft created','11111111-1111-1111-1111-111111110001'),
  (UUID(),'33333333-0000-0000-0000-000000000004','DRAFT','SUBMITTED','Seed: submitted','11111111-1111-1111-1111-111111110001'),
  (UUID(),'33333333-0000-0000-0000-000000000004','SUBMITTED','UNDER_REVIEW','Seed: review started',NULL),
  (UUID(),'33333333-0000-0000-0000-000000000004','UNDER_REVIEW','APPROVED','Seed: approved',NULL),
  (UUID(),'33333333-0000-0000-0000-000000000005',NULL,'DRAFT','Seed: draft created','11111111-1111-1111-1111-111111110001'),
  (UUID(),'33333333-0000-0000-0000-000000000005','DRAFT','SUBMITTED','Seed: submitted','11111111-1111-1111-1111-111111110001'),
  (UUID(),'33333333-0000-0000-0000-000000000005','SUBMITTED','UNDER_REVIEW','Seed: review started',NULL),
  (UUID(),'33333333-0000-0000-0000-000000000005','UNDER_REVIEW','APPROVED','Seed: approved',NULL),
  (UUID(),'33333333-0000-0000-0000-000000000005','APPROVED','DISBURSEMENT_PENDING','Seed: queued',NULL),
  (UUID(),'33333333-0000-0000-0000-000000000005','DISBURSEMENT_PENDING','ACTIVE','Seed: activated',NULL);

