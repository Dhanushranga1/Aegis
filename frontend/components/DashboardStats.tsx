import type { DashboardSummaryResponse } from "@/lib/types";

interface DashboardStatsProps {
  summary: DashboardSummaryResponse;
}

/**
 * Summary statistics cards displayed at the top of the Aegis dashboard.
 * Shows total traffic volume, unresolved shadow API count, and deprecated usage count.
 *
 * @param props.summary the dashboard summary data from the backend
 */
export function DashboardStats({ summary }: DashboardStatsProps) {
  return (
    <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
      <StatCard
        label="Total Traffic"
        value={summary.totalTraffic.toLocaleString()}
        color="blue"
      />
      <StatCard
        label="Shadow APIs"
        value={summary.shadowApisCount.toString()}
        color={summary.shadowApisCount > 0 ? "red" : "green"}
      />
      <StatCard
        label="Deprecated Calls"
        value={summary.deprecatedUsageCount.toLocaleString()}
        color={summary.deprecatedUsageCount > 0 ? "yellow" : "green"}
      />
    </div>
  );
}

interface StatCardProps {
  label: string;
  value: string;
  color: "blue" | "red" | "green" | "yellow";
}

const colorClasses: Record<StatCardProps["color"], string> = {
  blue: "text-blue-600",
  red: "text-red-600",
  green: "text-green-600",
  yellow: "text-yellow-600",
};

function StatCard({ label, value, color }: StatCardProps) {
  return (
    <div className="bg-white rounded-lg shadow-sm border border-gray-200 p-6">
      <p className="text-sm font-medium text-gray-500">{label}</p>
      <p className={`mt-2 text-3xl font-bold ${colorClasses[color]}`}>{value}</p>
    </div>
  );
}
