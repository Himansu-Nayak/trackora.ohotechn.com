"use client";

import { useState, type FormEvent } from "react";
import Link from "next/link";
import {
  AlertCircle,
  Building2,
  CheckCircle2,
  Clock,
  Eye,
  EyeOff,
  MailCheck,
  RefreshCw,
} from "lucide-react";
import {
  ApiClientError,
  registerOrganisation,
  resendRegistrationOtp,
  verifyRegistrationOtp,
} from "@/lib/api";

interface RegisterErrors {
  organisationName?: string;
  fullName?: string;
  email?: string;
  password?: string;
  acceptedTerms?: string;
}

function toSlug(value: string): string {
  return value
    .toLowerCase()
    .trim()
    .replace(/[^a-z0-9]+/g, "-")
    .replace(/^-+|-+$/g, "");
}

export function RegisterForm() {
  const [stage, setStage] = useState<"register" | "otp" | "pending_approval">("register");
  const [organisationName, setOrganisationName] = useState("");
  const [fullName, setFullName] = useState("");
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [showPassword, setShowPassword] = useState(false);
  const [acceptedTerms, setAcceptedTerms] = useState(false);
  const [errors, setErrors] = useState<RegisterErrors>({});
  const [serverError, setServerError] = useState<string | null>(null);
  const [otp, setOtp] = useState("");
  const [devOtp, setDevOtp] = useState<string | null>(null);
  const [provisionedSlug, setProvisionedSlug] = useState<string | null>(null);
  const [submitting, setSubmitting] = useState(false);

  const workspaceSlug = toSlug(organisationName) || "your-organisation";

  async function handleRegisterSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const next: RegisterErrors = {};

    if (organisationName.trim().length < 2) {
      next.organisationName = "Organisation name must be at least 2 characters.";
    }
    if (fullName.trim().length < 2) {
      next.fullName = "Administrator full name is required.";
    }
    if (!email.trim() || !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) {
      next.email = "Enter a valid work email address.";
    }
    if (password.length < 12) {
      next.password = "Password must be at least 12 characters.";
    }
    if (!acceptedTerms) {
      next.acceptedTerms =
        "You must confirm authorised organisational deployment and accept the Terms.";
    }

    setErrors(next);
    setServerError(null);
    if (Object.keys(next).length > 0) {
      return;
    }

    setSubmitting(true);
    try {
      const res = await registerOrganisation({
        organisationName: organisationName.trim(),
        fullName: fullName.trim(),
        email: email.trim(),
        password,
        acceptedTerms,
      });
      setProvisionedSlug(res.organisationSlug);
      setDevOtp(res.devOtpPreview ?? null);
      setStage("otp");
    } catch (err) {
      setServerError(
        err instanceof ApiClientError
          ? err.message
          : "Unexpected error during organisation registration."
      );
    } finally {
      setSubmitting(false);
    }
  }

  async function handleVerifyOtp(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (!/^\d{6}$/.test(otp.trim())) {
      setServerError("Enter the 6-digit verification code sent to your email.");
      return;
    }
    setServerError(null);
    setSubmitting(true);
    try {
      const res = await verifyRegistrationOtp(email.trim(), otp.trim());
      if (res.organisationSlug) {
        setProvisionedSlug(res.organisationSlug);
      }
      setStage("pending_approval");
    } catch (err) {
      setServerError(
        err instanceof ApiClientError ? err.message : "OTP verification failed."
      );
    } finally {
      setSubmitting(false);
    }
  }

  async function handleResendOtp() {
    setServerError(null);
    setSubmitting(true);
    try {
      const res = await resendRegistrationOtp(email.trim());
      setDevOtp(res.devOtpPreview ?? null);
    } catch (err) {
      setServerError(
        err instanceof ApiClientError ? err.message : "Unable to resend OTP."
      );
    } finally {
      setSubmitting(false);
    }
  }

  if (stage === "pending_approval") {
    return (
      <div className="space-y-4">
        <div
          role="status"
          className="flex items-start gap-3 rounded border border-[#FDE68A] bg-[#FFFBEB] p-5 text-sm text-[#92400E]"
        >
          <Clock size={20} className="mt-0.5 shrink-0 text-[#F58220]" aria-hidden="true" />
          <div>
            <strong className="text-base text-[#0B1220]">
              Email Verified — Pending Admin Approval
            </strong>
            <p className="mt-1.5 text-xs leading-relaxed text-[#526075]">
              Your work email <span className="font-mono font-semibold">{email}</span> is
              verified and workspace{" "}
              <span className="font-mono font-semibold">{provisionedSlug}</span>{" "}
              has been submitted to the Trackora Admin Panel. Once an
              administrator approves your registration, you can sign in and
              activate your license.
            </p>
          </div>
        </div>

        <Link
          href="/login"
          className="inline-flex min-h-[44px] w-full items-center justify-center rounded-[2px] bg-[#0B1220] px-5 py-2.5 text-sm font-semibold text-white hover:bg-[#111D30]"
        >
          Go to Sign In
        </Link>
      </div>
    );
  }

  if (stage === "otp") {
    return (
      <form onSubmit={handleVerifyOtp} noValidate className="space-y-4">
        <div
          role="status"
          className="flex items-start gap-3 rounded border border-[#BFDBFE] bg-[#EFF6FF] p-4 text-sm text-[#1E40AF]"
        >
          <MailCheck size={18} className="mt-0.5 shrink-0" aria-hidden="true" />
          <div>
            <strong>Verify your work email</strong>
            <p className="mt-1 text-xs leading-relaxed">
              We sent a 6-digit verification code to{" "}
              <span className="font-mono font-semibold">{email}</span>. Enter it
              below to submit your workspace for Admin approval.
            </p>
          </div>
        </div>

        {devOtp && (
          <div
            role="note"
            className="rounded border border-[#FDE68A] bg-[#FFFBEB] p-3 font-mono text-xs text-[#92400E]"
          >
            Local Dev Mode OTP Preview: <strong>{devOtp}</strong>
          </div>
        )}

        {serverError && (
          <div
            role="alert"
            className="flex items-start gap-3 rounded border border-[#FECACA] bg-[#FEF2F2] p-4 text-sm text-[#991B1B]"
          >
            <AlertCircle size={18} className="mt-0.5 shrink-0" aria-hidden="true" />
            <p className="text-xs leading-relaxed">{serverError}</p>
          </div>
        )}

        <div>
          <label
            htmlFor="reg-otp"
            className="mb-1.5 block text-sm font-semibold text-[#172238]"
          >
            6-Digit Email OTP
          </label>
          <input
            id="reg-otp"
            type="text"
            inputMode="numeric"
            maxLength={6}
            value={otp}
            onChange={(e) => setOtp(e.target.value)}
            className="w-full rounded-[2px] border border-[#E4E8EE] px-3.5 py-2.5 font-mono text-base tracking-[0.3em] text-[#172238] focus:border-[#0B1220] focus:outline-2 focus:outline-[#F58220]"
            placeholder="000000"
          />
        </div>

        <button
          type="submit"
          disabled={submitting}
          className="inline-flex min-h-[44px] w-full items-center justify-center gap-2 rounded-[2px] bg-[#0B1220] px-5 py-2.5 text-sm font-semibold text-white hover:bg-[#111D30] disabled:opacity-60"
        >
          <CheckCircle2 size={16} aria-hidden="true" />
          <span>{submitting ? "Verifying..." : "Verify Email & Submit for Approval"}</span>
        </button>

        <button
          type="button"
          onClick={handleResendOtp}
          disabled={submitting}
          className="inline-flex min-h-[40px] w-full items-center justify-center gap-2 rounded-[2px] border border-[#E4E8EE] bg-white px-4 py-2 text-xs font-semibold text-[#172238] hover:bg-[#F5F6F8] disabled:opacity-60"
        >
          <RefreshCw size={14} aria-hidden="true" />
          <span>Resend Verification Code</span>
        </button>
      </form>
    );
  }

  return (
    <form onSubmit={handleRegisterSubmit} noValidate className="space-y-4">
      {serverError && (
        <div
          role="alert"
          className="flex items-start gap-3 rounded border border-[#FECACA] bg-[#FEF2F2] p-4 text-sm text-[#991B1B]"
        >
          <AlertCircle size={18} className="mt-0.5 shrink-0" aria-hidden="true" />
          <div>
            <strong>Registration failed</strong>
            <p className="mt-1 text-xs leading-relaxed">{serverError}</p>
          </div>
        </div>
      )}

      <div>
        <label
          htmlFor="reg-org"
          className="mb-1.5 block text-sm font-semibold text-[#172238]"
        >
          Organisation Name
        </label>
        <input
          id="reg-org"
          name="organisationName"
          type="text"
          value={organisationName}
          onChange={(e) => setOrganisationName(e.target.value)}
          aria-invalid={Boolean(errors.organisationName)}
          className="w-full rounded-[2px] border border-[#E4E8EE] px-3.5 py-2.5 text-sm text-[#172238] focus:border-[#0B1220] focus:outline-2 focus:outline-[#F58220]"
          placeholder="OHOTECH Enterprise"
        />
        <p className="mt-1 font-mono text-[11px] text-[#526075]">
          Workspace slug: <span className="font-semibold">{workspaceSlug}</span>
        </p>
        {errors.organisationName && (
          <p className="mt-1 flex items-center gap-1.5 text-xs font-medium text-[#B42318]">
            <AlertCircle size={14} aria-hidden="true" />
            {errors.organisationName}
          </p>
        )}
      </div>

      <div>
        <label
          htmlFor="reg-name"
          className="mb-1.5 block text-sm font-semibold text-[#172238]"
        >
          Administrator Full Name
        </label>
        <input
          id="reg-name"
          name="fullName"
          type="text"
          value={fullName}
          onChange={(e) => setFullName(e.target.value)}
          aria-invalid={Boolean(errors.fullName)}
          className="w-full rounded-[2px] border border-[#E4E8EE] px-3.5 py-2.5 text-sm text-[#172238] focus:border-[#0B1220] focus:outline-2 focus:outline-[#F58220]"
          placeholder="Himansu Nayak"
        />
        {errors.fullName && (
          <p className="mt-1 flex items-center gap-1.5 text-xs font-medium text-[#B42318]">
            <AlertCircle size={14} aria-hidden="true" />
            {errors.fullName}
          </p>
        )}
      </div>

      <div>
        <label
          htmlFor="reg-email"
          className="mb-1.5 block text-sm font-semibold text-[#172238]"
        >
          Administrator Work Email
        </label>
        <input
          id="reg-email"
          name="email"
          type="email"
          autoComplete="email"
          value={email}
          onChange={(e) => setEmail(e.target.value)}
          aria-invalid={Boolean(errors.email)}
          className="w-full rounded-[2px] border border-[#E4E8EE] px-3.5 py-2.5 text-sm text-[#172238] focus:border-[#0B1220] focus:outline-2 focus:outline-[#F58220]"
          placeholder="admin@company.com"
        />
        {errors.email && (
          <p className="mt-1 flex items-center gap-1.5 text-xs font-medium text-[#B42318]">
            <AlertCircle size={14} aria-hidden="true" />
            {errors.email}
          </p>
        )}
      </div>

      <div>
        <label
          htmlFor="reg-password"
          className="mb-1.5 block text-sm font-semibold text-[#172238]"
        >
          Password (minimum 12 characters)
        </label>
        <div className="relative">
          <input
            id="reg-password"
            name="password"
            type={showPassword ? "text" : "password"}
            autoComplete="new-password"
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            aria-invalid={Boolean(errors.password)}
            className="w-full rounded-[2px] border border-[#E4E8EE] px-3.5 py-2.5 pr-11 text-sm text-[#172238] focus:border-[#0B1220] focus:outline-2 focus:outline-[#F58220]"
            placeholder="Minimum 12 characters"
          />
          <button
            type="button"
            onClick={() => setShowPassword((prev) => !prev)}
            aria-label={showPassword ? "Hide password" : "Show password"}
            className="absolute right-2 top-1/2 -translate-y-1/2 rounded p-1.5 text-[#526075] hover:text-[#0B1220]"
          >
            {showPassword ? <EyeOff size={17} /> : <Eye size={17} />}
          </button>
        </div>
        {errors.password && (
          <p className="mt-1 flex items-center gap-1.5 text-xs font-medium text-[#B42318]">
            <AlertCircle size={14} aria-hidden="true" />
            {errors.password}
          </p>
        )}
      </div>

      <div>
        <label className="flex items-start gap-2.5 text-xs leading-relaxed text-[#526075]">
          <input
            type="checkbox"
            checked={acceptedTerms}
            onChange={(e) => setAcceptedTerms(e.target.checked)}
            className="mt-0.5 h-4 w-4 accent-[#0B1220]"
          />
          <span>
            I confirm authorised organisational use with employee notice and agree
            to the{" "}
            <Link href="/terms" className="font-semibold text-[#0B1220] underline">
              Terms
            </Link>{" "}
            and{" "}
            <Link href="/privacy" className="font-semibold text-[#0B1220] underline">
              Privacy Principles
            </Link>
            .
          </span>
        </label>
        {errors.acceptedTerms && (
          <p className="mt-1 flex items-center gap-1.5 text-xs font-medium text-[#B42318]">
            <AlertCircle size={14} aria-hidden="true" />
            {errors.acceptedTerms}
          </p>
        )}
      </div>

      <button
        type="submit"
        disabled={submitting}
        className="inline-flex min-h-[44px] w-full items-center justify-center gap-2 rounded-[2px] bg-[#0B1220] px-5 py-2.5 text-sm font-semibold text-white transition-colors hover:bg-[#111D30] disabled:opacity-60"
      >
        <Building2 size={16} aria-hidden="true" />
        <span>
          {submitting
            ? "Sending Verification OTP..."
            : "Create Organisation Workspace"}
        </span>
      </button>

      <p className="border-t border-[#E4E8EE] pt-4 text-center text-sm text-[#526075]">
        Already registered?{" "}
        <Link
          href="/login"
          className="font-semibold text-[#0B1220] underline decoration-[#F58220] underline-offset-4"
        >
          Sign in
        </Link>
      </p>
    </form>
  );
}
