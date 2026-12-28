# PLMS test data

Two ways to get data flowing for testing.

## 1. Postman collection (recommended)

`PLMS.postman_collection.json` + `PLMS.postman_environment.json`

- Import both into Postman and select the **PLMS Local** environment.
- Start the backend first (Eureka, Gateway, all 12 services). Flyway seeds the staff accounts and loan products.
- Run the whole collection with the **Collection Runner** in order, or send requests top to bottom.

What it does: logs in as every seeded role, registers a fresh customer, completes a profile, discovers a
product, then drives a full lifecycle (draft → submit → review → credit → eligibility → document verify →
recommend → approve → disburse → loan account + EMI schedule → repayment → notifications → audit). It ends
with negative/security checks (401, 403, invalid login, 400 validation).

Tokens and IDs are captured automatically into collection variables by test scripts, including a token per
role (`customerToken`, `officerToken`, `analystToken`, `verifierToken`, `approverToken`, `financeToken`,
`adminToken`). Idempotency keys are set for the disbursement and repayment requests, and each is sent twice
to prove no duplicate is created.

One manual step: **Documents > Upload** needs you to pick a local PDF/JPG/PNG in the form-data `file` field.

Base URL defaults to `http://localhost:8080` (the gateway). Change `baseUrl` if yours differs.

Seeded staff logins (password `Password@123`): `admin@`, `officer@`, `analyst@`, `verifier@`, `approver@`,
`finance@` `plms.local`.

## 2. Seed SQL (optional, for pre-populated data)

`seed/` inserts three demo customers (password `Password@123`), their profiles, a fixed product, and five
applications for `customer1@plms.local` spanning DRAFT, SUBMITTED, UNDER_REVIEW, APPROVED and ACTIVE — so the
staff queues and dashboards show data without running the full flow.

Run after the services have started (so Flyway has created the tables). Either run the per-schema files in
order, or the combined file:

```bash
mysql -u root -p < seed/seed_all.sql
```

(or paste into HeidiSQL). UUIDs are fixed and consistent across `auth_db`, `customer_db`, `product_db` and
`application_db`, so the references line up. Re-running will hit unique-key conflicts on the fixed ids — clear
the rows first if you need to reseed.
