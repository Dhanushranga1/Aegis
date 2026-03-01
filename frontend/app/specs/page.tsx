"use client";

import { SpecUploadForm } from "@/components/SpecUploadForm";

/**
 * Page for uploading and managing OpenAPI specifications.
 */
export default function SpecsPage() {
  return (
    <div className="min-h-screen bg-gray-50">
      <header className="bg-white border-b border-gray-200 px-6 py-4">
        <div className="max-w-7xl mx-auto flex items-center justify-between">
          <h1 className="text-xl font-semibold text-gray-900">Aegis Dashboard</h1>
          <nav className="flex items-center gap-6 text-sm">
            <a href="/" className="text-gray-600 hover:text-gray-900">Dashboard</a>
            <a href="/shadow-apis" className="text-gray-600 hover:text-gray-900">Shadow APIs</a>
          </nav>
        </div>
      </header>

      <main className="max-w-3xl mx-auto px-6 py-8">
        <h2 className="text-2xl font-semibold text-gray-900 mb-2">Upload API Specification</h2>
        <p className="text-gray-600 mb-8">
          Upload an OpenAPI 3.0 specification (YAML or JSON). Aegis will parse all endpoints and
          use them to detect shadow APIs in real-time traffic.
        </p>
        <SpecUploadForm />
      </main>
    </div>
  );
}
