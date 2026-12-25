import type { Metadata } from "next";
import { AuthLayout } from "@/app/components/layout/AuthLayout";
import { RegisterForm } from "./RegisterForm";

export const metadata: Metadata = {
  title: "Register Organisation | TRACKORA",
  description:
    "Create an isolated multi-tenant Trackora workspace for your organisation.",
};

export default function RegisterPage() {
  return (
    <AuthLayout
      eyebrow="ORGANISATION ONBOARDING"
      asideTitle="Provision an isolated workspace for your organisation."
      asideDescription="Register your primary Organisation Administrator account to configure departments, transparent policies, and role-based access."
      formTitle="Register Organisation"
      formSubtitle="Set up your workspace identity and primary administrator."
    >
      <RegisterForm />
    </AuthLayout>
  );
}
