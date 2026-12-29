"use client";

import { useState, type FormEvent } from "react";
import Link from "next/link";
import { AlertCircle, CheckCircle2, KeyRound, Mail } from "lucide-react";
import { ApiClientError, forgotPassword, resetPassword } from "@/lib/api";

export function ForgotPasswordForm() {
  const [step, setStep] = useState<"email" | "reset" | "done">("email");
  const [email, setEmail] = useState("");
  const [otp, setOtp] = useState("");
  const [newPassword, setNewPassword] = useState("");
  const [devOtp, setDevOtp] = useState<string | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [submitting, setSubmitting] = useState(false);

  async function handleRequestOtp(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (!email.trim() || !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) {
      setError("Enter a valid work email address.");
      return;
    }

    setError(null);
    setSubmitting(true);
    try {
      const res = await forgotPassword(email.trim());
      setDevOtp(res.devOtpPreview ?? null);
      setStep("reset");
    } catch (err) {
      setError(err instanceof ApiClientError ? err.message : "Unable to send reset code.");
    } finally {
      setSubmitting(false);
    }
  }

  async function handleReset(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (!/^\d{6}$/.test(otp.trim())) {
      setError("Enter the 6-digit verification code sent to your email.");
      return;
    }
    if (newPassword.length < 12) {
      setError("New password must be at least 12 characters.");
      return;
    }

    setError(null);
    setSubmitting(true);
    try {
      await resetPassword(email.trim(), otp.trim(), newPassword);
      setStep("done");
    } catch (err) {
      setError(err instanceof ApiClientError ? err.message : "Unable to reset password.");
    } finally {
      setSubmitting(false);
    }
  }

  if (step === "done") {
    return (
      <div className="space-y-4">
        <div
          role="status"
          className="flex items-start gap-3 rounded border border-[#BBF7D0] bg-[#F0FDF4] p-4 text-sm text-[#166534]"
        >
          <CheckCircle2 size={18} className="mt-0.5 shrink-0" aria-hidden="true" />
          <div>
            <strong>Password updated successfully.</strong>
            <p className="mt-1 text-xs leading-relaxed">
              Your new password is active. You may now sign in to your
              Trackora workspace.
            </p>
          </div>
        </div>
        <Link
          href="/login"
          className="inline-flex min-h-[44px] w-full items-center justify-center rounded-[2px] bg-[#0B1220] px-5 py-2.5 text-sm font-semibold text-white hover:bg-[#111D30]"
        >
          Return to Sign In
        </Link>
      </div>
    );
  }

  return (
    <div className="space-y-5">
      {error && (
        <div
          role="alert"
          className="flex items-start gap-3 rounded border border-[#FECACA] bg-[#FEF2F2] p-4 text-sm text-[#991B1B]"
        >
          <AlertCircle size={18} className="mt-0.5 shrink-0" aria-hidden="true" />
          <p className="text-xs leading-relaxed">{error}</p>
        </div>
      )}

      {devOtp && step === "reset" && (
        <div
          role="note"
          className="rounded border border-[#FDE68A] bg-[#FFFBEB] p-3 font-mono text-xs text-[#92400E]"
        >
          Local Dev Mode OTP Preview: <strong>{devOtp}</strong>
        </div>
      )}

      {step === "email" ? (
        <form onSubmit={handleRequestOtp} noValidate className="space-y-4">
          <div>
            <label
              htmlFor="fp-email"
              className="mb-1.5 block text-sm font-semibold text-[#172238]"
            >
              Work Email
            </label>
            <input
              id="fp-email"
              type="email"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              className="w-full rounded-[2px] border border-[#E4E8EE] px-3.5 py-2.5 text-sm text-[#172238] focus:border-[#0B1220] focus:outline-2 focus:outline-[#F58220]"
              placeholder="admin@company.com"
            />
          </div>
          <button
            type="submit"
            disabled={submitting}
            className="inline-flex min-h-[44px] w-full items-center justify-center gap-2 rounded-[2px] bg-[#0B1220] px-5 py-2.5 text-sm font-semibold text-white hover:bg-[#111D30] disabled:opacity-60"
          >
            <Mail size={16} aria-hidden="true" />
            <span>{submitting ? "Sending Code..." : "Send 6-Digit Reset OTP"}</span>
          </button>
        </form>
      ) : (
        <form onSubmit={handleReset} noValidate className="space-y-4">
          <div>
            <label
              htmlFor="fp-otp"
              className="mb-1.5 block text-sm font-semibold text-[#172238]"
            >
              6-Digit Email OTP
            </label>
            <input
              id="fp-otp"
              type="text"
              inputMode="numeric"
              maxLength={6}
              value={otp}
              onChange={(e) => setOtp(e.target.value)}
              className="w-full rounded-[2px] border border-[#E4E8EE] px-3.5 py-2.5 font-mono text-sm tracking-widest text-[#172238] focus:border-[#0B1220] focus:outline-2 focus:outline-[#F58220]"
              placeholder="123456"
            />
          </div>
          <div>
            <label
              htmlFor="fp-password"
              className="mb-1.5 block text-sm font-semibold text-[#172238]"
            >
              New Password (minimum 12 characters)
            </label>
            <input
              id="fp-password"
              type="password"
              value={newPassword}
              onChange={(e) => setNewPassword(e.target.value)}
              className="w-full rounded-[2px] border border-[#E4E8EE] px-3.5 py-2.5 text-sm text-[#172238] focus:border-[#0B1220] focus:outline-2 focus:outline-[#F58220]"
              placeholder="Minimum 12 characters"
            />
          </div>
          <button
            type="submit"
            disabled={submitting}
            className="inline-flex min-h-[44px] w-full items-center justify-center gap-2 rounded-[2px] bg-[#0B1220] px-5 py-2.5 text-sm font-semibold text-white hover:bg-[#111D30] disabled:opacity-60"
          >
            <KeyRound size={16} aria-hidden="true" />
            <span>{submitting ? "Updating Password..." : "Reset Password"}</span>
          </button>
        </form>
      )}

      <p className="border-t border-[#E4E8EE] pt-4 text-center text-sm text-[#526075]">
        Remembered your password?{" "}
        <Link
          href="/login"
          className="font-semibold text-[#0B1220] underline decoration-[#F58220] underline-offset-4"
        >
          Back to Sign In
        </Link>
      </p>
    </div>
  );
}
