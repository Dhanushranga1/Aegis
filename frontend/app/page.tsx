"use client";

import { useEffect, useState } from "react";
import { DashboardStats } from "@/components/DashboardStats";
import { ShadowApiTable } from "@/components/ShadowApiTable";
import { DeprecatedApiTable } from "@/components/DeprecatedApiTable";
import { RealTimeAlert } from "@/components/RealTimeAlert";
import { fetchDashboardSummary, fetchShadowApis, fetchDeprecatedUsage } from "@/lib/api";
import { connectAlertsWebSocket } from "@/lib/websocket";
import type {
  DashboardSummaryResponse,
  DeprecatedUsageResponse,
  ShadowApiAlert,
  ShadowApiResponse,
} from "@/lib/types";

/**
 * Main dashboard page showing real-time shadow API and traffic metrics.
 */
export default function DashboardPage() {
  const [summary, setSummary] = useState<DashboardSummaryResponse | null>(null);
  const [shadowApis, setShadowApis] = useState<ShadowApiResponse[]>([]);
  const [deprecatedUsage, setDeprecatedUsage] = useState<DeprecatedUsageResponse[]>([]);
  const [alerts, setAlerts] = useState<ShadowApiAlert[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    async function loadData() {
      try {
        const [summaryData, shadowData, deprecatedData] = await Promise.all([
          fetchDashboardSummary(),
          fetchShadowApis(),
          fetchDeprecatedUsage(),
        ]);
        setSummary(summaryData);
        setShadowApis(shadowData);
        setDeprecatedUsage(deprecatedData);
      } catch {
        // Authentication failure — redirect to login
        window.location.href = "/login";
      } finally {
        setLoading(false);
      }
    }

    loadData();

    const disconnect = connectAlertsWebSocket((alert) => {
      setAlerts((prev) => [alert, ...prev].slice(0, 5));
      // Refresh data when a new alert arrives
      fetchDashboardSummary().then(setSummary).catch(() => {});
      fetchShadowApis().then(setShadowApis).catch(() => {});
    });

    return disconnect;
  }, []);

  const dismissAlert = (index: number) => {
    setAlerts((prev) => prev.filter((_, i) => i !== index));
  };

  if (loading) {
    return (
      <div className="min-h-screen flex items-center justify-center">
        <p className="text-gray-500">Loading dashboard...</p>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-gray-50">
      <header className="bg-white border-b border-gray-200 px-6 py-4">
        <div className="max-w-7xl mx-auto flex items-center justify-between">
          <h1 className="text-xl font-semibold text-gray-900">Aegis Dashboard</h1>
          <nav className="flex items-center gap-6 text-sm">
            <a href="/specs" className="text-gray-600 hover:text-gray-900">Upload Spec</a>
            <a href="/shadow-apis" className="text-gray-600 hover:text-gray-900">Shadow APIs</a>
          </nav>
        </div>
      </header>

      <main className="max-w-7xl mx-auto px-6 py-8 space-y-8">
        {summary && <DashboardStats summary={summary} />}

        <section>
          <h2 className="text-lg font-semibold text-gray-900 mb-4">Recent Shadow APIs</h2>
          <ShadowApiTable shadowApis={shadowApis} />
        </section>

        <section>
          <h2 className="text-lg font-semibold text-gray-900 mb-4">Deprecated Endpoint Usage</h2>
          <DeprecatedApiTable usage={deprecatedUsage} />
        </section>
      </main>

      <div className="fixed bottom-4 right-4 space-y-2 z-50">
        {alerts.map((alert, index) => (
          <RealTimeAlert
            key={`${alert.timestamp}-${index}`}
            alert={alert}
            onDismiss={() => dismissAlert(index)}
          />
        ))}
      </div>
    </div>
  );
}
