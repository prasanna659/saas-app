import { useEffect, useState } from 'react';
import { api } from '../lib/api';
import { useAuth } from '../lib/AuthContext';

// Mock data for vendors
const mockVendors = [
  {
    id: 1,
    name: 'Microsoft',
    website: 'https://microsoft.com',
    supportEmail: 'support@microsoft.com',
    contractEndDate: '2026-12-31'
  },
  {
    id: 2,
    name: 'Slack',
    website: 'https://slack.com',
    supportEmail: 'support@slack.com',
    contractEndDate: '2026-08-15'
  },
  {
    id: 3,
    name: 'GitHub',
    website: 'https://github.com',
    supportEmail: 'support@github.com',
    contractEndDate: '2026-09-30'
  },
  {
    id: 4,
    name: 'Zoom',
    website: 'https://zoom.us',
    supportEmail: 'support@zoom.us',
    contractEndDate: '2026-11-20'
  },
  {
    id: 5,
    name: 'Amazon Web Services',
    website: 'https://aws.amazon.com',
    supportEmail: 'support@aws.amazon.com',
    contractEndDate: '2026-10-15'
  }
];

export default function Vendors() {
  const { user } = useAuth();
  const [items, setItems] = useState<any[]>([]);
  const [show, setShow] = useState(false);

  useEffect(() => {
    if (user) {
      // Load real data when authenticated
      (async () => {
        try {
          const res = await api.get('/vendors');
          setItems(res.data);
        } catch (error) {
          console.error('Failed to load vendors data:', error);
          // Fallback to mock data on API error
          setItems(mockVendors);
        }
      })();
    } else {
      // Use mock data when not authenticated
      setItems(mockVendors);
    }
  }, [user]);

  return (
    <div className="space-y-4">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-lg font-semibold text-slate-900">Vendors</h1>
          <p className="text-sm text-slate-600">Manage vendor profiles and contract metadata.</p>
        </div>
        <button className="rounded-md bg-slate-900 px-3 py-2 text-sm text-white hover:bg-slate-800" onClick={() => setShow(true)}>
          Add vendor
        </button>
      </div>

      <div className="grid grid-cols-3 gap-4">
        {items.map((v) => (
          <div key={v.id} className="rounded-xl border bg-white p-4">
            <div className="font-semibold text-slate-900">{v.name}</div>
            <div className="mt-1 text-sm text-slate-600">{v.website ?? '—'}</div>
            <div className="mt-3 text-sm">
              <div className="text-slate-600">Support</div>
              <div className="font-medium text-slate-900">{v.supportEmail ?? '—'}</div>
            </div>
            <div className="mt-3 text-sm">
              <div className="text-slate-600">Contract end</div>
              <div className="font-medium text-slate-900">{v.contractEndDate ?? '—'}</div>
            </div>
          </div>
        ))}
        {items.length === 0 ? <div className="text-sm text-slate-600">No vendors yet.</div> : null}
      </div>

      {show ? (
        <VendorModal
          onClose={() => setShow(false)}
          onCreated={(v) => {
            setItems((prev) => [v, ...prev]);
            setShow(false);
          }}
        />
      ) : null}
    </div>
  );
}

function VendorModal({ onClose, onCreated }: { onClose: () => void; onCreated: (v: any) => void }) {
  const [name, setName] = useState('');
  const [website, setWebsite] = useState('');
  const [supportEmail, setSupportEmail] = useState('');
  const [contractUrl, setContractUrl] = useState('');
  const [contractEndDate, setContractEndDate] = useState('');
  const [error, setError] = useState<string | null>(null);

  return (
    <div className="fixed inset-0 bg-black/30 flex items-center justify-center p-4">
      <div className="w-full max-w-xl rounded-xl bg-white border shadow-sm p-5">
        <div className="flex items-center justify-between">
          <div className="font-semibold text-slate-900">Add vendor</div>
          <button className="text-sm text-slate-600 hover:text-slate-900" onClick={onClose}>
            Close
          </button>
        </div>

        {error ? <div className="mt-3 rounded-md bg-red-50 p-3 text-sm text-red-700">{error}</div> : null}

        <div className="mt-4 grid grid-cols-2 gap-3">
          <div>
            <label className="text-sm font-medium text-slate-700">Name</label>
            <input className="mt-1 w-full rounded-md border px-3 py-2 text-sm" value={name} onChange={(e) => setName(e.target.value)} />
          </div>
          <div>
            <label className="text-sm font-medium text-slate-700">Website</label>
            <input className="mt-1 w-full rounded-md border px-3 py-2 text-sm" value={website} onChange={(e) => setWebsite(e.target.value)} />
          </div>
          <div>
            <label className="text-sm font-medium text-slate-700">Support email</label>
            <input className="mt-1 w-full rounded-md border px-3 py-2 text-sm" value={supportEmail} onChange={(e) => setSupportEmail(e.target.value)} />
          </div>
          <div>
            <label className="text-sm font-medium text-slate-700">Contract URL</label>
            <input className="mt-1 w-full rounded-md border px-3 py-2 text-sm" value={contractUrl} onChange={(e) => setContractUrl(e.target.value)} />
          </div>
          <div>
            <label className="text-sm font-medium text-slate-700">Contract end date</label>
            <input className="mt-1 w-full rounded-md border px-3 py-2 text-sm" value={contractEndDate} onChange={(e) => setContractEndDate(e.target.value)} placeholder="YYYY-MM-DD" />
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
                const res = await api.post('/vendors', {
                  name,
                  website: website || null,
                  supportEmail: supportEmail || null,
                  contractUrl: contractUrl || null,
                  slaDetails: null,
                  contractEndDate: contractEndDate || null,
                });
                onCreated(res.data);
              } catch (err: any) {
                setError(err?.response?.data?.message ?? 'Failed to create vendor');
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

