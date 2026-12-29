# TRACKORA — PHASE 20 CUSTOMER BILLING

- **Frontend (`frontend/src/app/dashboard/billing/page.tsx`):**
  - Displays current entitlement status, 3-day grace banner, user/device usage progress bars (`GET /api/v1/billing/usage`), optional GSTIN/Place of Supply/Billing Address inputs, `ANNUAL` (`₹2,000 + GST`) and `EXTENDED` (`₹10,000 + GST`, 5 + 1 Year Free) plans, invoices with Print/PDF, and Payment History.
  - Phase 20 addition: **"Refresh Status"** button on `CREATED`/`PENDING` payments to query authoritative backend order status (`GET /api/v1/billing/orders/{orderId}/status`).
