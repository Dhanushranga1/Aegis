import type {
  AuthResponse,
  DashboardSummaryResponse,
  DeprecatedUsageResponse,
  PendingSpecResponse,
  ShadowApiResponse,
  SpecUploadResponse,
} from "./types";

const API_BASE = process.env.NEXT_PUBLIC_API_URL ?? "http://localhost:8080";

/**
 * Retrieves the stored JWT token from local storage.
 *
 * @returns the token string, or null if not authenticated
 */
function getToken(): string | null {
  if (typeof window === "undefined") return null;
  return localStorage.getItem("aegis_token");
}

/**
 * Builds standard JSON request headers including the Authorization token if available.
 */
function jsonHeaders(): HeadersInit {
  const headers: Record<string, string> = {
    "Content-Type": "application/json",
  };
  const token = getToken();
  if (token) {
    headers["Authorization"] = `Bearer ${token}`;
  }
  return headers;
}

/**
 * Builds request headers for authenticated requests without Content-Type
 * (used for multipart/form-data uploads).
 */
function authHeaders(): HeadersInit {
  const headers: Record<string, string> = {};
  const token = getToken();
  if (token) {
    headers["Authorization"] = `Bearer ${token}`;
  }
  return headers;
}

/**
 * Authenticates with username and password, stores the returned JWT token.
 *
 * @param username the dashboard username
 * @param password the plaintext password
 * @returns the auth response containing the token and username
 * @throws Error if authentication fails
 */
export async function login(username: string, password: string): Promise<AuthResponse> {
  const response = await fetch(`${API_BASE}/api/auth/login`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ username, password }),
  });

  if (!response.ok) {
    throw new Error("Invalid credentials");
  }

  const data: AuthResponse = await response.json();
  localStorage.setItem("aegis_token", data.token);
  localStorage.setItem("aegis_username", data.username);
  return data;
}

/**
 * Clears the stored authentication token (logout).
 */
export function logout(): void {
  localStorage.removeItem("aegis_token");
  localStorage.removeItem("aegis_username");
}

/**
 * Fetches the dashboard summary statistics.
 *
 * @returns summary metrics including traffic volume and alert counts
 * @throws Error if the request fails
 */
export async function fetchDashboardSummary(): Promise<DashboardSummaryResponse> {
  const response = await fetch(`${API_BASE}/api/dashboard/summary`, {
    headers: jsonHeaders(),
  });
  if (!response.ok) throw new Error("Failed to fetch dashboard summary");
  return response.json();
}

/**
 * Fetches the list of shadow APIs.
 *
 * @param resolved if true, includes resolved shadow APIs; defaults to false
 * @returns array of shadow API records
 */
export async function fetchShadowApis(resolved = false): Promise<ShadowApiResponse[]> {
  const response = await fetch(
    `${API_BASE}/api/dashboard/shadow-apis?resolved=${resolved}`,
    { headers: jsonHeaders() }
  );
  if (!response.ok) throw new Error("Failed to fetch shadow APIs");
  return response.json();
}

/**
 * Fetches deprecated endpoint usage statistics.
 *
 * @returns array of deprecated usage records grouped by endpoint
 */
export async function fetchDeprecatedUsage(): Promise<DeprecatedUsageResponse[]> {
  const response = await fetch(`${API_BASE}/api/dashboard/deprecated-usage`, {
    headers: jsonHeaders(),
  });
  if (!response.ok) throw new Error("Failed to fetch deprecated usage");
  return response.json();
}

/**
 * Uploads an OpenAPI specification file to the backend.
 *
 * @param file    the YAML or JSON OpenAPI file
 * @param name    human-readable name for the spec
 * @param version version label for the spec
 * @returns upload response including the count of parsed endpoints
 * @throws Error if the upload or parsing fails
 */
export async function uploadSpec(
  file: File,
  name: string,
  version: string
): Promise<SpecUploadResponse> {
  const formData = new FormData();
  formData.append("file", file);
  formData.append("name", name);
  formData.append("version", version);

  const response = await fetch(`${API_BASE}/api/specs`, {
    method: "POST",
    headers: authHeaders(),
    body: formData,
  });

  if (!response.ok) {
    const error = await response.json().catch(() => ({ message: response.statusText }));
    throw new Error(error.message ?? "Spec upload failed");
  }

  return response.json();
}

/**
 * Generates an OpenAPI spec fragment for a shadow API based on captured samples.
 *
 * @param shadowApiId the ID of the shadow API to document
 * @returns the generated pending spec awaiting review
 * @throws Error if generation fails or no samples are available
 */
export async function generateSpec(shadowApiId: number): Promise<PendingSpecResponse> {
  const response = await fetch(
    `${API_BASE}/api/shadow-apis/${shadowApiId}/generate-spec`,
    { method: "POST", headers: jsonHeaders() }
  );
  if (!response.ok) {
    const error = await response.json().catch(() => ({ message: response.statusText }));
    throw new Error(error.message ?? "Spec generation failed");
  }
  return response.json();
}

/**
 * Approves a pending spec, marking it as reviewed and the associated shadow API as resolved.
 *
 * @param pendingSpecId the ID of the pending spec to approve
 * @returns the updated pending spec record
 */
export async function approveSpec(pendingSpecId: number): Promise<PendingSpecResponse> {
  const response = await fetch(
    `${API_BASE}/api/shadow-apis/pending/${pendingSpecId}/approve`,
    { method: "POST", headers: jsonHeaders() }
  );
  if (!response.ok) throw new Error("Failed to approve spec");
  return response.json();
}
