package com.procureflow.purchase;

import com.procureflow.common.ForbiddenException;
import com.procureflow.common.NotFoundException;
import com.procureflow.user.User;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Workflow for purchase requests: create, submit, approve, reject.
 * The entity PurchaseRequest decides whether a status change is allowed;
 * this service checks who is acting and lets Spring save the change.
 */
@Service
public class PurchaseRequestService {

    private final PurchaseRequestRepository purchaseRequestRepository;

    public PurchaseRequestService(PurchaseRequestRepository purchaseRequestRepository) {
        this.purchaseRequestRepository = purchaseRequestRepository;
    }

    /** Employee starts a new request. It is saved as DRAFT. */
    @Transactional
    public PurchaseRequest createDraft(User requester, String title, BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }
        PurchaseRequest request = new PurchaseRequest(requester, title, amount);
        return purchaseRequestRepository.save(request);
    }

    /** Employee sends their own draft for approval. */
    @Transactional
    public PurchaseRequest submit(Long requestId, User requester) {
        PurchaseRequest request = findById(requestId);
        if (!request.getRequester().getId().equals(requester.getId())) {
            throw new IllegalStateException("Only the requester can submit this request");
        }
        request.submit();
        return request;
    }

    /** Manager approves a request from one of their own employees. */
    @Transactional
    public PurchaseRequest approve(Long requestId, User manager) {
        PurchaseRequest request = findById(requestId);
        checkIsRequesterManager(request, manager);
        request.approve();
        return request;
    }

    /** Manager rejects a request from one of their own employees. */
    @Transactional
    public PurchaseRequest reject(Long requestId, User manager) {
        PurchaseRequest request = findById(requestId);
        checkIsRequesterManager(request, manager);
        request.reject();
        return request;
    }

    /** All requests made by one employee. */
    @Transactional(readOnly = true)
    public List<PurchaseRequest> listForRequester(User requester) {
        return purchaseRequestRepository.findByRequesterId(requester.getId());
    }

    /** Requests waiting for this manager's decision: only their own team's requests. */
    @Transactional(readOnly = true)
    public List<PurchaseRequest> listSubmittedFor(User manager) {
        return purchaseRequestRepository.findByStatusAndRequesterManagerId(
                PurchaseRequestStatus.SUBMITTED, manager.getId());
    }

    /** The manager may decide only if they are assigned to the employee who made the request. */
    private void checkIsRequesterManager(PurchaseRequest request, User manager) {
        User assigned = request.getRequester().getManager();
        if (assigned == null || !assigned.getId().equals(manager.getId())) {
            throw new ForbiddenException("Only the requester's manager can decide this request");
        }
    }

    private PurchaseRequest findById(Long requestId) {
        return purchaseRequestRepository.findById(requestId)
                .orElseThrow(() -> new NotFoundException(
                        "Purchase request " + requestId + " not found"));
    }
}