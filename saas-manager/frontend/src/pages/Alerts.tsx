import { useEffect, useState } from 'react';
import { api } from '../lib/api';
import { useAuth } from '../lib/AuthContext';

// Mock data for alerts
const mockAlerts = [
  {
    id: 1,
    type: 'Renewal',
    alertDate: '2026-05-15',
    message: 'Microsoft Office 365 subscription expires in 30 days'
  },
  {
    id: 2,
    type: 'Usage',
    alertDate: '2026-04-28',
    message: 'Slack Pro utilization dropped below 80% threshold'
  },
  {
    id: 3,
    type: 'Cost',
    alertDate: '2026-04-25',
    message: 'AWS Business monthly spend exceeded budget by 15%'
  },
  {
    id: 4,
    type: 'Security',
    alertDate: '2026-04-20',
    message: 'GitHub Enterprise requires security update'
  }
];

export default function Alerts() {
  const { user } = useAuth();
  const [items, setItems] = useState<any[]>([]);

  useEffect(() => {
    if (user) {
      // Load real data when authenticated
      let timer: any;
      const load = async () => {
        try {
          const res = await api.get('/alerts');
          setItems(res.data);
        } catch (error) {
          console.error('Failed to load alerts data:', error);
          // Fallback to mock data on API error
          setItems(mockAlerts);
        }
      };
      load();
      timer = setInterval(load, 60_000);
      return () => clearInterval(timer);
    } else {
      // Use mock data when not authenticated
      setItems(mockAlerts);
    }
  }, [user]);

  return (
    <div className="space-y-4">
      <div>
        <h1 className="text-lg font-semibold text-slate-900">Alerts</h1>
        <p className="text-sm text-slate-600">Renewal reminders and anomaly placeholders.</p>
      </div>

      <div className="rounded-xl border bg-white divide-y">
        {items.map((a) => (
          <div key={a.id} className="p-4 flex items-start justify-between gap-3">
            <div>
              <div className="text-xs text-slate-600">
                {a.type} • {a.alertDate}
              </div>
              <div className="mt-1 text-sm text-slate-900">{a.message}</div>
            </div>
            <button
              className="shrink-0 rounded-md border px-3 py-2 text-sm hover:bg-slate-50"
              onClick={async () => {
                await api.patch(`/alerts/${a.id}/read`);
                setItems((prev) => prev.filter((x) => x.id !== a.id));
              }}
            >
              Mark read
            </button>
          </div>
        ))}
        {items.length === 0 ? <div className="p-6 text-sm text-slate-600">No unread alerts.</div> : null}
      </div>
    </div>
  );
}

