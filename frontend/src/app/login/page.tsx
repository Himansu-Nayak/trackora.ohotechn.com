import type { Metadata } from "next";
import { AuthLayout } from "@/app/components/layout/AuthLayout";
import { LoginForm } from "./LoginForm";

export const metadata: Metadata = {
  title: "Sign In | TRACKORA",
  description: "Sign in to your Trackora enterprise workforce workspace.",
};

export default function LoginPage() {
  return (
    <AuthLayout
      eyebrow="WORKSPACE ACCESS"
      asideTitle="Sign in to your isolated organisation workspace."
      asideDescription="Access workforce activity summaries, policy controls, Trackora Alert security incidents, and explainable team analytics."
      formTitle="Sign In"
      formSubtitle="Use your organisation work email and password."
    >
      <LoginForm />
    </AuthLayout>
  );
}
