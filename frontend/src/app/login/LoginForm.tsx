"use client";

import { useState, type FormEvent } from "react";
import Link from "next/link";
import { useRouter } from "next/navigation";
import { AlertCircle, Eye, EyeOff, LogIn } from "lucide-react";
import { ApiClientError, loginUser } from "@/lib/api";

interface LoginErrors {
  email?: string;
  password?: string;
}

export function LoginForm() {
  const router = useRouter();
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [showPassword, setShowPassword] = useState(false);
  const [errors, setErrors] = useState<LoginErrors>({});
  const [serverError, setServerError] = useState<string | null>(null);
  const [submitting, setSubmitting] = useState(false);

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const next: LoginErrors = {};

    if (!email.trim() || !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) {
      next.email = "Enter a valid work email address.";
    }
    if (!password) {
      next.password = "Password is required.";
    }

    setErrors(next);
    setServerError(null);
    if (Object.keys(next).length > 0) {
      return;
    }

    setSubmitting(true);
    try {
      await loginUser(email.trim(), password);
      router.push("/dashboard");
    } catch (err) {
      if (err instanceof ApiClientError) {
        setServerError(err.message);
      } else {
        setServerError("Unexpected error while signing in.");
      }
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <form onSubmit={handleSubmit} noValidate className="space-y-5">
      {serverError && (
        <div
          role="alert"
          className="flex items-start gap-3 rounded border border-[#FECACA] bg-[#FEF2F2] p-4 text-sm text-[#991B1B]"
        >
          <AlertCircle size={18} className="mt-0.5 shrink-0" aria-hidden="true" />
          <div>
            <strong>Sign-in failed</strong>
            <p className="mt-1 text-xs leading-relaxed">{serverError}</p>
          </div>
        </div>
      )}

      <div>
        <label
          htmlFor="login-email"
          className="mb-1.5 block text-sm font-semibold text-[#172238]"
        >
          Work Email
        </label>
        <input
          id="login-email"
          name="email"
          type="email"
          autoComplete="email"
          value={email}
          onChange={(e) => setEmail(e.target.value)}
          aria-invalid={Boolean(errors.email)}
          aria-describedby={errors.email ? "login-email-error" : undefined}
          className="w-full rounded-[2px] border border-[#E4E8EE] px-3.5 py-2.5 text-sm text-[#172238] focus:border-[#0B1220] focus:outline-2 focus:outline-[#F58220]"
          placeholder="admin@company.com"
        />
        {errors.email && (
          <p
            id="login-email-error"
            className="mt-1.5 flex items-center gap-1.5 text-xs font-medium text-[#B42318]"
          >
            <AlertCircle size={14} aria-hidden="true" />
            {errors.email}
          </p>
        )}
      </div>

      <div>
        <div className="mb-1.5 flex items-center justify-between gap-2">
          <label
            htmlFor="login-password"
            className="block text-sm font-semibold text-[#172238]"
          >
            Password
          </label>
          <Link
            href="/forgot-password"
            className="text-xs font-semibold text-[#0B1220] underline decoration-[#F58220] underline-offset-4 hover:text-[#F58220]"
          >
            Forgot password?
          </Link>
        </div>
        <div className="relative">
          <input
            id="login-password"
            name="password"
            type={showPassword ? "text" : "password"}
            autoComplete="current-password"
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            aria-invalid={Boolean(errors.password)}
            aria-describedby={errors.password ? "login-password-error" : undefined}
            className="w-full rounded-[2px] border border-[#E4E8EE] px-3.5 py-2.5 pr-11 text-sm text-[#172238] focus:border-[#0B1220] focus:outline-2 focus:outline-[#F58220]"
            placeholder="Enter your password"
          />
          <button
            type="button"
            onClick={() => setShowPassword((prev) => !prev)}
            aria-label={showPassword ? "Hide password" : "Show password"}
            className="absolute right-2 top-1/2 -translate-y-1/2 rounded p-1.5 text-[#526075] hover:text-[#0B1220] focus-visible:outline-2 focus-visible:outline-[#F58220]"
          >
            {showPassword ? <EyeOff size={17} /> : <Eye size={17} />}
          </button>
        </div>
        {errors.password && (
          <p
            id="login-password-error"
            className="mt-1.5 flex items-center gap-1.5 text-xs font-medium text-[#B42318]"
          >
            <AlertCircle size={14} aria-hidden="true" />
            {errors.password}
          </p>
        )}
      </div>

      <button
        type="submit"
        disabled={submitting}
        className="inline-flex min-h-[44px] w-full items-center justify-center gap-2 rounded-[2px] bg-[#0B1220] px-5 py-2.5 text-sm font-semibold text-white transition-colors hover:bg-[#111D30] disabled:cursor-not-allowed disabled:opacity-60 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-[#F58220]"
      >
        <LogIn size={16} aria-hidden="true" />
        <span>{submitting ? "Signing In..." : "Sign In to Workspace"}</span>
      </button>

      <p className="border-t border-[#E4E8EE] pt-4 text-center text-sm text-[#526075]">
        New organisation?{" "}
        <Link
          href="/register"
          className="font-semibold text-[#0B1220] underline decoration-[#F58220] underline-offset-4 focus-visible:outline-2 focus-visible:outline-[#F58220]"
        >
          Register your workspace
        </Link>
      </p>
    </form>
  );
}
