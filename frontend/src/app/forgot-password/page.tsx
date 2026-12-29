import type { Metadata } from "next";
import { AuthLayout } from "@/app/components/layout/AuthLayout";
import { ForgotPasswordForm } from "./ForgotPasswordForm";

export const metadata: Metadata = {
  title: "Reset Password | TRACKORA",
  description: "Recover access to your Trackora organisation workspace via email OTP.",
};

export default function ForgotPasswordPage() {
  return (
    <AuthLayout
      eyebrow="ACCOUNT RECOVERY"
      asideTitle="Reset your Trackora workspace password securely."
      asideDescription="Verify your work email with a time-limited 6-digit OTP before setting a new administrator password."
      formTitle="Forgot Password"
      formSubtitle="Enter your registered work email to receive a 6-digit OTP."
    >
      <ForgotPasswordForm />
    </AuthLayout>
  );
}
