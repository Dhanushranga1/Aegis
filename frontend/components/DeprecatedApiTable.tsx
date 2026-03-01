import type { DeprecatedUsageResponse } from "@/lib/types";

interface DeprecatedApiTableProps {
  usage: DeprecatedUsageResponse[];
}

/**
 * Table displaying deprecated API endpoint usage statistics.
 *
 * @param props.usage list of deprecated usage records aggregated by endpoint
 */
export function DeprecatedApiTable({ usage }: DeprecatedApiTableProps) {
  if (usage.length === 0) {
    return (
      <div className="bg-white rounded-lg border border-gray-200 p-8 text-center text-gray-500">
        No deprecated endpoint usage detected.
      </div>
    );
  }

  return (
    <div className="bg-white rounded-lg border border-gray-200 overflow-hidden">
      <table className="min-w-full divide-y divide-gray-200">
        <thead className="bg-gray-50">
          <tr>
            <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
              Method
            </th>
            <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
              Path
            </th>
            <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
              Total Calls
            </th>
            <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
              Last Used
            </th>
          </tr>
        </thead>
        <tbody className="bg-white divide-y divide-gray-100">
          {usage.map((item, index) => (
            <tr key={`${item.method}-${item.path}-${index}`}>
              <td className="px-4 py-3">
                <span className="font-mono text-xs font-bold text-gray-700 bg-gray-100 px-2 py-0.5 rounded">
                  {item.method}
                </span>
              </td>
              <td className="px-4 py-3 font-mono text-sm text-gray-900">{item.path}</td>
              <td className="px-4 py-3 text-sm text-yellow-700 font-medium">
                {item.usageCount.toLocaleString()}
              </td>
              <td className="px-4 py-3 text-sm text-gray-500">
                {new Date(item.lastUsed).toLocaleString()}
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
