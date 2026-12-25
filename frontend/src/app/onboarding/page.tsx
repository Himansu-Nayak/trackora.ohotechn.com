import type { Metadata } from "next";
import Link from "next/link";
import { ArrowRight } from "lucide-react";
import { PublicPageLayout } from "@/app/components/layout/PublicPageLayout";
import { OnboardingClient } from "./OnboardingClient";

export const metadata: Metadata = {
  title: "Organisation Onboarding | TRACKORA",
  description: "Guided workspace setup checklist for Trackora organisations.",
};

export default function OnboardingPage() {
  return (
    <PublicPageLayout
      eyebrow="WORKSPACE ONBOARDING"
      title="Prepare your organisation workspace in three structured steps."
      lead="Complete privacy notice configuration, department mapping, and baseline policy rules before enrolling managed devices."
    >
      <OnboardingClient />

      <div className="mt-6">
        <Link
          href="/dashboard"
          className="inline-flex min-h-[44px] items-center gap-2 rounded-[2px] bg-[#F58220] px-5 py-2.5 text-sm font-bold text-[#0B1220] focus-visible:outline-2 focus-visible:outline-[#0B1220]"
        >
          <span>Open Organisation Dashboard</span>
          <ArrowRight size={15} aria-hidden="true" />
        </Link>
      </div>
    </PublicPageLayout>
  );
}
