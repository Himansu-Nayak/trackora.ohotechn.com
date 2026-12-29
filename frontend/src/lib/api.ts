export interface ApiErrorPayload {
  timestamp?: string;
  status?: number;
  error?: string;
  message?: string;
  path?: string;
  fieldErrors?: Record<string, string>;
}

export interface AuthUser {
  id: string;
  organisationId: string | null;
  organisationName: string;
  organisationSlug: string;
  email: string;
  fullName: string;
  role: string;
}

export interface LoginResponse {
  token: string;
  user: AuthUser;
}

export interface RegisterOrganisationPayload {
  organisationName: string;
  fullName: string;
  email: string;
  password: string;
  acceptedTerms: boolean;
}

export interface RegisterOrganisationResponse {
  message: string;
  organisationId: string;
  organisationName: string;
  organisationSlug: string;
  userId: string;
  administratorFullName: string;
  administratorEmail: string;
  role: string;
  status: string;
  leadId: string;
  devOtpPreview?: string | null;
}

export interface VerifyOtpResponse {
  status: string;
  organisationSlug: string | null;
  message: string;
}

export interface OtpActionResponse {
  message: string;
  devOtpPreview?: string | null;
}

export interface LeadCapturePayload {
  source?: "CONTACT_FORM" | "PRICING_INQUIRY" | "REGISTRATION";
  organisationName: string;
  fullName: string;
  email: string;
  phone?: string;
  planInterest?: string;
  message: string;
}

export interface OrganisationApprovalItem {
  organisationId: string;
  organisationName: string;
  organisationSlug: string;
  status: string;
  adminName: string;
  adminEmail: string;
  createdAt: string;
}

export interface LeadRecord {
  id: string;
  source: string;
  organisationName: string;
  fullName: string;
  email: string;
  phone: string | null;
  planInterest: string | null;
  message: string | null;
  status: string;
  createdAt: string;
}

export interface AdminApprovalsOverview {
  organisations: OrganisationApprovalItem[];
  leads: LeadRecord[];
}

export interface SubscriptionPlanDto {
  id: string;
  code: string;
  name: string;
  basePriceInr: number;
  gstRatePct: number;
  paidYears: number;
  bonusYears: number;
  totalValidityYears: number;
  antivirusIncluded: boolean;
  maxUsers: number;
  maxDevices: number;
}

export interface PlatformAnalyticsSummary {
  totalOrganisations: number;
  activeOrganisations: number;
  pendingApprovals: number;
  totalUsers: number;
  totalLeads: number;
  newLeads: number;
  qualifiedLeads: number;
  convertedLeads: number;
  lostLeads: number;
  conversionPercentage: number;
  activeSubscriptions: number;
  expiredSubscriptions: number;
  verifiedRevenueInr: number;
}

export interface DashboardSummary {
  totalEmployees: number;
  totalDepartments: number;
  totalDevices: number;
  totalActivityRecords: number;
  activePolicyCount: number;
  openSecurityIncidents: number;
}

const TOKEN_STORAGE_KEY = "trackora_access_token";

export function getApiBaseUrl(): string {
  return process.env.NEXT_PUBLIC_API_URL ?? "http://localhost:8080";
}

export function getStoredToken(): string | null {
  if (typeof window === "undefined") {
    return null;
  }
  return window.sessionStorage.getItem(TOKEN_STORAGE_KEY);
}

export function setStoredToken(token: string | null): void {
  if (typeof window === "undefined") {
    return;
  }
  if (token) {
    window.sessionStorage.setItem(TOKEN_STORAGE_KEY, token);
  } else {
    window.sessionStorage.removeItem(TOKEN_STORAGE_KEY);
  }
}

export class ApiClientError extends Error {
  readonly status: number;
  readonly fieldErrors: Record<string, string>;

  constructor(
    message: string,
    status = 0,
    fieldErrors: Record<string, string> = {}
  ) {
    super(message);
    this.name = "ApiClientError";
    this.status = status;
    this.fieldErrors = fieldErrors;
  }
}

async function apiRequest<T>(
  path: string,
  options: RequestInit = {}
): Promise<T> {
  const headers = new Headers(options.headers);
  if (!headers.has("Content-Type") && options.body) {
    headers.set("Content-Type", "application/json");
  }

  const token = getStoredToken();
  if (token && !headers.has("Authorization")) {
    headers.set("Authorization", `Bearer ${token}`);
  }

  let response: Response;
  try {
    response = await fetch(`${getApiBaseUrl()}${path}`, {
      ...options,
      headers,
      credentials: "include",
    });
  } catch {
    throw new ApiClientError(
      "Unable to reach the Trackora API server. Ensure the backend service is running.",
      0
    );
  }

  if (!response.ok) {
    let payload: ApiErrorPayload | null = null;
    try {
      payload = (await response.json()) as ApiErrorPayload;
    } catch {
      payload = null;
    }
    throw new ApiClientError(
      payload?.message || `Request failed with status ${response.status}.`,
      response.status,
      payload?.fieldErrors ?? {}
    );
  }

  return (await response.json()) as T;
}

export async function registerOrganisation(
  payload: RegisterOrganisationPayload
): Promise<RegisterOrganisationResponse> {
  return apiRequest<RegisterOrganisationResponse>(
    "/api/v1/organisations/register",
    {
      method: "POST",
      body: JSON.stringify(payload),
    }
  );
}

export async function loginUser(
  email: string,
  password: string
): Promise<LoginResponse> {
  const result = await apiRequest<LoginResponse>("/api/v1/auth/login", {
    method: "POST",
    body: JSON.stringify({ email, password }),
  });
  setStoredToken(result.token);
  return result;
}

export async function logoutUser(): Promise<void> {
  try {
    await apiRequest<{ message: string }>("/api/v1/auth/logout", {
      method: "POST",
    });
  } finally {
    setStoredToken(null);
  }
}

export async function fetchCurrentUser(): Promise<AuthUser> {
  return apiRequest<AuthUser>("/api/v1/auth/me");
}

export async function fetchDashboardSummary(): Promise<DashboardSummary> {
  return apiRequest<DashboardSummary>("/api/v1/dashboard/summary");
}

export async function verifyRegistrationOtp(
  email: string,
  otp: string
): Promise<VerifyOtpResponse> {
  return apiRequest<VerifyOtpResponse>("/api/v1/organisations/verify-otp", {
    method: "POST",
    body: JSON.stringify({ email, otp }),
  });
}

export async function resendRegistrationOtp(
  email: string
): Promise<OtpActionResponse> {
  return apiRequest<OtpActionResponse>("/api/v1/organisations/resend-otp", {
    method: "POST",
    body: JSON.stringify({ email }),
  });
}

export async function forgotPassword(
  email: string
): Promise<OtpActionResponse> {
  return apiRequest<OtpActionResponse>("/api/v1/auth/forgot-password", {
    method: "POST",
    body: JSON.stringify({ email }),
  });
}

export async function resetPassword(
  email: string,
  otp: string,
  newPassword: string
): Promise<{ message: string }> {
  return apiRequest<{ message: string }>("/api/v1/auth/reset-password", {
    method: "POST",
    body: JSON.stringify({ email, otp, newPassword }),
  });
}

export async function captureLead(
  payload: LeadCapturePayload
): Promise<{ leadId: string; message: string }> {
  return apiRequest<{ leadId: string; message: string }>("/api/v1/leads", {
    method: "POST",
    body: JSON.stringify(payload),
  });
}

export async function fetchAdminApprovals(): Promise<AdminApprovalsOverview> {
  return apiRequest<AdminApprovalsOverview>("/api/v1/admin/approvals");
}

export async function approveOrganisation(
  organisationId: string
): Promise<{ organisationId: string; status: string; message: string }> {
  return apiRequest<{ organisationId: string; status: string; message: string }>(
    `/api/v1/admin/approvals/${organisationId}/approve`,
    { method: "POST" }
  );
}

export async function rejectOrganisation(
  organisationId: string,
  reason?: string
): Promise<{ organisationId: string; status: string; message: string }> {
  return apiRequest<{ organisationId: string; status: string; message: string }>(
    `/api/v1/admin/approvals/${organisationId}/reject`,
    {
      method: "POST",
      body: JSON.stringify({ reason: reason ?? "" }),
    }
  );
}

export async function listCrmLeads(params?: {
  status?: string;
  q?: string;
  overdueOnly?: boolean;
}): Promise<LeadRecord[]> {
  const search = new URLSearchParams();
  if (params?.status) search.set("status", params.status);
  if (params?.q) search.set("q", params.q);
  if (params?.overdueOnly) search.set("overdueOnly", "true");
  const qs = search.toString();
  return apiRequest<LeadRecord[]>(`/api/v1/crm/leads${qs ? `?${qs}` : ""}`);
}

export async function updateCrmLead(
  leadId: string,
  payload: { status?: string; priority?: string; lostReason?: string }
): Promise<LeadRecord> {
  return apiRequest<LeadRecord>(`/api/v1/crm/leads/${leadId}`, {
    method: "PATCH",
    body: JSON.stringify(payload),
  });
}

export async function convertCrmLead(leadId: string): Promise<LeadRecord> {
  return apiRequest<LeadRecord>(`/api/v1/crm/leads/${leadId}/convert`, {
    method: "POST",
  });
}

export async function fetchBillingPlans(): Promise<SubscriptionPlanDto[]> {
  return apiRequest<SubscriptionPlanDto[]>("/api/v1/billing/plans");
}

export async function fetchPlatformAnalytics(): Promise<PlatformAnalyticsSummary> {
  return apiRequest<PlatformAnalyticsSummary>("/api/v1/admin/analytics");
}

export interface SupportTicketDto {
  id: string;
  ticketCode: string;
  subject: string;
  description: string;
  priority: string;
  category: string;
  status: string;
  createdAt: string;
}

export async function listSupportTickets(): Promise<SupportTicketDto[]> {
  return apiRequest<SupportTicketDto[]>("/api/v1/support/tickets");
}

export async function createSupportTicket(payload: {
  subject: string;
  description: string;
  priority: string;
  category: string;
}): Promise<SupportTicketDto> {
  return apiRequest<SupportTicketDto>("/api/v1/support/tickets", {
    method: "POST",
    body: JSON.stringify(payload),
  });
}

export interface DocumentRecordDto {
  id: string;
  category: string;
  originalFilename: string;
  contentType: string;
  sizeBytes: number;
  versionNumber: number;
  scanStatus: string;
  createdAt: string;
}

export interface WorkflowRuleDto {
  id: string;
  name: string;
  triggerEvent: string;
  actionType: string;
  enabled: boolean;
  createdAt: string;
}

export async function listDocuments(): Promise<DocumentRecordDto[]> {
  return apiRequest<DocumentRecordDto[]>("/api/v1/documents");
}

export async function listWorkflows(): Promise<WorkflowRuleDto[]> {
  return apiRequest<WorkflowRuleDto[]>("/api/v1/workflows");
}

export async function createWorkflow(payload: {
  name: string;
  triggerEvent: string;
  actionType: string;
}): Promise<WorkflowRuleDto> {
  return apiRequest<WorkflowRuleDto>("/api/v1/workflows", {
    method: "POST",
    body: JSON.stringify(payload),
  });
}

export async function toggleWorkflow(workflowId: string): Promise<WorkflowRuleDto> {
  return apiRequest<WorkflowRuleDto>(`/api/v1/workflows/${workflowId}/toggle`, {
    method: "PATCH",
  });
}


export interface EntitlementSnapshotDto {
  status: string;
  entitled: boolean;
  readEntitled?: boolean;
  inGracePeriod?: boolean;
  daysRemaining: number;
  antivirusIncluded: boolean;
  maxUsers: number;
  maxDevices: number;
  planCode: string | null;
  planName: string | null;
  trialEndsAt: string | null;
  expiresAt: string | null;
  graceEndsAt?: string | null;
  message: string;
}

export interface SubscriptionPlanDto {
  id: string;
  code: string;
  name: string;
  basePriceInr: number;
  gstRatePct: number;
  paidYears: number;
  bonusYears: number;
  totalValidityYears: number;
  antivirusIncluded: boolean;
  maxUsers: number;
  maxDevices: number;
  effectiveBasePricePaise: number;
  effectiveDurationDays: number;
  trialDays: number;
  description: string | null;
}

export interface OrganisationSubscriptionDto {
  id: string;
  organisationId: string;
  planId: string;
  status: string;
  startsAt: string | null;
  expiresAt: string | null;
  trialStartsAt: string | null;
  trialEndsAt: string | null;
  paymentReference: string | null;
  suspensionReason: string | null;
  createdAt: string;
}

export interface InvoiceDto {
  id: string;
  invoiceNumber: string;
  organisationId: string;
  subscriptionId: string;
  subtotalInr: number;
  gstRatePct: number;
  gstAmountInr: number;
  totalInr: number;
  subtotalPaise: number | null;
  gstPaise: number | null;
  totalPaise: number | null;
  cgstPaise: number;
  sgstPaise: number;
  igstPaise: number;
  planCodeSnapshot: string | null;
  planNameSnapshot: string | null;
  taxType: string;
  status: string;
  issuedAt: string;
  paidAt: string | null;
}

export interface PaymentRecordDto {
  id: string;
  invoiceId: string;
  organisationId: string;
  amountInr: number;
  amountPaise: number | null;
  paymentMode: string;
  paymentState: string;
  gatewayName: string | null;
  transactionReference: string | null;
  refundedPaise: number;
  createdAt: string;
}

export interface TrialHistoryDto {
  id: string;
  organisationId: string;
  normalizedEmail: string;
  normalizedOrgName: string;
  trialStartsAt: string;
  trialEndsAt: string;
  extendedDays: number;
  extensionReason: string | null;
  status: string;
}

export interface AdminRevenueSummaryDto {
  totalVerifiedInr: number;
  totalVerifiedPaise: number;
  totalRefundedInr: number;
  activeTrials: number;
  activePaidSubscriptions: number;
  expiredSubscriptions: number;
  suspendedSubscriptions: number;
  verifiedPaymentCount: number;
  failedPaymentCount: number;
}

export async function getBillingEntitlement(): Promise<EntitlementSnapshotDto> {
  return apiRequest<EntitlementSnapshotDto>("/api/v1/billing/entitlement");
}

export async function listBillingPlans(): Promise<SubscriptionPlanDto[]> {
  return apiRequest<SubscriptionPlanDto[]>("/api/v1/billing/plans");
}

export async function listOrgSubscriptions(): Promise<OrganisationSubscriptionDto[]> {
  return apiRequest<OrganisationSubscriptionDto[]>("/api/v1/billing/subscriptions");
}

export async function listOrgInvoices(): Promise<InvoiceDto[]> {
  return apiRequest<InvoiceDto[]>("/api/v1/billing/invoices");
}

export async function listOrgPayments(): Promise<PaymentRecordDto[]> {
  return apiRequest<PaymentRecordDto[]>("/api/v1/billing/payments");
}

export async function createBillingOrder(payload: {
  planCode: string;
  billingGstin?: string;
  billingAddress?: string;
  placeOfSupply?: string;
}): Promise<{
  subscription: OrganisationSubscriptionDto;
  invoice: InvoiceDto;
  plan: SubscriptionPlanDto;
  gatewayOrder?: {
    configured: boolean;
    status: string;
    gatewayName?: string;
    gatewayOrderId?: string | null;
    paymentSessionId?: string | null;
    environmentMode?: "sandbox" | "production";
    message: string;
  } | null;
}> {
  return apiRequest("/api/v1/billing/subscriptions", {
    method: "POST",
    body: JSON.stringify(payload),
  });
}

export async function getBillingOrderStatus(orderId: string): Promise<{
  orderId: string;
  paymentState: string;
  invoiceNumber: string;
  invoiceStatus: string;
  totalInr: number;
}> {
  return apiRequest(`/api/v1/billing/orders/${encodeURIComponent(orderId)}/status`);
}

export async function getBillingLegalEntity(): Promise<{
  legalName: string;
  gstin: string;
  address: string;
}> {
  return apiRequest("/api/v1/billing/legal-entity");
}

export async function listAdminSubscriptions(): Promise<OrganisationSubscriptionDto[]> {
  return apiRequest<OrganisationSubscriptionDto[]>("/api/v1/admin/billing/subscriptions");
}

export async function listAdminPayments(): Promise<PaymentRecordDto[]> {
  return apiRequest<PaymentRecordDto[]>("/api/v1/admin/billing/payments");
}

export async function listAdminTrials(): Promise<TrialHistoryDto[]> {
  return apiRequest<TrialHistoryDto[]>("/api/v1/admin/billing/trials");
}

export async function getAdminRevenueSummary(): Promise<AdminRevenueSummaryDto> {
  return apiRequest<AdminRevenueSummaryDto>("/api/v1/admin/billing/revenue");
}

export async function extendAdminTrial(
  organisationId: string,
  extraDays: number,
  reason: string
): Promise<TrialHistoryDto> {
  return apiRequest<TrialHistoryDto>(`/api/v1/admin/billing/trials/${organisationId}/extend`, {
    method: "POST",
    body: JSON.stringify({ extraDays, reason }),
  });
}

export async function suspendAdminSubscription(
  subscriptionId: string,
  reason: string
): Promise<OrganisationSubscriptionDto> {
  return apiRequest<OrganisationSubscriptionDto>(
    `/api/v1/admin/billing/subscriptions/${subscriptionId}/suspend`,
    {
      method: "POST",
      body: JSON.stringify({ reason }),
    }
  );
}


export async function suspendOrganisation(
  organisationId: string,
  reason?: string
): Promise<{ organisationId: string; status: string; message: string }> {
  return apiRequest(`/api/v1/admin/approvals/${organisationId}/suspend`, {
    method: "POST",
    body: JSON.stringify({ reason }),
  });
}

export async function reactivateOrganisation(
  organisationId: string
): Promise<{ organisationId: string; status: string; message: string }> {
  return apiRequest(`/api/v1/admin/approvals/${organisationId}/reactivate`, {
    method: "POST",
  });
}

export interface OrganisationProfileDto {
  id: string;
  name: string;
  slug: string;
  status: string;
  industry: string | null;
  phone: string | null;
  address: string | null;
  createdAt: string;
}

export interface OrganisationStaffDto {
  id: string;
  fullName: string;
  email: string;
  role: string;
  status: string;
  createdAt: string;
}

export async function getOrganisationProfile(): Promise<OrganisationProfileDto> {
  return apiRequest<OrganisationProfileDto>("/api/v1/organisation/profile");
}

export async function updateOrganisationProfile(payload: {
  name?: string;
  industry?: string;
  phone?: string;
  address?: string;
}): Promise<OrganisationProfileDto> {
  return apiRequest<OrganisationProfileDto>("/api/v1/organisation/profile", {
    method: "PATCH",
    body: JSON.stringify(payload),
  });
}

export async function listOrganisationStaff(): Promise<OrganisationStaffDto[]> {
  return apiRequest<OrganisationStaffDto[]>("/api/v1/organisation/staff");
}

export async function updateOrganisationStaffStatus(
  userId: string,
  status: string
): Promise<OrganisationStaffDto> {
  return apiRequest<OrganisationStaffDto>(`/api/v1/organisation/staff/${userId}/status`, {
    method: "PATCH",
    body: JSON.stringify({ status }),
  });
}

export async function updateOrganisationStaffRole(
  userId: string,
  role: string
): Promise<OrganisationStaffDto> {
  return apiRequest<OrganisationStaffDto>(`/api/v1/organisation/staff/${userId}/role`, {
    method: "PATCH",
    body: JSON.stringify({ role }),
  });
}


export interface BillingUsageSummaryDto {
  currentUsers: number;
  maxUsers: number;
  currentDevices: number;
  maxDevices: number;
  entitlementStatus: string;
}

export async function getBillingUsage(): Promise<BillingUsageSummaryDto> {
  return apiRequest<BillingUsageSummaryDto>("/api/v1/billing/usage");
}

export interface ReconciliationItemResultDto {
  paymentId: string;
  gatewayOrderId: string;
  currentPaymentState: string;
  outcome: string;
  message: string;
}

export interface ReconciliationBatchResultDto {
  inspectedCount: number;
  verifiedCount: number;
  discrepancyCount: number;
  items: ReconciliationItemResultDto[];
}

export async function reconcileAdminPayments(): Promise<ReconciliationBatchResultDto> {
  return apiRequest<ReconciliationBatchResultDto>("/api/v1/admin/billing/reconcile", {
    method: "POST",
  });
}

export async function reconcileAdminPayment(paymentId: string): Promise<ReconciliationItemResultDto> {
  return apiRequest<ReconciliationItemResultDto>(`/api/v1/admin/billing/payments/${paymentId}/reconcile`, {
    method: "POST",
  });
}

export async function refundAdminPayment(
  paymentId: string,
  payload?: { refundPaise?: number; reason?: string }
): Promise<PaymentRecordDto> {
  return apiRequest<PaymentRecordDto>(`/api/v1/admin/billing/payments/${paymentId}/refund`, {
    method: "POST",
    body: JSON.stringify(payload ?? {}),
  });
}

export interface FinancialNoteDto {
  id: string;
  noteNumber: string;
  noteType: "CREDIT_NOTE" | "DEBIT_NOTE";
  financialYear: string;
  invoiceId: string;
  organisationId: string;
  taxablePaise: number;
  gstRatePct: number;
  cgstPaise: number;
  sgstPaise: number;
  igstPaise: number;
  totalPaise: number;
  taxType: string;
  reason: string;
  issuedAt: string;
}

export interface FinancialSummaryDto {
  financialYear: string;
  invoicedPaise: number;
  taxablePaise: number;
  cgstPaise: number;
  sgstPaise: number;
  igstPaise: number;
  totalTaxPaise: number;
  collectedPaise: number;
  pendingPaise: number;
  failedPaise: number;
  refundedPaise: number;
  netCollectionsPaise: number;
  creditNotesPaise: number;
  debitNotesPaise: number;
  invoiceCount: number;
  creditNoteCount: number;
  debitNoteCount: number;
}

export async function listOrgFinancialNotes(): Promise<FinancialNoteDto[]> {
  return apiRequest<FinancialNoteDto[]>("/api/v1/billing/notes");
}

export async function getAdminFinancialSummary(financialYear?: string): Promise<FinancialSummaryDto> {
  const qs = financialYear ? `?financialYear=${encodeURIComponent(financialYear)}` : "";
  return apiRequest<FinancialSummaryDto>(`/api/v1/admin/billing/financial-summary${qs}`);
}

export async function listAdminFinancialNotes(): Promise<FinancialNoteDto[]> {
  return apiRequest<FinancialNoteDto[]>("/api/v1/admin/billing/notes");
}

export async function downloadAdminGstRegisterCsv(financialYear?: string): Promise<string> {
  const qs = financialYear ? `?financialYear=${encodeURIComponent(financialYear)}` : "";
  const token = getStoredToken();
  const res = await fetch(`${getApiBaseUrl()}/api/v1/admin/billing/gst-register.csv${qs}`, {
    credentials: "include",
    headers: token ? { Authorization: `Bearer ${token}` } : {},
  });
  if (!res.ok) {
    throw new Error(`Could not export GST register (HTTP ${res.status}).`);
  }
  return res.text();
}

export async function downloadOrgInvoicePdf(invoiceId: string): Promise<Blob> {
  const token = getStoredToken();
  const res = await fetch(`${getApiBaseUrl()}/api/v1/billing/invoices/${invoiceId}/pdf`, {
    credentials: "include",
    headers: token ? { Authorization: `Bearer ${token}` } : {},
  });
  if (!res.ok) {
    throw new Error(`Could not download invoice PDF (HTTP ${res.status}).`);
  }
  return res.blob();
}

export async function downloadOrgNotePdf(noteId: string): Promise<Blob> {
  const token = getStoredToken();
  const res = await fetch(`${getApiBaseUrl()}/api/v1/billing/notes/${noteId}/pdf`, {
    credentials: "include",
    headers: token ? { Authorization: `Bearer ${token}` } : {},
  });
  if (!res.ok) {
    throw new Error(`Could not download financial note PDF (HTTP ${res.status}).`);
  }
  return res.blob();
}

export interface StoreProductDto {
  id: string;
  code: string;
  name: string;
  productFamily: string | null;
  vendorName: string;
  operatingSystem: string | null;
  licenseType: string | null;
  description: string | null;
  salesStatus: string;
}

export interface StorePlanDto {
  id: string;
  productId: string;
  variantId: string | null;
  code: string;
  name: string;
  billingModel: string;
  durationDays: number;
  basePricePaise: number;
  gstRatePct: number;
}

export interface StoreCatalogueItemDto {
  product: StoreProductDto;
  variants: { id: string; code: string; name: string; version: string | null }[];
  plans: StorePlanDto[];
}

export interface StoreOrderDto {
  id: string;
  orderNumber: string;
  gatewayOrderId: string | null;
  invoiceId: string | null;
  totalPaise: number;
  status: string;
  createdAt: string;
}

export interface CustomerLicenseDto {
  assignmentId: string;
  orderId: string;
  productId: string;
  maskedKey: string;
  keyStatus: string;
  assignedAt: string;
}

export interface StoreAdminSummaryDto {
  totalProducts: number;
  publishedProducts: number;
  availableLicenses: number;
  assignedLicenses: number;
  quarantinedLicenses: number;
  revokedLicenses: number;
  totalOrders: number;
  fulfilledOrders: number;
  outOfStockOrders: number;
  failedDeliveries: number;
}

export async function listStoreProducts(): Promise<StoreCatalogueItemDto[]> {
  return apiRequest<StoreCatalogueItemDto[]>("/api/v1/store/products");
}

export async function createStoreOrder(payload: {
  planCode: string;
  quantity?: number;
  billingGstin?: string;
  billingAddress?: string;
  placeOfSupply?: string;
}): Promise<{ order: StoreOrderDto; gatewayOrder: { configured: boolean; paymentSessionId: string | null; message: string } }> {
  return apiRequest("/api/v1/store/orders", {
    method: "POST",
    body: JSON.stringify(payload),
  });
}

export async function listStoreOrders(): Promise<StoreOrderDto[]> {
  return apiRequest<StoreOrderDto[]>("/api/v1/store/orders");
}

export async function listStoreLicenses(): Promise<CustomerLicenseDto[]> {
  return apiRequest<CustomerLicenseDto[]>("/api/v1/store/licenses");
}

export async function revealStoreLicenseKey(assignmentId: string): Promise<{ assignmentId: string; licenseKey: string }> {
  return apiRequest(`/api/v1/store/licenses/${assignmentId}/reveal`, { method: "POST" });
}

export interface SoftwareInstallerDto {
  id: string;
  productId: string;
  version: string;
  filename: string;
  filenameAliases: string;
  fileSizeBytes: number;
  sha256Checksum: string;
  signatureStatus: string;
  malwareScanStatus: string;
  approvalStatus: string;
  scanProvider: string | null;
}

export async function getAdminSoftwareSummary(): Promise<StoreAdminSummaryDto> {
  return apiRequest<StoreAdminSummaryDto>("/api/v1/admin/software/summary");
}

export async function listAdminSoftwareOrders(): Promise<StoreOrderDto[]> {
  return apiRequest<StoreOrderDto[]>("/api/v1/admin/software/orders");
}

export async function listAdminSoftwareInstallers(): Promise<SoftwareInstallerDto[]> {
  return apiRequest<SoftwareInstallerDto[]>("/api/v1/admin/software/installers");
}

export async function importAdminLicenseCsv(payload: {
  filename: string;
  csvContent: string;
  confirmCommit: boolean;
}): Promise<{ batch: { id: string; totalRows: number; importedCount: number; duplicateCount: number; quarantinedCount: number; invalidCount: number; status: string } }> {
  return apiRequest("/api/v1/admin/software/imports/csv", {
    method: "POST",
    body: JSON.stringify(payload),
  });
}
