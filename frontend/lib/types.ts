/**
 * TypeScript type definitions mirroring all Aegis backend DTOs.
 */

export interface DashboardSummaryResponse {
  totalTraffic: number;
  shadowApisCount: number;
  deprecatedUsageCount: number;
  lastUpdated: string;
}

export interface ShadowApiResponse {
  id: number;
  method: string;
  path: string;
  firstSeen: string;
  lastSeen: string;
  hitCount: number;
  severity: "HIGH" | "MEDIUM" | "LOW";
  resolved: boolean;
}

export interface DeprecatedUsageResponse {
  method: string;
  path: string;
  usageCount: number;
  lastUsed: string;
}

export interface SpecUploadResponse {
  id: number;
  name: string;
  version: string;
  endpointsCount: number;
  deprecatedCount: number;
  uploadedAt: string;
}

export interface PendingSpecResponse {
  id: number;
  shadowApiId: number;
  generatedSpec: string;
  aiDescription: string | null;
  approved: boolean;
  createdAt: string;
}

export type AlertType = "SHADOW_API" | "DEPRECATED_USAGE";

export interface ShadowApiAlert {
  type: AlertType;
  method: string;
  path: string;
  timestamp: string;
  severity: "HIGH" | "MEDIUM" | "LOW" | null;
}

export interface AuthResponse {
  token: string;
  username: string;
}
