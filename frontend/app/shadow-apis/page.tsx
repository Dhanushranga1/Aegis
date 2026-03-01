"use client";

import { useEffect, useState } from "react";
import { ShadowApiTable } from "@/components/ShadowApiTable";
import { fetchShadowApis } from "@/lib/api";
import type { ShadowApiResponse } from "@/lib/types";

/**
 * Full shadow API list page with resolved/unresolved filter.
 */
export default function ShadowApisPage() {
  const [shadowApis, setShadowApis] = useState<ShadowApiResponse[]>([]);
  const [showResolved, setShowResolved] = useState(false);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    setLoading(true);
    fetchShadowApis(showResolved)
      .then(setShadowApis)
      .catch(() => { window.location.href = "/login"; })
      .finally(() => setLoading(false));
  }, [showResolved]);

  return (
    <div className="min-h-screen bg-gray-50">
      <header className="bg-white border-b border-gray-200 px-6 py-4">
        <div className="max-w-7xl mx-auto flex items-center justify-between">
          <h1 className="text-xl font-semibold text-gray-900">Aegis Dashboard</h1>
          <nav className="flex items-center gap-6 text-sm">
            <a href="/" className="text-gray-600 hover:text-gray-900">Dashboard</a>
            <a href="/specs" className="text-gray-600 hover:text-gray-900">Upload Spec</a>
          </nav>
        </div>
      </header>

      <main className="max-w-7xl mx-auto px-6 py-8">
        <div className="flex items-center justify-between mb-6">
          <h2 className="text-2xl font-semibold text-gray-900">Shadow APIs</h2>
          <label className="flex items-center gap-2 text-sm text-gray-600 cursor-pointer">
            <input
              type="checkbox"
              checked={showResolved}
              onChange={(e) => setShowResolved(e.target.checked)}
              className="rounded"
            />
            Show resolved
          </label>
        </div>

        {loading ? (
          <p className="text-gray-500">Loading...</p>
        ) : (
          <ShadowApiTable
            shadowApis={shadowApis}
            onResolved={() => fetchShadowApis(showResolved).then(setShadowApis)}
          />
        )}
      </main>
    </div>
  );
}
