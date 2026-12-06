# DATABASE.md

## Tables

### users
- `id` – Primary key
- `full_name`
- `email` – Unique
- `password_hash`
- `role` – EMPLOYEE, MANAGER, PROCUREMENT_OFFICER, ADMIN
- `manager_id` – Foreign key referencing `users.id`, nullable
- `created_at`

### purchase_requests
- `id` – Primary key
- `requester_id` – Foreign key referencing `users.id`
- `title`
- `amount` – NUMERIC(12,2), must be greater than zero
- `status` – DRAFT, SUBMITTED, APPROVED, REJECTED
- `version` – For optimistic locking
- `created_at`

## Relationships
- One user can create many purchase requests.
- One manager can supervise many employees.

## Indexes
- `users.email` – Unique index
- `purchase_requests.requester_id`
- `purchase_requests.status`

## Design Decisions

1. **Role:** Use a column with a CHECK constraint because our four roles are fixed. This prevents invalid roles from being stored.
2. **Password:** Store a password hash instead of the raw password. During login, verify the entered password against the stored hash using a secure password-hashing algorithm such as BCrypt.
3. **Money:** Use NUMERIC(12,2) because it stores decimal monetary values exactly, unlike floating-point types such as DOUBLE, which can introduce rounding errors.