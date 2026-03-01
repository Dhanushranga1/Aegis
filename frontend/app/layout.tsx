import type { Metadata } from "next";
import "./globals.css";

export const metadata: Metadata = {
  title: "Aegis - Shadow API Discovery",
  description: "Real-time shadow API detection and governance platform",
};

/**
 * Root layout wrapping all Aegis dashboard pages.
 *
 * @param children page content injected by Next.js routing
 */
export default function RootLayout({
  children,
}: {
  children: React.ReactNode;
}) {
  return (
    <html lang="en">
      <body className="bg-gray-50 text-gray-900 antialiased">
        {children}
      </body>
    </html>
  );
}
