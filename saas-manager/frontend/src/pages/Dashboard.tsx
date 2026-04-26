import { useEffect, useMemo, useState } from 'react';
import { api } from '../lib/api';
import { useAuth } from '../lib/AuthContext';
import { Line, LineChart, ResponsiveContainer, Tooltip, XAxis, YAxis, Pie, PieChart, Cell, BarChart, Bar } from 'recharts';

type SpendTrendPoint = { month: string; amount: number };
type SpendSlice = { key: string; amount: number };
type Subscription = { id: number; toolName: string; renewalDate: string | null; seatsTotal: number; seatsUsed: number; utilizationPercent: number; cost: number; currency: string };

const COLORS = ['#0f172a', '#334155', '#64748b', '#94a3b8', '#cbd5e1'];

// Mock data for demonstration
const mockTotals = { monthlySpend: 12500, annualSpend: 150000, currency: 'USD' };
const mockTrend: SpendTrendPoint[] = [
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
const mockByCategory: SpendSlice[] = [
  { key: 'Productivity', amount: 45000 },
  { key: 'Communication', amount: 35000 },
  { key: 'Development', amount: 28000 },
  { key: 'Security', amount: 22000 },
  { key: 'Analytics', amount: 19000 },
];
const mockByVendor: SpendSlice[] = [
  { key: 'Microsoft', amount: 42000 },
  { key: 'Slack', amount: 18000 },
  { key: 'GitHub', amount: 15000 },
  { key: 'AWS', amount: 28000 },
  { key: 'Zoom', amount: 12000 },
];
const mockExpiring: Subscription[] = [
  { id: 1, toolName: 'Microsoft Office 365', renewalDate: '2026-05-15', seatsTotal: 50, seatsUsed: 45, utilizationPercent: 90, cost: 1200, currency: 'USD' },
  { id: 2, toolName: 'Slack Pro', renewalDate: '2026-05-20', seatsTotal: 100, seatsUsed: 85, utilizationPercent: 85, cost: 800, currency: 'USD' },
  { id: 3, toolName: 'GitHub Enterprise', renewalDate: '2026-06-01', seatsTotal: 25, seatsUsed: 20, utilizationPercent: 80, cost: 2100, currency: 'USD' },
  { id: 4, toolName: 'Zoom Pro', renewalDate: '2026-06-10', seatsTotal: 75, seatsUsed: 60, utilizationPercent: 80, cost: 900, currency: 'USD' },
];
const mockInsights = [
  { id: 1, suggestionType: 'Cost Optimization', message: 'Consider consolidating Microsoft licenses - you have 10% unused capacity across teams.' },
  { id: 2, suggestionType: 'Security', message: 'Update password policies for Slack integration to meet compliance requirements.' },
  { id: 3, suggestionType: 'Usage Analysis', message: 'GitHub usage has increased 25% this quarter - consider upgrading your plan.' },
];

export default function Dashboard() {
  const { user } = useAuth();
  const [totals, setTotals] = useState<{ monthlySpend: number; annualSpend: number; currency: string } | null>(null);
  const [trend, setTrend] = useState<SpendTrendPoint[]>([]);
  const [byCategory, setByCategory] = useState<SpendSlice[]>([]);
  const [byVendor, setByVendor] = useState<SpendSlice[]>([]);
  const [expiring, setExpiring] = useState<Subscription[]>([]);
  const [insights, setInsights] = useState<any[]>([]);

  useEffect(() => {
    if (user) {
      // Load real data when authenticated
      (async () => {
        try {
          const [t, tr, cat, ven, ex, ai] = await Promise.all([
            api.get('/analytics/total-spend?currency=USD'),
            api.get('/analytics/spend-trend'),
            api.get('/analytics/spend-by-category'),
            api.get('/analytics/spend-by-vendor'),
            api.get('/subscriptions/expiring-soon?days=30'),
            api.get('/ai/insights'),
          ]);
          setTotals(t.data);
          setTrend(tr.data);
          setByCategory(cat.data);
          setByVendor(ven.data.slice(0, 5));
          setExpiring(ex.data);
          setInsights(ai.data);
        } catch (error) {
          console.error('Failed to load dashboard data:', error);
          // Fallback to mock data on API error
          setTotals(mockTotals);
          setTrend(mockTrend);
          setByCategory(mockByCategory);
          setByVendor(mockByVendor);
          setExpiring(mockExpiring);
          setInsights(mockInsights);
        }
      })();
    } else {
      // Use mock data when not authenticated
      setTotals(mockTotals);
      setTrend(mockTrend);
      setByCategory(mockByCategory);
      setByVendor(mockByVendor);
      setExpiring(mockExpiring);
      setInsights(mockInsights);
    }
  }, [user]);

  const cards = useMemo(() => {
    const unusedLicenses = expiring.filter((s) => s.utilizationPercent < 50).length;
    return [
      { label: 'Annual Spend', value: totals ? `${Number(totals.annualSpend).toFixed(2)} ${totals.currency}` : '—' },
      { label: 'Expiring Soon', value: `${expiring.length}` },
      { label: 'Unused / Underused', value: `${unusedLicenses}` },
      { label: 'Top Vendors', value: `${byVendor.length}` },
    ];
  }, [totals, expiring, byVendor]);

  return (
    <div className="space-y-6">
      <div className="grid grid-cols-4 gap-3">
        {cards.map((c) => (
          <div key={c.label} className="rounded-xl border bg-white p-4">
            <div className="text-sm text-slate-600">{c.label}</div>
            <div className="mt-1 text-xl font-semibold text-slate-900">{c.value}</div>
          </div>
        ))}
      </div>

      <div className="grid grid-cols-3 gap-4">
        <div className="col-span-2 rounded-xl border bg-white p-4">
          <div className="flex items-center justify-between">
            <div className="font-semibold text-slate-900">Monthly spend trend (12m)</div>
          </div>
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
          <div className="font-semibold text-slate-900">Spend by category</div>
          <div className="mt-4 h-64">
            <ResponsiveContainer width="100%" height="100%">
              <PieChart>
                <Pie data={byCategory} dataKey="amount" nameKey="key" innerRadius={55} outerRadius={85}>
                  {byCategory.map((_, idx) => (
                    <Cell key={idx} fill={COLORS[idx % COLORS.length]} />
                  ))}
                </Pie>
                <Tooltip />
              </PieChart>
            </ResponsiveContainer>
          </div>
        </div>
      </div>

      <div className="grid grid-cols-3 gap-4">
        <div className="col-span-2 rounded-xl border bg-white p-4">
          <div className="font-semibold text-slate-900">Top vendors by cost</div>
          <div className="mt-4 h-64">
            <ResponsiveContainer width="100%" height="100%">
              <BarChart data={byVendor}>
                <XAxis dataKey="key" tick={{ fontSize: 12 }} />
                <YAxis />
                <Tooltip />
                <Bar dataKey="amount" fill="#0f172a" />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </div>

        <div className="rounded-xl border bg-white p-4">
          <div className="font-semibold text-slate-900">AI insights</div>
          <div className="mt-3 space-y-2">
            {insights.length === 0 ? <div className="text-sm text-slate-600">No suggestions yet.</div> : null}
            {insights.slice(0, 5).map((s) => (
              <div key={s.id} className="rounded-md bg-slate-50 p-3 text-sm">
                <div className="font-medium text-slate-900">{s.suggestionType}</div>
                <div className="mt-1 text-slate-700">{s.message}</div>
              </div>
            ))}
          </div>
        </div>
      </div>

      <div className="rounded-xl border bg-white p-4">
        <div className="font-semibold text-slate-900">Upcoming renewals (30 days)</div>
        <div className="mt-3 overflow-auto">
          <table className="w-full text-sm">
            <thead className="text-left text-slate-600">
              <tr>
                <th className="py-2">Tool</th>
                <th className="py-2">Renewal</th>
                <th className="py-2">Utilization</th>
              </tr>
            </thead>
            <tbody>
              {expiring.map((s) => (
                <tr key={s.id} className="border-t">
                  <td className="py-2">{s.toolName}</td>
                  <td className="py-2">{s.renewalDate ?? '—'}</td>
                  <td className="py-2">{s.utilizationPercent}%</td>
                </tr>
              ))}
              {expiring.length === 0 ? (
                <tr>
                  <td className="py-3 text-slate-600" colSpan={3}>
                    No renewals in the next 30 days.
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

