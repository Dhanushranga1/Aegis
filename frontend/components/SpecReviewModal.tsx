"use client";

import { useState } from "react";
import { approveSpec } from "@/lib/api";
import type { PendingSpecResponse } from "@/lib/types";

interface SpecReviewModalProps {
  pendingSpec: PendingSpecResponse;
  onClose: () => void;
  onApproved: () => void;
}

/**
 * Modal dialog for reviewing a generated OpenAPI spec fragment before approving it.
 *
 * <p>The user can inspect the generated YAML and optionally the AI-generated description
 * before clicking "Approve" to merge it into the official specification, or "Reject" to
 * dismiss without making changes.</p>
 *
 * @param props.pendingSpec the generated spec awaiting review
 * @param props.onClose     callback to close the modal without approving
 * @param props.onApproved  callback invoked after successful approval
 */
export function SpecReviewModal({ pendingSpec, onClose, onApproved }: SpecReviewModalProps) {
  const [approving, setApproving] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const handleApprove = async () => {
    setApproving(true);
    setError(null);

    try {
      await approveSpec(pendingSpec.id);
      onApproved();
    } catch {
      setError("Failed to approve spec. Please try again.");
      setApproving(false);
    }
  };

  return (
    <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50 p-4">
      <div className="bg-white rounded-lg shadow-xl max-w-2xl w-full max-h-screen overflow-y-auto">
        <div className="px-6 py-4 border-b border-gray-200 flex items-center justify-between">
          <h2 className="text-lg font-semibold text-gray-900">Review Generated Spec</h2>
          <button
            onClick={onClose}
            className="text-gray-400 hover:text-gray-600 text-2xl leading-none"
            aria-label="Close modal"
          >
            x
          </button>
        </div>

        <div className="px-6 py-4 space-y-4">
          {pendingSpec.aiDescription && (
            <div className="bg-blue-50 border border-blue-200 rounded p-3">
              <p className="text-xs font-medium text-blue-700 mb-1">AI-Generated Description</p>
              <p className="text-sm text-blue-900">{pendingSpec.aiDescription}</p>
            </div>
          )}

          <div>
            <p className="text-xs font-medium text-gray-500 mb-2 uppercase tracking-wide">
              Generated OpenAPI Fragment
            </p>
            <pre className="bg-gray-900 text-green-300 text-xs p-4 rounded-lg overflow-x-auto whitespace-pre-wrap font-mono">
              {pendingSpec.generatedSpec}
            </pre>
          </div>

          <p className="text-sm text-gray-500">
            Approving this spec will mark the shadow API as resolved and add this endpoint
            definition to your official specification.
          </p>

          {error && (
            <div className="bg-red-50 border border-red-200 text-red-700 px-3 py-2 rounded text-sm">
              {error}
            </div>
          )}
        </div>

        <div className="px-6 py-4 border-t border-gray-200 flex items-center justify-end gap-3">
          <button
            onClick={onClose}
            className="px-4 py-2 text-sm text-gray-600 border border-gray-300 rounded-md hover:bg-gray-50"
          >
            Reject
          </button>
          <button
            onClick={handleApprove}
            disabled={approving}
            className="px-4 py-2 text-sm text-white bg-green-600 rounded-md hover:bg-green-700 disabled:opacity-50"
          >
            {approving ? "Approving..." : "Approve & Merge"}
          </button>
        </div>
      </div>
    </div>
  );
}
