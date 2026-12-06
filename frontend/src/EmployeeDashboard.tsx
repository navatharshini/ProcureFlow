import { useEffect, useState, type FormEvent } from 'react'
import { api, type PurchaseRequest } from './api'

export function EmployeeDashboard() {
  const [requests, setRequests] = useState<PurchaseRequest[]>([])
  const [title, setTitle] = useState('')
  const [amount, setAmount] = useState('')
  const [error, setError] = useState<string | null>(null)

  async function load() {
    try {
      setRequests(await api.myRequests())
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Could not load requests')
    }
  }

  useEffect(() => {
    load()
  }, [])

  async function handleCreate(event: FormEvent) {
    event.preventDefault()
    setError(null)
    try {
      await api.createRequest(title, Number(amount))
      setTitle('')
      setAmount('')
      await load()
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Could not create request')
    }
  }

  async function handleSubmit(id: number) {
    setError(null)
    try {
      await api.submitRequest(id)
      await load()
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Could not submit request')
    }
  }

  return (
    <section className="space-y-6">
      <div className="rounded-lg bg-white p-6 shadow">
        <h2 className="mb-4 text-lg font-semibold">New purchase request</h2>
        <form onSubmit={handleCreate} className="flex flex-wrap gap-3">
          <input
            placeholder="Title"
            value={title}
            onChange={e => setTitle(e.target.value)}
            required
            maxLength={200}
            className="flex-1 rounded-md border border-slate-300 px-3 py-2"
          />
          <input
            placeholder="Amount"
            type="number"
            step="0.01"
            min="0.01"
            value={amount}
            onChange={e => setAmount(e.target.value)}
            required
            className="w-40 rounded-md border border-slate-300 px-3 py-2"
          />
          <button
            type="submit"
            className="rounded-md bg-blue-600 px-4 py-2 font-medium text-white hover:bg-blue-700"
          >
            Save draft
          </button>
        </form>
      </div>

      {error && <p className="text-sm text-red-600">{error}</p>}

      <div className="rounded-lg bg-white p-6 shadow">
        <h2 className="mb-4 text-lg font-semibold">My requests</h2>
        <table className="w-full border-collapse text-left text-sm">
          <thead>
            <tr className="border-b border-slate-200 text-slate-500">
              <th className="py-2">Title</th>
              <th className="py-2">Amount</th>
              <th className="py-2">Status</th>
              <th className="py-2"></th>
            </tr>
          </thead>
          <tbody>
            {requests.map(r => (
              <tr key={r.id} className="border-b border-slate-100">
                <td className="py-2">{r.title}</td>
                <td className="py-2">{r.amount.toFixed(2)}</td>
                <td className="py-2">{r.status}</td>
                <td className="py-2 text-right">
                  {r.status === 'DRAFT' && (
                    <button
                      onClick={() => handleSubmit(r.id)}
                      className="rounded-md border border-slate-300 px-3 py-1 hover:bg-slate-50"
                    >
                      Submit
                    </button>
                  )}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </section>
  )
}