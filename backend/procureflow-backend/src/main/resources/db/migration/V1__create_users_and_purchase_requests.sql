-- V1: first database structure for ProcureFlow.
-- Flyway runs this file once and records it. Never edit it after it has run;
-- make a new V2__... file for later changes.

CREATE TABLE users (
    id            BIGSERIAL PRIMARY KEY,
    full_name     VARCHAR(100)  NOT NULL,
    email         VARCHAR(255)  NOT NULL UNIQUE,
    password_hash VARCHAR(255)  NOT NULL,
    role          VARCHAR(30)   NOT NULL
                  CHECK (role IN ('EMPLOYEE', 'MANAGER', 'PROCUREMENT_OFFICER', 'ADMIN')),
    manager_id    BIGINT        REFERENCES users (id),
    created_at    TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_users_manager_id ON users (manager_id);

CREATE TABLE purchase_requests (
    id           BIGSERIAL PRIMARY KEY,
    requester_id BIGINT        NOT NULL REFERENCES users (id),
    title        VARCHAR(200)  NOT NULL,
    amount       NUMERIC(12,2) NOT NULL CHECK (amount > 0),
    status       VARCHAR(20)   NOT NULL
                 CHECK (status IN ('DRAFT', 'SUBMITTED', 'APPROVED', 'REJECTED')),
    version      BIGINT        NOT NULL DEFAULT 0,
    created_at   TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_purchase_requests_requester_id ON purchase_requests (requester_id);
CREATE INDEX idx_purchase_requests_status ON purchase_requests (status);
