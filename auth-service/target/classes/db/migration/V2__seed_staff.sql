-- Seed staff and admin accounts. Demo password for all: Password@123
-- Generated BCrypt hashes. Change these before any shared or real use.

INSERT INTO users (id, email, password_hash, status) VALUES
  ('f0121607-8be3-4ced-8b4d-fbc5d8fd5fa1', 'admin@plms.local', '$2b$10$rv7RnHWtEi5RBGDOvfksg.3tyFIMO4WDcQD7u6KWRXX3MDHBlfAvO', 'ACTIVE'),
  ('41244307-e60a-4e05-bb1b-084aa6234980', 'officer@plms.local', '$2b$10$VJoYzzZI67mfU0MotPzSTOqOZANdHaMR7kU2h960Utnv5E0h/mceS', 'ACTIVE'),
  ('b5c05909-7bad-4efe-8877-6d726ed19db6', 'analyst@plms.local', '$2b$10$v2PAjOZkn8S.3KwlNy9AOe0CX9L.c4yICLjXlpKKYiXT/vhQoIxQO', 'ACTIVE'),
  ('88b00951-4a09-45f6-9a63-ac9100011ab1', 'verifier@plms.local', '$2b$10$il8OFxhdr1l9hFi.LO7RFufSazl6zexzOGnv5UiDndMw0qgoL5EFW', 'ACTIVE'),
  ('bbda0199-ec85-405d-b4dd-ae19110ef1c4', 'approver@plms.local', '$2b$10$aaSUe.pDJZPoTs4UvClN4OvVmMhxbDgCx301hwGKFNm8qhAxaqXzO', 'ACTIVE'),
  ('6221565e-9f5b-49e9-9175-da1eaa64511b', 'finance@plms.local', '$2b$10$2OtiuPq6fHF2vOuKpl/wou87uPn3iXIAbMtHzplGY6UhT2HrDBOwa', 'ACTIVE');

INSERT INTO user_roles (user_id, role_code) VALUES
  ('f0121607-8be3-4ced-8b4d-fbc5d8fd5fa1', 'ADMIN'),
  ('41244307-e60a-4e05-bb1b-084aa6234980', 'LOAN_OFFICER'),
  ('b5c05909-7bad-4efe-8877-6d726ed19db6', 'CREDIT_ANALYST'),
  ('88b00951-4a09-45f6-9a63-ac9100011ab1', 'DOCUMENT_VERIFIER'),
  ('bbda0199-ec85-405d-b4dd-ae19110ef1c4', 'LOAN_APPROVER'),
  ('6221565e-9f5b-49e9-9175-da1eaa64511b', 'FINANCE_OFFICER');
 