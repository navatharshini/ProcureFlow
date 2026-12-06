package com.procureflow.purchase;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Reads and writes rows in the "purchase_requests" table.
 */
public interface PurchaseRequestRepository extends JpaRepository<PurchaseRequest, Long> {

    /** All requests made by one employee. Uses the requester_id index. */
    List<PurchaseRequest> findByRequesterId(Long requesterId);

    /** All requests in one state. Uses the status index. */
    List<PurchaseRequest> findByStatus(PurchaseRequestStatus status);

    /** Requests in one state from employees who report to this manager. */
    List<PurchaseRequest> findByStatusAndRequesterManagerId(PurchaseRequestStatus status, Long managerId);
}