export default function ShadowIt() {
  return (
    <div className="space-y-4">
      <div>
        <h1 className="text-lg font-semibold text-slate-900">Shadow IT detection</h1>
        <p className="text-sm text-slate-600">
          Shadow IT is software used without official approval. Detecting it typically requires SSO / IdP integration (Okta, Azure AD, Google
          Workspace).
        </p>
      </div>

      <div className="rounded-xl border bg-white p-5">
        <div className="font-semibold text-slate-900">Connect SSO (placeholder)</div>
        <p className="mt-2 text-sm text-slate-600">
          This demo includes the UI + architecture placeholder. A production implementation would ingest login/app-usage events and flag tools not in
          the approved catalog.
        </p>
        <button className="mt-4 rounded-md bg-slate-900 px-3 py-2 text-sm text-white hover:bg-slate-800">Connect SSO</button>
      </div>
    </div>
  );
}

