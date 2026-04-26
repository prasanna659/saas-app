import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../lib/AuthContext';

export default function Register() {
  const { register } = useAuth();
  const nav = useNavigate();
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(false);

  const [orgName, setOrgName] = useState('Acme Inc');
  const [orgDomain, setOrgDomain] = useState('acme.com');
  const [orgPlan, setOrgPlan] = useState('PRO');
  const [name, setName] = useState('Admin');
  const [email, setEmail] = useState('admin@acme.com');
  const [password, setPassword] = useState('Admin123!');

  return (
    <div className="min-h-screen flex items-center justify-center bg-slate-50 p-4">
      <div className="w-full max-w-lg rounded-xl border bg-white p-6 shadow-sm">
        <h1 className="text-xl font-semibold text-slate-900">Register</h1>
        <p className="mt-1 text-sm text-slate-600">Create your organization and admin user.</p>

        {error ? <div className="mt-4 rounded-md bg-red-50 p-3 text-sm text-red-700">{error}</div> : null}

        <form
          className="mt-5 grid grid-cols-1 gap-3"
          onSubmit={async (e) => {
            e.preventDefault();
            setError(null);
            setLoading(true);
            try {
              await register({ orgName, orgDomain, orgPlan, name, email, password });
              nav('/');
            } catch (err: any) {
              setError(err?.response?.data?.message ?? 'Registration failed');
            } finally {
              setLoading(false);
            }
          }}
        >
          <div className="grid grid-cols-2 gap-3">
            <div>
              <label className="text-sm font-medium text-slate-700">Org name</label>
              <input className="mt-1 w-full rounded-md border px-3 py-2" value={orgName} onChange={(e) => setOrgName(e.target.value)} />
            </div>
            <div>
              <label className="text-sm font-medium text-slate-700">Org domain</label>
              <input className="mt-1 w-full rounded-md border px-3 py-2" value={orgDomain} onChange={(e) => setOrgDomain(e.target.value)} />
            </div>
          </div>
          <div>
            <label className="text-sm font-medium text-slate-700">Plan</label>
            <input className="mt-1 w-full rounded-md border px-3 py-2" value={orgPlan} onChange={(e) => setOrgPlan(e.target.value)} />
          </div>
          <div className="grid grid-cols-2 gap-3">
            <div>
              <label className="text-sm font-medium text-slate-700">Your name</label>
              <input className="mt-1 w-full rounded-md border px-3 py-2" value={name} onChange={(e) => setName(e.target.value)} />
            </div>
            <div>
              <label className="text-sm font-medium text-slate-700">Admin email</label>
              <input className="mt-1 w-full rounded-md border px-3 py-2" value={email} onChange={(e) => setEmail(e.target.value)} />
            </div>
          </div>
          <div>
            <label className="text-sm font-medium text-slate-700">Password</label>
            <input className="mt-1 w-full rounded-md border px-3 py-2" value={password} onChange={(e) => setPassword(e.target.value)} type="password" />
          </div>
          <button className="mt-2 w-full rounded-md bg-slate-900 py-2 text-white hover:bg-slate-800 disabled:opacity-50" disabled={loading}>
            {loading ? 'Creating…' : 'Create account'}
          </button>
        </form>

        <div className="mt-4 text-sm text-slate-600">
          Already have an account?{' '}
          <Link to="/login" className="font-medium text-slate-900 underline">
            Login
          </Link>
        </div>
      </div>
    </div>
  );
}

