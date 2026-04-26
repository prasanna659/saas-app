import { Link, NavLink, Outlet } from 'react-router-dom';
import { useAuth } from '../lib/AuthContext';

const navLinkClass = ({ isActive }: { isActive: boolean }) =>
  `px-3 py-2 rounded-md text-sm font-medium ${isActive ? 'bg-slate-900 text-white' : 'text-slate-700 hover:bg-slate-200'}`;

export default function Layout() {
  const { user, logout } = useAuth();
  return (
    <div className="min-h-screen">
      <header className="border-b bg-white">
        <div className="mx-auto max-w-7xl px-4 py-3 flex items-center justify-between">
          <Link to="/" className="font-semibold text-slate-900">
            SaaS Manager
          </Link>
          <nav className="flex gap-1">
            <NavLink to="/" className={navLinkClass} end>
              Dashboard
            </NavLink>
            <NavLink to="/subscriptions" className={navLinkClass}>
              Subscriptions
            </NavLink>
            <NavLink to="/vendors" className={navLinkClass}>
              Vendors
            </NavLink>
            <NavLink to="/analytics" className={navLinkClass}>
              Analytics
            </NavLink>
            <NavLink to="/alerts" className={navLinkClass}>
              Alerts
            </NavLink>
            <NavLink to="/ai-assistant" className={navLinkClass}>
              AI Assistant
            </NavLink>
            {user?.role === 'ADMIN' ? (
              <>
                <NavLink to="/users" className={navLinkClass}>
                  Users
                </NavLink>
                <NavLink to="/audit-logs" className={navLinkClass}>
                  Audit Logs
                </NavLink>
              </>
            ) : null}
            <NavLink to="/settings" className={navLinkClass}>
              Settings
            </NavLink>
            <NavLink to="/shadow-it" className={navLinkClass}>
              Shadow IT
            </NavLink>
          </nav>
          <div className="flex items-center gap-3">
            {user ? (
              <>
                <div className="text-sm text-slate-600">{user.name} ({user.role})</div>
                <button
                  className="px-3 py-2 rounded-md bg-slate-100 hover:bg-slate-200 text-sm"
                  onClick={() => logout()}
                >
                  Logout
                </button>
              </>
            ) : (
              <Link
                to="/login"
                className="px-3 py-2 rounded-md bg-slate-100 hover:bg-slate-200 text-sm"
              >
                Login
              </Link>
            )}
          </div>
        </div>
      </header>
      <main className="mx-auto max-w-7xl px-4 py-6">
        <Outlet />
      </main>
    </div>
  );
}

