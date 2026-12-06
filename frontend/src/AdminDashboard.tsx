import { useEffect, useState, type FormEvent } from 'react'
import { api, type ManagedUser, type Role } from './api'

const ROLES: Role[] = ['EMPLOYEE', 'MANAGER', 'PROCUREMENT_OFFICER', 'ADMIN']

function errorText(err: unknown, fallback: string) {
  return err instanceof Error ? err.message : fallback
}

export function AdminDashboard() {
  const [users, setUsers] = useState<ManagedUser[]>([])
  const [fullName, setFullName] = useState('')
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [role, setRole] = useState<Role>('EMPLOYEE')
  const [managerId, setManagerId] = useState('')
  const [error, setError] = useState<string | null>(null)
  const [message, setMessage] = useState<string | null>(null)

  const managers = users.filter(u => u.role === 'MANAGER')

  async function load() {
    try {
      setUsers(await api.listUsers())
    } catch (err) {
      setError(errorText(err, 'Could not load users'))
    }
  }

  useEffect(() => {
    load()
  }, [])

  async function handleCreate(event: FormEvent) {
    event.preventDefault()
    setError(null)
    setMessage(null)
    try {
      const created = await api.createUser({
        fullName,
        email,
        password,
        role,
        managerId: role === 'EMPLOYEE' && managerId ? Number(managerId) : null,
      })
      setMessage(`Created ${created.fullName}`)
      setFullName('')
      setEmail('')
      setPassword('')
      setManagerId('')
      await load()
    } catch (err) {
      setError(errorText(err, 'Could not create user'))
    }
  }

  return (
    <section className="space-y-6">
      <div className="rounded-lg bg-white p-6 shadow">
        <h2 className="mb-4 text-lg font-semibold">Create user</h2>
        <form onSubmit={handleCreate} className="grid gap-3 md:grid-cols-2">
          <input
            placeholder="Full name"
            value={fullName}
            onChange={e => setFullName(e.target.value)}
            required
            maxLength={100}
            className="rounded-md border border-slate-300 px-3 py-2"
          />
          <input
            placeholder="Email"
            type="email"
            autoComplete="off"
            value={email}
            onChange={e => setEmail(e.target.value)}
            required
            className="rounded-md border border-slate-300 px-3 py-2"
          />
          <input
            placeholder="Initial password (at least 8 characters)"
            type="password"
            autoComplete="new-password"
            value={password}
            onChange={e => setPassword(e.target.value)}
            required
            minLength={8}
            className="rounded-md border border-slate-300 px-3 py-2"
          />
          <select
            value={role}
            onChange={e => setRole(e.target.value as Role)}
            className="rounded-md border border-slate-300 px-3 py-2"
          >
            {ROLES.map(r => (
              <option key={r} value={r}>{r}</option>
            ))}
          </select>

          {role === 'EMPLOYEE' && (
            <select
              value={managerId}
              onChange={e => setManagerId(e.target.value)}
              required
              className="rounded-md border border-slate-300 px-3 py-2 md:col-span-2"
            >
              <option value="">Choose the manager</option>
              {managers.map(m => (
                <option key={m.id} value={m.id}>{m.fullName} ({m.email})</option>
              ))}
            </select>
          )}

          <button
            type="submit"
            className="rounded-md bg-blue-600 px-4 py-2 font-medium text-white hover:bg-blue-700 md:col-span-2"
          >
            Create user
          </button>
        </form>

        {error && <p className="mt-3 text-sm text-red-600">{error}</p>}
        {message && <p className="mt-3 text-sm text-green-700">{message}</p>}
      </div>

      <div className="rounded-lg bg-white p-6 shadow">
        <h2 className="mb-4 text-lg font-semibold">All users</h2>
        <table className="w-full border-collapse text-left text-sm">
          <thead>
            <tr className="border-b border-slate-200 text-slate-500">
              <th className="py-2">Name</th>
              <th className="py-2">Email</th>
              <th className="py-2">Role</th>
              <th className="py-2">Manager</th>
            </tr>
          </thead>
          <tbody>
            {users.map(u => (
              <tr key={u.id} className="border-b border-slate-100">
                <td className="py-2">{u.fullName}</td>
                <td className="py-2">{u.email}</td>
                <td className="py-2">{u.role}</td>
                <td className="py-2">{u.managerName ?? '-'}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </section>
  )
}