import { useState } from 'react'
import { LoginPage } from './LoginPage'
import { EmployeeDashboard } from './EmployeeDashboard'
import { ManagerDashboard } from './ManagerDashboard'
import { AdminDashboard } from './AdminDashboard'
import { clearSession, loadSession, type Session } from './api'

export default function App() {
  const [session, setSession] = useState<Session | null>(() => loadSession())

  function handleLogout() {
    clearSession()
    setSession(null)
  }

  if (!session) {
    return <LoginPage onLogin={setSession} />
  }

  return (
    <div className="min-h-screen bg-slate-100 text-slate-800">
      <header className="flex items-center justify-between border-b border-slate-200 bg-white px-6 py-3">
        <span className="font-medium">
          {session.fullName} ({session.role})
        </span>
        <button
          onClick={handleLogout}
          className="rounded-md border border-slate-300 px-3 py-1.5 text-sm hover:bg-slate-50"
        >
          Log out
        </button>
      </header>
      <main className="p-6">
        {session.role === 'EMPLOYEE' && <EmployeeDashboard />}
        {session.role === 'MANAGER' && <ManagerDashboard />}
        {session.role === 'ADMIN' && <AdminDashboard />}
        {session.role === 'PROCUREMENT_OFFICER' && (
          <p className="text-slate-600">The procurement screen comes later.</p>
        )}
      </main>
    </div>
  )
}