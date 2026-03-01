"use client";

import { useState } from "react";
import { generateSpec } from "@/lib/api";
import type { PendingSpecResponse } from "@/lib/types";
import { SpecReviewModal } from "./SpecReviewModal";

interface DocumentButtonProps {
  shadowApiId: number;
  onResolved?: () => void;
}

/**
 * Button that triggers auto-documentation generation for a shadow API.
 * On click, calls the backend to generate an OpenAPI spec fragment and opens
 * the review modal for user inspection and approval.
 *
 * @param props.shadowApiId the ID of the shadow API to document
 * @param props.onResolved  optional callback invoked after the spec is approved
 */
export function DocumentButton({ shadowApiId, onResolved }: DocumentButtonProps) {
  const [loading, setLoading] = useState(false);
  const [pendingSpec, setPendingSpec] = useState<PendingSpecResponse | null>(null);
  const [error, setError] = useState<string | null>(null);

  const handleDocument = async () => {
    setLoading(true);
    setError(null);

    try {
      const spec = await generateSpec(shadowApiId);
      setPendingSpec(spec);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Generation failed");
    } finally {
      setLoading(false);
    }
  };

  return (
    <>
      <button
        onClick={handleDocument}
        disabled={loading}
        title={error ?? undefined}
        className="text-xs px-2 py-1 rounded border border-blue-300 text-blue-600 hover:bg-blue-50 disabled:opacity-50"
      >
        {loading ? "Generating..." : "Document"}
      </button>

      {pendingSpec && (
        <SpecReviewModal
          pendingSpec={pendingSpec}
          onClose={() => setPendingSpec(null)}
          onApproved={() => {
            setPendingSpec(null);
            onResolved?.();
          }}
        />
      )}
    </>
  );
}
