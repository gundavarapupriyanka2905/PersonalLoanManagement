# PLMS Frontend — React 19

Role-aware web client for the Personal Loan Management System. Customers apply for and manage loans;
staff (loan officer, credit analyst, document verifier, approver, finance officer, admin) work their
queues. Talks only to the API Gateway.

Stack: React 19, React Router 7, Axios, Vite 6. Plain CSS design system (no UI framework dependency).

## Prerequisites

- Node 20+
- The PLMS backend running, with the gateway reachable (default `http://localhost:8080`).

## Setup

```bash
cp .env.example .env     # set VITE_API_BASE_URL if the gateway is not on :8080
npm install
npm run dev              # http://localhost:5173
```

Production build: `npm run build` (output in `dist/`), preview with `npm run preview`.

The gateway's CORS config already allows `http://localhost:5173`.

## Sign in

Customers self-register. Staff use the seeded accounts (password `Password@123`):
admin@plms.local, officer@plms.local, analyst@plms.local, verifier@plms.local,
approver@plms.local, finance@plms.local. After login the app routes to the customer portal or the
staff workspace based on the token's roles.

## What's included

Customer portal
- Dashboard with summary tiles and notifications
- Profile (personal, employment, income)
- Loan products + EMI calculator
- Application wizard (product → details → review → submit)
- Application detail: status timeline, document upload and viewing, eligibility outcome
- My loans: amortization schedule and simulated, idempotent EMI repayment

Staff workspace
- Role-aware dashboard and sidebar
- Application queue + review workspace: start review, run eligibility and synthetic credit,
  record a recommendation, and (approver) approve/reject/return with maker-checker
- Approvals include a default decision comment when none is provided and notify the customer
- Document verification queue with document viewing, decisions and reason codes
- Finance workbench: idempotent disbursement that activates the loan account and EMI schedule
- Overdue monitoring
- Admin: product catalogue CRUD, staff user creation, audit log

## How it talks to the backend

- `src/api/client.js` — Axios instance; attaches the access token and a correlation id, and
  transparently refreshes on a 401 using the refresh token (single-flight).
- `src/api/endpoints.js` — typed wrappers per service, all under `/api/v1/*` through the gateway.
- Cross-service flows (submit → eligibility → credit → documents → approval → disbursement →
  account) are orchestrated here in the client, matching the backend's decoupled design.

## Notes

- Tokens are kept in `localStorage` for simplicity; a production build should weigh httpOnly cookies
  + CSRF protection (see the case study's security section).
- Navigation is role-filtered for usability only; every backend API enforces authorization and
  ownership server-side regardless of what the UI shows.
- Money is formatted as INR; adjust `src/utils/format.js` for another locale/currency.
