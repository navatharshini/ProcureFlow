package com.procureflow.purchase;

import com.procureflow.common.NotFoundException;
import com.procureflow.user.User;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.procureflow.common.NotFoundException;
/**
 * Workflow for purchase requests: create, submit, approve, reject.
 * The entity PurchaseRequest decides whether a change is allowed;
 * this service loads the request, asks it to change, and lets Spring save it.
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
        // Input check: money must be positive. The database CHECK also enforces this.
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

    /** Manager approves a submitted request. */
    @Transactional
    public PurchaseRequest approve(Long requestId) {
        PurchaseRequest request = findById(requestId);
        request.approve();
        return request;
    }

    /** Manager rejects a submitted request. */
    @Transactional
    public PurchaseRequest reject(Long requestId) {
        PurchaseRequest request = findById(requestId);
        request.reject();
        return request;
    }

    /** All requests made by one employee. */
    @Transactional(readOnly = true)
    public List<PurchaseRequest> listForRequester(User requester) {
        return purchaseRequestRepository.findByRequesterId(requester.getId());
    }

    /** All requests waiting for a manager's decision. */
    @Transactional(readOnly = true)
    public List<PurchaseRequest> listSubmitted() {
        return purchaseRequestRepository.findByStatus(PurchaseRequestStatus.SUBMITTED);
    }

    private PurchaseRequest findById(Long requestId) {
        return purchaseRequestRepository.findById(requestId)
                .orElseThrow(() -> new NotFoundException(
                        "Purchase request " + requestId + " not found"));
    }
}