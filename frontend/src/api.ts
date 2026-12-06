export type Role = 'EMPLOYEE' | 'MANAGER' | 'PROCUREMENT_OFFICER' | 'ADMIN'
export type RequestStatus = 'DRAFT' | 'SUBMITTED' | 'APPROVED' | 'REJECTED'

// Matches the backend's LoginResponse
export interface Session {
  token: string
  fullName: string
  role: Role
}

// Matches the backend's PurchaseRequestResponse
export interface PurchaseRequest {
  id: number
  title: string
  amount: number
  status: RequestStatus
  requesterName: string
  createdAt: string
}

// Matches the backend's UserResponse
export interface ManagedUser {
  id: number
  fullName: string
  email: string
  role: Role
  managerName: string | null
}

// Matches the backend's CreateUserRequest
export interface CreateUserInput {
  fullName: string
  email: string
  password: string
  role: Role
  managerId: number | null
}

export class ApiError extends Error {
  status: number

  constructor(status: number, message: string) {
    super(message)
    this.status = status
  }
}

const SESSION_KEY = 'procureflow.session'

export function saveSession(session: Session) {
  localStorage.setItem(SESSION_KEY, JSON.stringify(session))
}

export function loadSession(): Session | null {
  const raw = localStorage.getItem(SESSION_KEY)
  return raw ? (JSON.parse(raw) as Session) : null
}

export function clearSession() {
  localStorage.removeItem(SESSION_KEY)
}

async function request<T>(path: string, method = 'GET', body?: unknown): Promise<T> {
  const headers: Record<string, string> = { 'Content-Type': 'application/json' }
  const session = loadSession()
  if (session) {
    headers['Authorization'] = `Bearer ${session.token}`
  }

  const response = await fetch(path, {
    method,
    headers,
    body: body === undefined ? undefined : JSON.stringify(body),
  })

  if (!response.ok) {
    // The backend sends { "message": "..." } for most errors.
    let message = `Request failed (${response.status})`
    try {
      const data = await response.json()
      if (data.message) message = data.message
    } catch {
      // Not JSON (for example, a bare 401 from the security layer). Keep the default message.
    }
    throw new ApiError(response.status, message)
  }

  return (await response.json()) as T
}

export const api = {
  login: (email: string, password: string) =>
    request<Session>('/api/auth/login', 'POST', { email, password }),

  createRequest: (title: string, amount: number) =>
    request<PurchaseRequest>('/api/purchase-requests', 'POST', { title, amount }),

  submitRequest: (id: number) =>
    request<PurchaseRequest>(`/api/purchase-requests/${id}/submit`, 'POST'),

  myRequests: () => request<PurchaseRequest[]>('/api/purchase-requests/mine'),

  submittedRequests: () => request<PurchaseRequest[]>('/api/purchase-requests/submitted'),

  approveRequest: (id: number) =>
    request<PurchaseRequest>(`/api/purchase-requests/${id}/approve`, 'POST'),

  rejectRequest: (id: number) =>
    request<PurchaseRequest>(`/api/purchase-requests/${id}/reject`, 'POST'),

  listUsers: () => request<ManagedUser[]>('/api/admin/users'),

  createUser: (input: CreateUserInput) =>
    request<ManagedUser>('/api/admin/users', 'POST', input),
}