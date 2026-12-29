import { expect, test } from "@playwright/test";

const liveBackendEnabled = Boolean(process.env.E2E_LIVE_BACKEND);

test.describe("Trackora Live Backend Customer Journey (Requires PostgreSQL + Spring Boot)", () => {
  test.skip(!liveBackendEnabled, "Set E2E_LIVE_BACKEND=1 with running Spring Boot & PostgreSQL to execute live E2E.");

  test("registration submits to backend and transitions to OTP verification", async ({ page }) => {
    const suffix = Date.now();
    await page.goto("/register");
    await page.fill("#reg-org", `Phase13 Test Org ${suffix}`);
    await page.fill("#reg-name", "Phase13 Admin");
    await page.fill("#reg-email", `phase13-${suffix}@example.com`);
    await page.fill("#reg-password", "StrongPassword@123");
    await page.locator('input[type="checkbox"]').check();
    await page.getByRole("button", { name: /Create Organisation Workspace/i }).click();
    await expect(page.getByText(/Verify your work email/i)).toBeVisible();
  });

  test("protected backend APIs reject anonymous requests and forgot-password handles recovery safely", async ({ page, request }) => {
    const subRes = await request.get("http://localhost:8080/api/v1/billing/subscriptions");
    expect(subRes.status()).toBe(401);

    const adminRes = await request.get("http://localhost:8080/api/v1/admin/billing/revenue");
    expect(adminRes.status()).toBe(401);

    await page.goto("/forgot-password");
    await page.fill("#fp-email", "nonexistent-phase17@example.com");
    await page.getByRole("button", { name: /Send 6-Digit Reset OTP/i }).click();
    await expect(page.locator("#fp-otp")).toBeVisible();
  });
});
