import { useEffect, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { api } from '../lib/api';

export default function SubscriptionDetail() {
  const { id } = useParams();
  const nav = useNavigate();
  const [sub, setSub] = useState<any | null>(null);
  const [ai, setAi] = useState<any[]>([]);

  useEffect(() => {
    (async () => {
      const s = await api.get(`/subscriptions/${id}`);
      setSub(s.data);
      const sug = await api.get(`/ai/subscriptions/${id}/suggestions`);
      setAi(sug.data);
    })();
  }, [id]);

  if (!sub) return <div className="text-sm text-slate-600">Loading…</div>;

  return (
    <div className="space-y-4">
      <div className="flex items-center justify-between">
        <div>
          <div className="text-sm text-slate-600">
            <Link to="/subscriptions" className="underline">
              Subscriptions
            </Link>{' '}
            / {sub.toolName}
          </div>
          <h1 className="text-lg font-semibold text-slate-900">{sub.toolName}</h1>
        </div>
        <div className="flex gap-2">
          <button
            className="rounded-md border px-3 py-2 text-sm"
            onClick={async () => {
              await api.patch(`/subscriptions/${sub.id}/status`, { status: sub.status === 'ACTIVE' ? 'CANCELLED' : 'ACTIVE' });
              const s = await api.get(`/subscriptions/${id}`);
              setSub(s.data);
            }}
          >
            Toggle status
          </button>
          <button
            className="rounded-md bg-red-600 px-3 py-2 text-sm text-white hover:bg-red-700"
            onClick={async () => {
              await api.delete(`/subscriptions/${sub.id}`);
              nav('/subscriptions');
            }}
          >
            Delete
          </button>
        </div>
      </div>

      <div className="grid grid-cols-3 gap-4">
        <div className="col-span-2 rounded-xl border bg-white p-4">
          <div className="font-semibold text-slate-900">Details</div>
          <dl className="mt-3 grid grid-cols-2 gap-3 text-sm">
            <div>
              <dt className="text-slate-600">Vendor</dt>
              <dd className="font-medium text-slate-900">{sub.vendorName ?? '—'}</dd>
            </div>
            <div>
              <dt className="text-slate-600">Category</dt>
              <dd className="font-medium text-slate-900">{sub.category}</dd>
            </div>
            <div>
              <dt className="text-slate-600">Renewal</dt>
              <dd className="font-medium text-slate-900">{sub.renewalDate ?? '—'}</dd>
            </div>
            <div>
              <dt className="text-slate-600">Department</dt>
              <dd className="font-medium text-slate-900">{sub.department ?? '—'}</dd>
            </div>
            <div>
              <dt className="text-slate-600">Seats</dt>
              <dd className="font-medium text-slate-900">
                {sub.seatsUsed}/{sub.seatsTotal} ({sub.utilizationPercent}%)
              </dd>
            </div>
            <div>
              <dt className="text-slate-600">Cost</dt>
              <dd className="font-medium text-slate-900">
                {Number(sub.cost).toFixed(2)} {sub.currency} / {sub.billingCycle}
              </dd>
            </div>
          </dl>
        </div>

        <div className="rounded-xl border bg-white p-4">
          <div className="font-semibold text-slate-900">ROI score</div>
          <div className="mt-2 text-4xl font-semibold text-slate-900">{sub.utilizationPercent}%</div>
          <div className="mt-1 text-sm text-slate-600">Utilization = seats_used / seats_total</div>
        </div>
      </div>

      <div className="rounded-xl border bg-white p-4">
        <div className="font-semibold text-slate-900">AI suggestions</div>
        <div className="mt-3 space-y-2">
          {ai.length === 0 ? <div className="text-sm text-slate-600">No suggestions yet.</div> : null}
          {ai.map((s) => (
            <div key={s.id} className="rounded-md bg-slate-50 p-3 text-sm">
              <div className="font-medium text-slate-900">{s.suggestionType}</div>
              <div className="mt-1 text-slate-700">{s.message}</div>
            </div>
          ))}
        </div>
      </div>

      <div className="rounded-xl border bg-white p-4">
        <div className="font-semibold text-slate-900">Spend history</div>
        <div className="mt-2 text-sm text-slate-600">
          Spend history UI is wired for the data model; add entries to `spend_history` in `schema.sql` to see it reflected in analytics.
        </div>
      </div>
    </div>
  );
}

