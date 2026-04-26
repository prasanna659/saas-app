import { useEffect, useMemo, useState } from 'react';
import { Link } from 'react-router-dom';
import { api } from '../lib/api';
import { useAuth } from '../lib/AuthContext';

type Subscription = {
  id: number;
  toolName: string;
  vendorName: string | null;
  category: string;
  status: 'ACTIVE' | 'EXPIRED' | 'CANCELLED';
  billingCycle: 'MONTHLY' | 'ANNUAL';
  cost: number;
  currency: string;
  seatsTotal: number;
  seatsUsed: number;
  utilizationPercent: number;
  renewalDate: string | null;
  department?: string | null;
};

const statusBadge = (status: Subscription['status']) => {
  const base = 'inline-flex items-center rounded-full px-2 py-0.5 text-xs font-medium';
  if (status === 'ACTIVE') return `${base} bg-emerald-50 text-emerald-700`;
  if (status === 'EXPIRED') return `${base} bg-red-50 text-red-700`;
  return `${base} bg-slate-100 text-slate-700`;
};

// Mock data for subscriptions
const mockSubscriptions: Subscription[] = [
  {
    id: 1,
    toolName: 'Microsoft Office 365',
    vendorName: 'Microsoft',
    category: 'Productivity',
    status: 'ACTIVE',
    billingCycle: 'ANNUAL',
    cost: 1200,
    currency: 'USD',
    seatsTotal: 50,
    seatsUsed: 45,
    utilizationPercent: 90,
    renewalDate: '2026-05-15',
    department: 'All'
  },
  {
    id: 2,
    toolName: 'Slack Pro',
    vendorName: 'Slack',
    category: 'Communication',
    status: 'ACTIVE',
    billingCycle: 'MONTHLY',
    cost: 800,
    currency: 'USD',
    seatsTotal: 100,
    seatsUsed: 85,
    utilizationPercent: 85,
    renewalDate: '2026-05-20',
    department: 'Engineering'
  },
  {
    id: 3,
    toolName: 'GitHub Enterprise',
    vendorName: 'GitHub',
    category: 'Development',
    status: 'ACTIVE',
    billingCycle: 'ANNUAL',
    cost: 2100,
    currency: 'USD',
    seatsTotal: 25,
    seatsUsed: 20,
    utilizationPercent: 80,
    renewalDate: '2026-06-01',
    department: 'Engineering'
  },
  {
    id: 4,
    toolName: 'Zoom Pro',
    vendorName: 'Zoom',
    category: 'Communication',
    status: 'ACTIVE',
    billingCycle: 'MONTHLY',
    cost: 900,
    currency: 'USD',
    seatsTotal: 75,
    seatsUsed: 60,
    utilizationPercent: 80,
    renewalDate: '2026-06-10',
    department: 'All'
  },
  {
    id: 5,
    toolName: 'AWS Business',
    vendorName: 'Amazon Web Services',
    category: 'Cloud',
    status: 'ACTIVE',
    billingCycle: 'MONTHLY',
    cost: 2500,
    currency: 'USD',
    seatsTotal: 10,
    seatsUsed: 8,
    utilizationPercent: 80,
    renewalDate: '2026-07-01',
    department: 'IT'
  }
];

const mockVendors = [
  { id: 1, name: 'Microsoft' },
  { id: 2, name: 'Slack' },
  { id: 3, name: 'GitHub' },
  { id: 4, name: 'Zoom' },
  { id: 5, name: 'Amazon Web Services' }
];

export default function Subscriptions() {
  const { user } = useAuth();
  const [items, setItems] = useState<Subscription[]>([]);
  const [query, setQuery] = useState('');
  const [showCreate, setShowCreate] = useState(false);
  const [vendors, setVendors] = useState<{ id: number; name: string }[]>([]);

  useEffect(() => {
    if (user) {
      // Load real data when authenticated
      (async () => {
        try {
          const [subs, v] = await Promise.all([api.get('/subscriptions'), api.get('/vendors')]);
          setItems(subs.data);
          setVendors(v.data.map((x: any) => ({ id: x.id, name: x.name })));
        } catch (error) {
          console.error('Failed to load subscriptions data:', error);
          // Fallback to mock data on API error
          setItems(mockSubscriptions);
          setVendors(mockVendors);
        }
      })();
    } else {
      // Use mock data when not authenticated
      setItems(mockSubscriptions);
      setVendors(mockVendors);
    }
  }, [user]);

  const filtered = useMemo(() => {
    const q = query.trim().toLowerCase();
    if (!q) return items;
    return items.filter((s) => `${s.toolName} ${s.vendorName ?? ''} ${s.category}`.toLowerCase().includes(q));
  }, [items, query]);

  return (
    <div className="space-y-4">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-lg font-semibold text-slate-900">Subscriptions</h1>
          <p className="text-sm text-slate-600">Track tools, seats, renewal dates, and spend.</p>
        </div>
        <button className="rounded-md bg-slate-900 px-3 py-2 text-sm text-white hover:bg-slate-800" onClick={() => setShowCreate(true)}>
          Add subscription
        </button>
      </div>

      <div className="flex gap-3">
        <input
          className="w-full rounded-md border bg-white px-3 py-2 text-sm"
          placeholder="Search by tool, vendor, category…"
          value={query}
          onChange={(e) => setQuery(e.target.value)}
        />
      </div>

      <div className="rounded-xl border bg-white overflow-auto">
        <table className="w-full text-sm">
          <thead className="text-left text-slate-600">
            <tr className="border-b">
              <th className="px-4 py-3">Tool</th>
              <th className="px-4 py-3">Vendor</th>
              <th className="px-4 py-3">Category</th>
              <th className="px-4 py-3">Status</th>
              <th className="px-4 py-3">Renewal</th>
              <th className="px-4 py-3">Seats</th>
              <th className="px-4 py-3 text-right">Cost</th>
            </tr>
          </thead>
          <tbody>
            {filtered.map((s) => (
              <tr key={s.id} className="border-b hover:bg-slate-50">
                <td className="px-4 py-3 font-medium text-slate-900">
                  <Link to={`/subscriptions/${s.id}`} className="underline">
                    {s.toolName}
                  </Link>
                </td>
                <td className="px-4 py-3">{s.vendorName ?? '—'}</td>
                <td className="px-4 py-3">{s.category}</td>
                <td className="px-4 py-3">
                  <span className={statusBadge(s.status)}>{s.status}</span>
                </td>
                <td className="px-4 py-3">{s.renewalDate ?? '—'}</td>
                <td className="px-4 py-3">
                  {s.seatsUsed}/{s.seatsTotal} ({s.utilizationPercent}%)
                </td>
                <td className="px-4 py-3 text-right">
                  {Number(s.cost).toFixed(2)} {s.currency} / {s.billingCycle}
                </td>
              </tr>
            ))}
            {filtered.length === 0 ? (
              <tr>
                <td className="px-4 py-6 text-slate-600" colSpan={7}>
                  No subscriptions found.
                </td>
              </tr>
            ) : null}
          </tbody>
        </table>
      </div>

      {showCreate ? (
        <CreateSubscriptionModal
          vendors={vendors}
          onClose={() => setShowCreate(false)}
          onCreated={(sub) => {
            setItems((prev) => [sub, ...prev]);
            setShowCreate(false);
          }}
        />
      ) : null}
    </div>
  );
}

function CreateSubscriptionModal({
  vendors,
  onClose,
  onCreated,
}: {
  vendors: { id: number; name: string }[];
  onClose: () => void;
  onCreated: (sub: any) => void;
}) {
  const [toolName, setToolName] = useState('');
  const [vendorId, setVendorId] = useState<number | ''>('');
  const [category, setCategory] = useState('DevOps');
  const [status, setStatus] = useState<'ACTIVE' | 'EXPIRED' | 'CANCELLED'>('ACTIVE');
  const [billingCycle, setBillingCycle] = useState<'MONTHLY' | 'ANNUAL'>('MONTHLY');
  const [cost, setCost] = useState('0');
  const [currency, setCurrency] = useState('USD');
  const [seatsTotal, setSeatsTotal] = useState('10');
  const [seatsUsed, setSeatsUsed] = useState('3');
  const [renewalDate, setRenewalDate] = useState('');
  const [department, setDepartment] = useState('Engineering');
  const [error, setError] = useState<string | null>(null);

  return (
    <div className="fixed inset-0 bg-black/30 flex items-center justify-center p-4">
      <div className="w-full max-w-2xl rounded-xl bg-white border shadow-sm p-5">
        <div className="flex items-center justify-between">
          <div className="font-semibold text-slate-900">Add subscription</div>
          <button className="text-sm text-slate-600 hover:text-slate-900" onClick={onClose}>
            Close
          </button>
        </div>

        {error ? <div className="mt-3 rounded-md bg-red-50 p-3 text-sm text-red-700">{error}</div> : null}

        <div className="mt-4 grid grid-cols-2 gap-3">
          <div>
            <label className="text-sm font-medium text-slate-700">Tool name</label>
            <input className="mt-1 w-full rounded-md border px-3 py-2 text-sm" value={toolName} onChange={(e) => setToolName(e.target.value)} />
          </div>
          <div>
            <label className="text-sm font-medium text-slate-700">Vendor</label>
            <select className="mt-1 w-full rounded-md border px-3 py-2 text-sm" value={vendorId} onChange={(e) => setVendorId(e.target.value ? Number(e.target.value) : '')}>
              <option value="">Unassigned</option>
              {vendors.map((v) => (
                <option key={v.id} value={v.id}>
                  {v.name}
                </option>
              ))}
            </select>
          </div>
          <div>
            <label className="text-sm font-medium text-slate-700">Category</label>
            <input className="mt-1 w-full rounded-md border px-3 py-2 text-sm" value={category} onChange={(e) => setCategory(e.target.value)} />
          </div>
          <div>
            <label className="text-sm font-medium text-slate-700">Status</label>
            <select className="mt-1 w-full rounded-md border px-3 py-2 text-sm" value={status} onChange={(e) => setStatus(e.target.value as any)}>
              <option value="ACTIVE">ACTIVE</option>
              <option value="EXPIRED">EXPIRED</option>
              <option value="CANCELLED">CANCELLED</option>
            </select>
          </div>
          <div>
            <label className="text-sm font-medium text-slate-700">Billing cycle</label>
            <select className="mt-1 w-full rounded-md border px-3 py-2 text-sm" value={billingCycle} onChange={(e) => setBillingCycle(e.target.value as any)}>
              <option value="MONTHLY">MONTHLY</option>
              <option value="ANNUAL">ANNUAL</option>
            </select>
          </div>
          <div className="grid grid-cols-2 gap-3">
            <div>
              <label className="text-sm font-medium text-slate-700">Cost</label>
              <input className="mt-1 w-full rounded-md border px-3 py-2 text-sm" value={cost} onChange={(e) => setCost(e.target.value)} />
            </div>
            <div>
              <label className="text-sm font-medium text-slate-700">Currency</label>
              <input className="mt-1 w-full rounded-md border px-3 py-2 text-sm" value={currency} onChange={(e) => setCurrency(e.target.value)} />
            </div>
          </div>
          <div className="grid grid-cols-2 gap-3">
            <div>
              <label className="text-sm font-medium text-slate-700">Seats total</label>
              <input className="mt-1 w-full rounded-md border px-3 py-2 text-sm" value={seatsTotal} onChange={(e) => setSeatsTotal(e.target.value)} />
            </div>
            <div>
              <label className="text-sm font-medium text-slate-700">Seats used</label>
              <input className="mt-1 w-full rounded-md border px-3 py-2 text-sm" value={seatsUsed} onChange={(e) => setSeatsUsed(e.target.value)} />
            </div>
          </div>
          <div>
            <label className="text-sm font-medium text-slate-700">Renewal date</label>
            <input className="mt-1 w-full rounded-md border px-3 py-2 text-sm" value={renewalDate} onChange={(e) => setRenewalDate(e.target.value)} placeholder="YYYY-MM-DD" />
          </div>
          <div>
            <label className="text-sm font-medium text-slate-700">Department</label>
            <input className="mt-1 w-full rounded-md border px-3 py-2 text-sm" value={department} onChange={(e) => setDepartment(e.target.value)} />
          </div>
        </div>

        <div className="mt-5 flex justify-end gap-2">
          <button className="rounded-md border px-3 py-2 text-sm" onClick={onClose}>
            Cancel
          </button>
          <button
            className="rounded-md bg-slate-900 px-3 py-2 text-sm text-white hover:bg-slate-800"
            onClick={async () => {
              setError(null);
              try {
                const res = await api.post('/subscriptions', {
                  toolName,
                  vendorId: vendorId === '' ? null : vendorId,
                  category,
                  status,
                  billingCycle,
                  cost: Number(cost),
                  currency,
                  seatsTotal: Number(seatsTotal),
                  seatsUsed: Number(seatsUsed),
                  startDate: null,
                  renewalDate: renewalDate ? renewalDate : null,
                  notes: null,
                  department,
                });
                onCreated(res.data);
              } catch (err: any) {
                setError(err?.response?.data?.message ?? 'Failed to create subscription');
              }
            }}
          >
            Create
          </button>
        </div>
      </div>
    </div>
  );
}

