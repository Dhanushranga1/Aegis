"use client";

import { useEffect } from "react";
import type { ShadowApiAlert } from "@/lib/types";

interface RealTimeAlertProps {
  alert: ShadowApiAlert;
  onDismiss: () => void;
}

/**
 * Toast notification component for real-time shadow API and deprecated usage alerts.
 * Automatically dismisses after 5 seconds.
 *
 * @param props.alert   the alert payload received from the WebSocket
 * @param props.onDismiss callback invoked when the toast is dismissed
 */
export function RealTimeAlert({ alert, onDismiss }: RealTimeAlertProps) {
  useEffect(() => {
    const timer = setTimeout(onDismiss, 5000);
    return () => clearTimeout(timer);
  }, [onDismiss]);

  const isShadowApi = alert.type === "SHADOW_API";

  const bgClass = isShadowApi
    ? "bg-red-50 border-red-200 text-red-800"
    : "bg-yellow-50 border-yellow-200 text-yellow-800";

  const label = isShadowApi ? "Shadow API Detected" : "Deprecated API Called";

  return (
    <div
      className={`flex items-start gap-3 p-4 rounded-lg border shadow-lg max-w-sm ${bgClass}`}
      role="alert"
    >
      <div className="flex-1 min-w-0">
        <p className="text-sm font-semibold">{label}</p>
        <p className="mt-1 text-xs font-mono truncate">
          {alert.method} {alert.path}
        </p>
        {isShadowApi && alert.severity && (
          <p className="mt-1 text-xs">Severity: {alert.severity}</p>
        )}
      </div>
      <button
        onClick={onDismiss}
        className="shrink-0 text-gray-400 hover:text-gray-600 text-lg leading-none"
        aria-label="Dismiss alert"
      >
        x
      </button>
    </div>
  );
}
