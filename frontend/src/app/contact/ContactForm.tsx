"use client";

import { useState, type FormEvent } from "react";
import { AlertCircle, CheckCircle2, Send } from "lucide-react";
import { ApiClientError, captureLead } from "@/lib/api";

interface FormErrors {
  fullName?: string;
  email?: string;
  organisation?: string;
  message?: string;
}

export function ContactForm() {
  const [fullName, setFullName] = useState("");
  const [email, setEmail] = useState("");
  const [organisation, setOrganisation] = useState("");
  const [message, setMessage] = useState("");
  const [errors, setErrors] = useState<FormErrors>({});
  const [submitted, setSubmitted] = useState(false);
  const [serverError, setServerError] = useState<string | null>(null);
  const [submitting, setSubmitting] = useState(false);

  function validate(): FormErrors {
    const next: FormErrors = {};
    if (!fullName.trim()) {
      next.fullName = "Full name is required.";
    }
    if (!email.trim() || !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) {
      next.email = "Enter a valid work email address.";
    }
    if (!organisation.trim()) {
      next.organisation = "Organisation name is required.";
    }
    if (message.trim().length < 10) {
      next.message = "Please provide at least 10 characters about your inquiry.";
    }
    return next;
  }

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const validationErrors = validate();
    setErrors(validationErrors);
    setServerError(null);

    if (Object.keys(validationErrors).length > 0) {
      setSubmitted(false);
      return;
    }

    setSubmitting(true);
    try {
      await captureLead({
        source: "CONTACT_FORM",
        organisationName: organisation.trim(),
        fullName: fullName.trim(),
        email: email.trim(),
        message: message.trim(),
      });
      setSubmitted(true);
    } catch (err) {
      setSubmitted(false);
      setServerError(
        err instanceof ApiClientError
          ? err.message
          : "Unable to submit inquiry right now."
      );
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <form
      onSubmit={handleSubmit}
      noValidate
      className="space-y-5 rounded bg-white p-6 border border-[#E4E8EE]"
    >
      <div className="flex items-center justify-between gap-2 border-b border-[#E4E8EE] pb-3">
        <h2 className="font-[family-name:var(--font-space-grotesk)] text-lg font-bold text-[#0B1220]">
          Enterprise Inquiry Form
        </h2>
        <span className="font-mono text-xs font-semibold text-[#526075]">
          DIRECT LEAD CAPTURE
        </span>
      </div>

      {serverError && (
        <div
          role="alert"
          className="flex items-start gap-3 rounded border border-[#FECACA] bg-[#FEF2F2] p-4 text-sm text-[#991B1B]"
        >
          <AlertCircle size={18} className="mt-0.5 shrink-0" aria-hidden="true" />
          <p className="text-xs leading-relaxed">{serverError}</p>
        </div>
      )}

      {submitted && (
        <div
          role="status"
          className="flex items-start gap-3 rounded border border-[#A7F3D0] bg-[#ECFDF5] p-4 text-sm text-[#0F764A]"
        >
          <CheckCircle2 size={18} className="mt-0.5 shrink-0" aria-hidden="true" />
          <div>
            <strong>Inquiry recorded in Trackora Lead Pipeline.</strong>
            <p className="mt-1 text-xs leading-relaxed">
              Your details have been saved for our Cognisoftoho Technologies
              team. We will respond shortly.
            </p>
          </div>
        </div>
      )}

      <div>
        <label
          htmlFor="contact-name"
          className="mb-1.5 block text-sm font-semibold text-[#172238]"
        >
          Full Name
        </label>
        <input
          id="contact-name"
          name="fullName"
          type="text"
          value={fullName}
          onChange={(e) => setFullName(e.target.value)}
          aria-invalid={Boolean(errors.fullName)}
          aria-describedby={errors.fullName ? "contact-name-error" : undefined}
          className="w-full rounded-[2px] border border-[#E4E8EE] px-3.5 py-2.5 text-sm text-[#172238] focus:border-[#0B1220] focus:outline-2 focus:outline-[#F58220]"
          placeholder="Aarav Sharma"
        />
        {errors.fullName && (
          <p
            id="contact-name-error"
            className="mt-1.5 flex items-center gap-1.5 text-xs font-medium text-[#B42318]"
          >
            <AlertCircle size={14} aria-hidden="true" />
            {errors.fullName}
          </p>
        )}
      </div>

      <div className="grid gap-4 sm:grid-cols-2">
        <div>
          <label
            htmlFor="contact-email"
            className="mb-1.5 block text-sm font-semibold text-[#172238]"
          >
            Work Email
          </label>
          <input
            id="contact-email"
            name="email"
            type="email"
            value={email}
            onChange={(e) => setEmail(e.target.value)}
            aria-invalid={Boolean(errors.email)}
            aria-describedby={errors.email ? "contact-email-error" : undefined}
            className="w-full rounded-[2px] border border-[#E4E8EE] px-3.5 py-2.5 text-sm text-[#172238] focus:border-[#0B1220] focus:outline-2 focus:outline-[#F58220]"
            placeholder="name@company.com"
          />
          {errors.email && (
            <p
              id="contact-email-error"
              className="mt-1.5 flex items-center gap-1.5 text-xs font-medium text-[#B42318]"
            >
              <AlertCircle size={14} aria-hidden="true" />
              {errors.email}
            </p>
          )}
        </div>

        <div>
          <label
            htmlFor="contact-org"
            className="mb-1.5 block text-sm font-semibold text-[#172238]"
          >
            Organisation
          </label>
          <input
            id="contact-org"
            name="organisation"
            type="text"
            value={organisation}
            onChange={(e) => setOrganisation(e.target.value)}
            aria-invalid={Boolean(errors.organisation)}
            aria-describedby={
              errors.organisation ? "contact-org-error" : undefined
            }
            className="w-full rounded-[2px] border border-[#E4E8EE] px-3.5 py-2.5 text-sm text-[#172238] focus:border-[#0B1220] focus:outline-2 focus:outline-[#F58220]"
            placeholder="OHOTECH Enterprise"
          />
          {errors.organisation && (
            <p
              id="contact-org-error"
              className="mt-1.5 flex items-center gap-1.5 text-xs font-medium text-[#B42318]"
            >
              <AlertCircle size={14} aria-hidden="true" />
              {errors.organisation}
            </p>
          )}
        </div>
      </div>

      <div>
        <label
          htmlFor="contact-message"
          className="mb-1.5 block text-sm font-semibold text-[#172238]"
        >
          How can we help?
        </label>
        <textarea
          id="contact-message"
          name="message"
          rows={4}
          value={message}
          onChange={(e) => setMessage(e.target.value)}
          aria-invalid={Boolean(errors.message)}
          aria-describedby={errors.message ? "contact-message-error" : undefined}
          className="w-full rounded-[2px] border border-[#E4E8EE] px-3.5 py-2.5 text-sm text-[#172238] focus:border-[#0B1220] focus:outline-2 focus:outline-[#F58220]"
          placeholder="Tell us about your team size, security goals, or onboarding timeline."
        />
        {errors.message && (
          <p
            id="contact-message-error"
            className="mt-1.5 flex items-center gap-1.5 text-xs font-medium text-[#B42318]"
          >
            <AlertCircle size={14} aria-hidden="true" />
            {errors.message}
          </p>
        )}
      </div>

      <button
        type="submit"
        disabled={submitting}
        className="inline-flex min-h-[44px] items-center gap-2 rounded-[2px] bg-[#0B1220] px-5 py-2.5 text-sm font-semibold text-white transition-colors hover:bg-[#111D30] disabled:opacity-60 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-[#F58220]"
      >
        <Send size={15} aria-hidden="true" />
        <span>{submitting ? "Submitting Inquiry..." : "Submit Enterprise Inquiry"}</span>
      </button>
    </form>
  );
}
