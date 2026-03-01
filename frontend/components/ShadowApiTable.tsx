"use client";

import { useState } from "react";
import type { ShadowApiResponse } from "@/lib/types";
import { DocumentButton } from "./DocumentButton";

interface ShadowApiTableProps {
  shadowApis: ShadowApiResponse[];
  onResolved?: () => void;
}

type SortKey = "method" | "path" | "firstSeen" | "hitCount" | "severity";

/**
 * Sortable table displaying detected shadow APIs with action buttons for documenting
 * and resolving individual entries.
 *
 * @param props.shadowApis list of shadow API records to display
 * @param props.onResolved optional callback invoked when a shadow API is resolved
 */
export function ShadowApiTable({ shadowApis, onResolved }: ShadowApiTableProps) {
  const [sortKey, setSortKey] = useState<SortKey>("hitCount");
  const [sortAsc, setSortAsc] = useState(false);

  if (shadowApis.length === 0) {
    return (
      <div className="bg-white rounded-lg border border-gray-200 p-8 text-center text-gray-500">
        No shadow APIs detected. Upload an OpenAPI specification to begin monitoring.
      </div>
    );
  }

  const sorted = [...shadowApis].sort((a, b) => {
    const aVal = a[sortKey];
    const bVal = b[sortKey];
    const cmp = aVal < bVal ? -1 : aVal > bVal ? 1 : 0;
    return sortAsc ? cmp : -cmp;
  });

  const handleSort = (key: SortKey) => {
    if (sortKey === key) {
      setSortAsc(!sortAsc);
    } else {
      setSortKey(key);
      setSortAsc(false);
    }
  };

  const severityBadge = (severity: string) => {
    const classes: Record<string, string> = {
      HIGH: "bg-red-100 text-red-700",
      MEDIUM: "bg-yellow-100 text-yellow-700",
      LOW: "bg-green-100 text-green-700",
    };
    return (
      <span className={`px-2 py-0.5 rounded text-xs font-medium ${classes[severity] ?? ""}`}>
        {severity}
      </span>
    );
  };

  const SortHeader = ({ label, column }: { label: string; column: SortKey }) => (
    <th
      className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider cursor-pointer hover:text-gray-700 select-none"
      onClick={() => handleSort(column)}
    >
      {label} {sortKey === column ? (sortAsc ? "↑" : "↓") : ""}
    </th>
  );

  return (
    <div className="bg-white rounded-lg border border-gray-200 overflow-hidden">
      <table className="min-w-full divide-y divide-gray-200">
        <thead className="bg-gray-50">
          <tr>
            <SortHeader label="Method" column="method" />
            <SortHeader label="Path" column="path" />
            <SortHeader label="First Seen" column="firstSeen" />
            <SortHeader label="Hits" column="hitCount" />
            <SortHeader label="Severity" column="severity" />
            <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
              Actions
            </th>
          </tr>
        </thead>
        <tbody className="bg-white divide-y divide-gray-100">
          {sorted.map((api) => (
            <tr key={api.id} className={api.resolved ? "opacity-50" : ""}>
              <td className="px-4 py-3">
                <span className="font-mono text-xs font-bold text-gray-700 bg-gray-100 px-2 py-0.5 rounded">
                  {api.method}
                </span>
              </td>
              <td className="px-4 py-3 font-mono text-sm text-gray-900 max-w-xs truncate">
                {api.path}
              </td>
              <td className="px-4 py-3 text-sm text-gray-500">
                {new Date(api.firstSeen).toLocaleString()}
              </td>
              <td className="px-4 py-3 text-sm text-gray-700 font-medium">
                {api.hitCount.toLocaleString()}
              </td>
              <td className="px-4 py-3">{severityBadge(api.severity)}</td>
              <td className="px-4 py-3">
                {!api.resolved && (
                  <DocumentButton shadowApiId={api.id} onResolved={onResolved} />
                )}
                {api.resolved && (
                  <span className="text-xs text-gray-400">Resolved</span>
                )}
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
