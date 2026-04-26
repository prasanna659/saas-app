import { useEffect, useState } from 'react';
import { api } from '../lib/api';
import { useAuth } from '../lib/AuthContext';

export default function Users() {
  const { user } = useAuth();
  const [items, setItems] = useState<any[]>([]);
  const [name, setName] = useState('Viewer User');
  const [email, setEmail] = useState('viewer@acme.com');
  const [role, setRole] = useState<'ADMIN' | 'MANAGER' | 'VIEWER'>('VIEWER');

  useEffect(() => {
    (async () => {
      if (user?.role !== 'ADMIN') return;
      const res = await api.get('/users');
      setItems(res.data);
    })();
  }, [user]);

  if (user?.role !== 'ADMIN') {
    return <div className="text-sm text-slate-600">Admin only.</div>;
  }

  return (
    <div className="space-y-4">
      <div>
        <h1 className="text-lg font-semibold text-slate-900">Users</h1>
        <p className="text-sm text-slate-600">Invite users by email and assign roles.</p>
      </div>

      <div className="rounded-xl border bg-white p-4">
        <div className="font-semibold text-slate-900">Invite user</div>
        <div className="mt-3 grid grid-cols-3 gap-3">
          <input className="rounded-md border px-3 py-2 text-sm" value={name} onChange={(e) => setName(e.target.value)} placeholder="Name" />
          <input className="rounded-md border px-3 py-2 text-sm" value={email} onChange={(e) => setEmail(e.target.value)} placeholder="Email" />
          <select className="rounded-md border px-3 py-2 text-sm" value={role} onChange={(e) => setRole(e.target.value as any)}>
            <option value="ADMIN">ADMIN</option>
            <option value="MANAGER">MANAGER</option>
            <option value="VIEWER">VIEWER</option>
          </select>
        </div>
        <div className="mt-3">
          <button
            className="rounded-md bg-slate-900 px-3 py-2 text-sm text-white hover:bg-slate-800"
            onClick={async () => {
              const res = await api.post('/users/invite', { name, email, role });
              setItems((p) => [res.data, ...p]);
            }}
          >
            Send invite
          </button>
        </div>
      </div>

      <div className="rounded-xl border bg-white overflow-auto">
        <table className="w-full text-sm">
          <thead className="text-left text-slate-600">
            <tr className="border-b">
              <th className="px-4 py-3">Name</th>
              <th className="px-4 py-3">Email</th>
              <th className="px-4 py-3">Role</th>
            </tr>
          </thead>
          <tbody>
            {items.map((u) => (
              <tr key={u.id} className="border-b">
                <td className="px-4 py-3 font-medium text-slate-900">{u.name}</td>
                <td className="px-4 py-3">{u.email}</td>
                <td className="px-4 py-3">{u.role}</td>
              </tr>
            ))}
            {items.length === 0 ? (
              <tr>
                <td className="px-4 py-6 text-slate-600" colSpan={3}>
                  No users yet.
                </td>
              </tr>
            ) : null}
          </tbody>
        </table>
      </div>
    </div>
  );
}

