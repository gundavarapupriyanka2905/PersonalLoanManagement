-- Run against customer_db. Profiles for the demo customers.
USE customer_db;
INSERT INTO customer_profile
  (id,user_id,full_name,date_of_birth,phone,address,employment_type,monthly_income,existing_monthly_obligations,version)
VALUES
  ('11111111-1111-1111-1111-111111110001-p','11111111-1111-1111-1111-111111110001','Aarav Sharma','1992-04-10','+91 90000 00001','Gachibowli, Hyderabad','SALARIED',95000.00,15000.00,0),
  ('11111111-1111-1111-1111-111111110002-p','11111111-1111-1111-1111-111111110002','Diya Patel','1996-11-22','+91 90000 00002','Kondapur, Hyderabad','SELF_EMPLOYED',60000.00,8000.00,0),
  ('11111111-1111-1111-1111-111111110003-p','11111111-1111-1111-1111-111111110003','Rohan Mehta','1988-01-05','+91 90000 00003','Madhapur, Hyderabad','SALARIED',130000.00,40000.00,0);
