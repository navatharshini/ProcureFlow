import { useEffect, useState } from 'react'
import { api, type PurchaseRequest } from './api'

export function ManagerDashboard() {
  const [requests, setRequests] = useState<PurchaseRequest[]>([])
  const [error, setError] = useState<string | null>(null)

  async function load() {
    try {
      setRequests(await api.submittedRequests())
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Could not load requests')
    }
  }

  useEffect(() => {
    load()
  }, [])

  async function decide(id: number, action: 'approve' | 'reject') {
    setError(null)
    try {
      if (action === 'approve') {
        await api.approveRequest(id)
      } else {
        await api.rejectRequest(id)
      }
      await load()
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Could not update request')
    }
  }

  return (
    <section className="rounded-lg bg-white p-6 shadow">
      <h2 className="mb-4 text-lg font-semibold">Waiting for your decision</h2>

      {error && <p className="mb-3 text-sm text-red-600">{error}</p>}

      {requests.length === 0 ? (
        <p className="text-slate-500">No submitted requests.</p>
      ) : (
        <table className="w-full border-collapse text-left text-sm">
          <thead>
            <tr className="border-b border-slate-200 text-slate-500">
              <th className="py-2">Requester</th>
              <th className="py-2">Title</th>
              <th className="py-2">Amount</th>
              <th className="py-2 text-right">Decision</th>
            </tr>
          </thead>
          <tbody>
            {requests.map(r => (
              <tr key={r.id} className="border-b border-slate-100">
                <td className="py-2">{r.requesterName}</td>
                <td className="py-2">{r.title}</td>
                <td className="py-2">{r.amount.toFixed(2)}</td>
                <td className="py-2 text-right">
                  <button
                    onClick={() => decide(r.id, 'approve')}
                    className="mr-2 rounded-md bg-green-600 px-3 py-1 text-white hover:bg-green-700"
                  >
                    Approve
                  </button>
                  <button
                    onClick={() => decide(r.id, 'reject')}
                    className="rounded-md bg-red-600 px-3 py-1 text-white hover:bg-red-700"
                  >
                    Reject
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </section>
  )
}