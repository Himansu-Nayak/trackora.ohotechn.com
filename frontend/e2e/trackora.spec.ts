import { expect, test } from "@playwright/test";

test.describe("Trackora Public, Auth & Workspace UI Verification", () => {
  test("homepage renders Trackora brand and 4 core modules", async ({ page }) => {
    await page.goto("/");
    await expect(page).toHaveTitle(/TRACKORA/i);
    await expect(page.getByRole("heading", { name: /Record, Capture & Monitor Employee Activities/i }).first()).toBeVisible();
    await expect(page.getByRole("heading", { name: /Control, Restrict & Stop Unwanted Activities/i }).first()).toBeVisible();
    await expect(page.getByRole("heading", { name: /Trackora Alert Settings, Configurations & Add-ons/i }).first()).toBeVisible();
    await expect(page.getByRole("heading", { name: /AI-Based Employee Analytics/i }).first()).toBeVisible();
  });

  test("pricing page displays ₹2,000 + GST and ₹10,000 + GST (5 + 1 Year Free) with Antivirus", async ({
    page,
  }) => {
    await page.goto("/pricing");
    await expect(page.getByText("₹2,000", { exact: true })).toBeVisible();
    await expect(page.getByText("₹10,000", { exact: true })).toBeVisible();
    await expect(page.getByRole("heading", { name: /5 Years \+ 1 Year Free/i })).toBeVisible();
    await expect(page.getByText("In-built Antivirus Included")).toBeVisible();
  });

  test("login, register, and forgot-password forms validate inputs cleanly", async ({
    page,
  }) => {
    await page.goto("/login");
    await expect(page.getByRole("link", { name: /Forgot password\?/i })).toBeVisible();
    await page.getByRole("button", { name: /Sign In to Workspace/i }).click();
    await expect(page.getByText(/Enter a valid work email address/i)).toBeVisible();

    await page.goto("/forgot-password");
    await expect(page.getByRole("heading", { name: /Forgot Password/i })).toBeVisible();

    await page.goto("/register");
    await expect(page.getByRole("button", { name: /Create Organisation Workspace/i })).toBeVisible();
  });

  test("dashboard workspace routes render without runtime errors", async ({ page }) => {
    const errors: string[] = [];
    page.on("pageerror", (err) => errors.push(err.message));

    for (const route of [
      "/dashboard",
      "/dashboard/crm",
      "/dashboard/documents",
      "/dashboard/workflows",
      "/dashboard/support",
      "/dashboard/approvals",
      "/dashboard/billing",
      "/dashboard/software",
      "/admin/revenue",
      "/admin/subscriptions",
      "/admin/trials",
      "/admin/payments",
      "/admin/software",
      "/onboarding",
    ]) {
      await page.goto(route);
      await expect(page.locator("h1").first()).toBeVisible();
    }
    expect(errors).toEqual([]);
  });

  test("desktop (1440px), tablet (768px), and mobile (390px) have no horizontal overflow", async ({
    page,
  }) => {
    for (const vp of [
      { width: 1440, height: 900 },
      { width: 768, height: 1024 },
      { width: 390, height: 844 },
    ]) {
      await page.setViewportSize(vp);
      for (const route of ["/", "/pricing", "/login"]) {
        await page.goto(route);
        const hasOverflow = await page.evaluate(
          () => document.documentElement.scrollWidth > window.innerWidth + 1
        );
        expect(hasOverflow).toBe(false);
      }
    }
  });
});
