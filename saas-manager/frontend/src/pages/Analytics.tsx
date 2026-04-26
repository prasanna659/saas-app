import { useEffect, useState } from 'react';
import { api } from '../lib/api';
import { useAuth } from '../lib/AuthContext';
import { ResponsiveContainer, LineChart, Line, XAxis, YAxis, Tooltip, BarChart, Bar } from 'recharts';

// Mock data for analytics
const mockTrend = [
  { month: 'Jan', amount: 12000 },
  { month: 'Feb', amount: 13500 },
  { month: 'Mar', amount: 11800 },
  { month: 'Apr', amount: 14200 },
  { month: 'May', amount: 13800 },
  { month: 'Jun', amount: 15200 },
  { month: 'Jul', amount: 14500 },
  { month: 'Aug', amount: 15800 },
  { month: 'Sep', amount: 16200 },
  { month: 'Oct', amount: 14800 },
  { month: 'Nov', amount: 15500 },
  { month: 'Dec', amount: 16500 },
];

const mockByVendor = [
  { key: 'Microsoft', amount: 42000 },
  { key: 'AWS', amount: 28000 },
  { key: 'Slack', amount: 18000 },
  { key: 'GitHub', amount: 15000 },
  { key: 'Zoom', amount: 12000 },
  { key: 'Salesforce', amount: 9500 },
  { key: 'Atlassian', amount: 8200 },
  { key: 'Dropbox', amount: 6100 },
  { key: 'Notion', amount: 4800 },
  { key: 'Figma', amount: 3500 },
];

const mockRoi = [
  { tool: 'GitHub Enterprise', investment: 2100, value: 4500, roi: 114 },
  { tool: 'Slack Pro', investment: 800, value: 1800, roi: 125 },
  { tool: 'Microsoft Office 365', investment: 1200, value: 2800, roi: 133 },
  { tool: 'Zoom Pro', investment: 900, value: 1900, roi: 111 },
  { tool: 'AWS Business', investment: 2500, value: 5200, roi: 108 },
];

const mockSavings = [
  { opportunity: 'Consolidate Microsoft licenses', potential: 2400, difficulty: 'Medium' },
  { opportunity: 'Negotiate Slack enterprise discount', potential: 1200, difficulty: 'Low' },
  { opportunity: 'Cancel unused Zoom licenses', potential: 800, difficulty: 'Low' },
  { opportunity: 'Switch to GitHub Teams', potential: 600, difficulty: 'High' },
];

export default function Analytics() {
  const { user } = useAuth();
  const [trend, setTrend] = useState<any[]>([]);
  const [byVendor, setByVendor] = useState<any[]>([]);
  const [roi, setRoi] = useState<any[]>([]);
  const [savings, setSavings] = useState<any[]>([]);

  useEffect(() => {
    if (user) {
      // Load real data when authenticated
      (async () => {
        try {
          const [tr, ven, r, s] = await Promise.all([
            api.get('/analytics/spend-trend'),
            api.get('/analytics/spend-by-vendor'),
            api.get('/analytics/roi'),
            api.get('/analytics/savings-opportunities'),
          ]);
          setTrend(tr.data);
          setByVendor(ven.data.slice(0, 10));
          setRoi(r.data);
          setSavings(s.data);
        } catch (error) {
          console.error('Failed to load analytics data:', error);
          // Fallback to mock data on API error
          setTrend(mockTrend);
          setByVendor(mockByVendor);
          setRoi(mockRoi);
          setSavings(mockSavings);
        }
      })();
    } else {
      // Use mock data when not authenticated
      setTrend(mockTrend);
      setByVendor(mockByVendor);
      setRoi(mockRoi);
      setSavings(mockSavings);
    }
  }, [user]);

  return (
    <div className="space-y-5">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-lg font-semibold text-slate-900">Analytics</h1>
          <p className="text-sm text-slate-600">Spend trends, ROI per subscription, and savings opportunities.</p>
        </div>
        <a className="rounded-md border px-3 py-2 text-sm hover:bg-slate-50" href="/api/export/spend-report.pdf">
          Export PDF
        </a>
      </div>

      <div className="grid grid-cols-2 gap-4">
        <div className="rounded-xl border bg-white p-4">
          <div className="font-semibold text-slate-900">Spend trend (12m)</div>
          <div className="mt-4 h-64">
            <ResponsiveContainer width="100%" height="100%">
              <LineChart data={trend}>
                <XAxis dataKey="month" hide />
                <YAxis />
                <Tooltip />
                <Line type="monotone" dataKey="amount" stroke="#0f172a" strokeWidth={2} dot={false} />
              </LineChart>
            </ResponsiveContainer>
          </div>
        </div>

        <div className="rounded-xl border bg-white p-4">
          <div className="font-semibold text-slate-900">Spend by vendor</div>
          <div className="mt-4 h-64">
            <ResponsiveContainer width="100%" height="100%">
              <BarChart data={byVendor}>
                <XAxis dataKey="key" tick={{ fontSize: 11 }} />
                <YAxis />
                <Tooltip />
                <Bar dataKey="amount" fill="#0f172a" />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </div>
      </div>

      <div className="rounded-xl border bg-white p-4">
        <div className="font-semibold text-slate-900">ROI (cost per used seat)</div>
        <div className="mt-3 overflow-auto">
          <table className="w-full text-sm">
            <thead className="text-left text-slate-600">
              <tr className="border-b">
                <th className="py-2 pr-3">Tool</th>
                <th className="py-2 pr-3">Utilization</th>
                <th className="py-2 pr-3">Seats</th>
                <th className="py-2 pr-3 text-right">Cost</th>
                <th className="py-2 pr-3 text-right">Cost / used seat</th>
              </tr>
            </thead>
            <tbody>
              {roi.map((r) => (
                <tr key={r.subscriptionId} className="border-b">
                  <td className="py-2 pr-3 font-medium text-slate-900">{r.toolName}</td>
                  <td className="py-2 pr-3">{r.utilizationPercent}%</td>
                  <td className="py-2 pr-3">
                    {r.seatsUsed}/{r.seatsTotal}
                  </td>
                  <td className="py-2 pr-3 text-right">
                    {Number(r.cost).toFixed(2)} {r.currency}
                  </td>
                  <td className="py-2 pr-3 text-right">{Number(r.costPerUsedSeat).toFixed(2)}</td>
                </tr>
              ))}
              {roi.length === 0 ? (
                <tr>
                  <td className="py-4 text-slate-600" colSpan={5}>
                    No ROI data yet.
                  </td>
                </tr>
              ) : null}
            </tbody>
          </table>
        </div>
      </div>

      <div className="rounded-xl border bg-white p-4">
        <div className="font-semibold text-slate-900">Savings opportunities</div>
        <div className="mt-2 text-sm text-slate-600">License rightsizing recommendations (placeholder logic: utilization &lt; 50%).</div>
        <div className="mt-3 overflow-auto">
          <table className="w-full text-sm">
            <thead className="text-left text-slate-600">
              <tr className="border-b">
                <th className="py-2 pr-3">Tool</th>
                <th className="py-2 pr-3">Reason</th>
                <th className="py-2 pr-3">Utilization</th>
              </tr>
            </thead>
            <tbody>
              {savings.map((s) => (
                <tr key={s.subscriptionId} className="border-b">
                  <td className="py-2 pr-3 font-medium text-slate-900">{s.toolName}</td>
                  <td className="py-2 pr-3">{s.reason}</td>
                  <td className="py-2 pr-3">{s.utilizationPercent}%</td>
                </tr>
              ))}
              {savings.length === 0 ? (
                <tr>
                  <td className="py-4 text-slate-600" colSpan={3}>
                    No opportunities found.
                  </td>
                </tr>
              ) : null}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}

