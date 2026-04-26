import { useEffect, useState } from 'react';
import { api } from '../lib/api';
import { useAuth } from '../lib/AuthContext';

export default function AuditLogs() {
  const { user } = useAuth();
  const [page, setPage] = useState<any | null>(null);
  const [p, setP] = useState(0);

  useEffect(() => {
    (async () => {
      if (user?.role !== 'ADMIN') return;
      const res = await api.get(`/audit-logs?page=${p}&size=20`);
      setPage(res.data);
    })();
  }, [p, user]);

  if (user?.role !== 'ADMIN') return <div className="text-sm text-slate-600">Admin only.</div>;
  if (!page) return <div className="text-sm text-slate-600">Loading…</div>;

  return (
    <div className="space-y-4">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-lg font-semibold text-slate-900">Audit logs</h1>
          <p className="text-sm text-slate-600">Compliance-ready audit trail for CRUD actions.</p>
        </div>
        <div className="flex gap-2">
          <button className="rounded-md border px-3 py-2 text-sm hover:bg-slate-50 disabled:opacity-50" disabled={p === 0} onClick={() => setP((x) => Math.max(0, x - 1))}>
            Prev
          </button>
          <button
            className="rounded-md border px-3 py-2 text-sm hover:bg-slate-50 disabled:opacity-50"
            disabled={page.last}
            onClick={() => setP((x) => x + 1)}
          >
            Next
          </button>
        </div>
      </div>

      <div className="rounded-xl border bg-white overflow-auto">
        <table className="w-full text-sm">
          <thead className="text-left text-slate-600">
            <tr className="border-b">
              <th className="px-4 py-3">Timestamp</th>
              <th className="px-4 py-3">User</th>
              <th className="px-4 py-3">Action</th>
              <th className="px-4 py-3">Entity</th>
              <th className="px-4 py-3">Entity ID</th>
            </tr>
          </thead>
          <tbody>
            {page.content.map((a: any) => (
              <tr key={a.id} className="border-b">
                <td className="px-4 py-3">{a.timestamp}</td>
                <td className="px-4 py-3">{a.user?.email ?? '—'}</td>
                <td className="px-4 py-3">{a.action}</td>
                <td className="px-4 py-3">{a.entityType}</td>
                <td className="px-4 py-3">{a.entityId ?? '—'}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}

