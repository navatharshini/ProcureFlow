package com.procureflow.purchase;

/**
 * Lifecycle states of a purchase request.
 * These names must match the CHECK constraint on purchase_requests.status in the database.
 */
public enum PurchaseRequestStatus {
    DRAFT,
    SUBMITTED,
    APPROVED,
    REJECTED
}
