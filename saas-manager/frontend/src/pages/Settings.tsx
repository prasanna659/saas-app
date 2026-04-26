import { useState } from 'react';

export default function Settings() {
  const [currency, setCurrency] = useState('USD');
  const [emailNotifs, setEmailNotifs] = useState(true);

  return (
    <div className="space-y-4">
      <div>
        <h1 className="text-lg font-semibold text-slate-900">Settings</h1>
        <p className="text-sm text-slate-600">Org profile, base currency, and notification preferences.</p>
      </div>

      <div className="rounded-xl border bg-white p-4 space-y-4">
        <div>
          <div className="font-semibold text-slate-900">Base currency</div>
          <div className="mt-2 flex items-center gap-3">
            <select className="rounded-md border px-3 py-2 text-sm" value={currency} onChange={(e) => setCurrency(e.target.value)}>
              {['USD', 'EUR', 'GBP', 'NGN', 'CAD'].map((c) => (
                <option key={c} value={c}>
                  {c}
                </option>
              ))}
            </select>
            <div className="text-sm text-slate-600">Live FX conversion is wired as a placeholder for scheduled FX rates.</div>
          </div>
        </div>

        <div>
          <div className="font-semibold text-slate-900">Notifications</div>
          <label className="mt-2 flex items-center gap-2 text-sm">
            <input type="checkbox" checked={emailNotifs} onChange={(e) => setEmailNotifs(e.target.checked)} />
            Email renewal reminders
          </label>
        </div>

        <div>
          <div className="font-semibold text-slate-900">API key management</div>
          <div className="mt-2 text-sm text-slate-600">Placeholder. Store secrets in `.env` (server-side) and rotate keys as needed.</div>
        </div>
      </div>
    </div>
  );
}

