"use client";

import { useState, type FormEvent } from "react";
import Link from "next/link";
import { AlertCircle, Building2, Eye, EyeOff, Info } from "lucide-react";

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
  const [organisationName, setOrganisationName] = useState("");
  const [fullName, setFullName] = useState("");
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [showPassword, setShowPassword] = useState(false);
  const [acceptedTerms, setAcceptedTerms] = useState(false);
  const [errors, setErrors] = useState<RegisterErrors>({});
  const [validated, setValidated] = useState(false);

  const workspaceSlug = toSlug(organisationName) || "your-organisation";

  function handleSubmit(event: FormEvent<HTMLFormElement>) {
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
    setValidated(Object.keys(next).length === 0);
  }

  return (
    <form onSubmit={handleSubmit} noValidate className="space-y-4">
      {validated && (
        <div
          role="status"
          className="flex items-start gap-3 rounded border border-[#BFDBFE] bg-[#EFF6FF] p-4 text-sm text-[#1E40AF]"
        >
          <Info size={18} className="mt-0.5 shrink-0" aria-hidden="true" />
          <div>
            <strong>Registration endpoint pending (Preview Mode).</strong>
            <p className="mt-1 text-xs leading-relaxed">
              Workspace details for{" "}
              <span className="font-mono font-semibold">{workspaceSlug}</span>{" "}
              passed client validation. Backend provisioning will activate once
              Phase 6 backend registration is connected.
            </p>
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
          aria-describedby={errors.organisationName ? "reg-org-error" : "reg-org-slug"}
          className="w-full rounded-[2px] border border-[#E4E8EE] px-3.5 py-2.5 text-sm text-[#172238] focus:border-[#0B1220] focus:outline-2 focus:outline-[#F58220]"
          placeholder="OHOTECH Enterprise"
        />
        <p id="reg-org-slug" className="mt-1 font-mono text-xs text-[#526075]">
          Workspace slug: {workspaceSlug}
        </p>
        {errors.organisationName && (
          <p
            id="reg-org-error"
            className="mt-1 flex items-center gap-1.5 text-xs font-medium text-[#B42318]"
          >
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
          autoComplete="name"
          value={fullName}
          onChange={(e) => setFullName(e.target.value)}
          aria-invalid={Boolean(errors.fullName)}
          aria-describedby={errors.fullName ? "reg-name-error" : undefined}
          className="w-full rounded-[2px] border border-[#E4E8EE] px-3.5 py-2.5 text-sm text-[#172238] focus:border-[#0B1220] focus:outline-2 focus:outline-[#F58220]"
          placeholder="Priya Nair"
        />
        {errors.fullName && (
          <p
            id="reg-name-error"
            className="mt-1 flex items-center gap-1.5 text-xs font-medium text-[#B42318]"
          >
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
          aria-describedby={errors.email ? "reg-email-error" : undefined}
          className="w-full rounded-[2px] border border-[#E4E8EE] px-3.5 py-2.5 text-sm text-[#172238] focus:border-[#0B1220] focus:outline-2 focus:outline-[#F58220]"
          placeholder="admin@company.com"
        />
        {errors.email && (
          <p
            id="reg-email-error"
            className="mt-1 flex items-center gap-1.5 text-xs font-medium text-[#B42318]"
          >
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
            aria-describedby={errors.password ? "reg-password-error" : undefined}
            className="w-full rounded-[2px] border border-[#E4E8EE] px-3.5 py-2.5 pr-11 text-sm text-[#172238] focus:border-[#0B1220] focus:outline-2 focus:outline-[#F58220]"
            placeholder="Create a strong password"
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
            id="reg-password-error"
            className="mt-1 flex items-center gap-1.5 text-xs font-medium text-[#B42318]"
          >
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
        className="inline-flex min-h-[44px] w-full items-center justify-center gap-2 rounded-[2px] bg-[#0B1220] px-5 py-2.5 text-sm font-semibold text-white transition-colors hover:bg-[#111D30] focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-[#F58220]"
      >
        <Building2 size={16} aria-hidden="true" />
        <span>Create Organisation Workspace</span>
      </button>

      <p className="border-t border-[#E4E8EE] pt-4 text-center text-sm text-[#526075]">
        Already registered?{" "}
        <Link
          href="/login"
          className="font-semibold text-[#0B1220] underline decoration-[#F58220] underline-offset-4 focus-visible:outline-2 focus-visible:outline-[#F58220]"
        >
          Sign in
        </Link>
      </p>
    </form>
  );
}
