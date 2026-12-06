package com.procureflow.purchase;

import com.procureflow.user.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * One row in the "purchase_requests" table.
 */
@Entity
@Table(name = "purchase_requests")
public class PurchaseRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "requester_id", nullable = false)
    private User requester;

    @Column(nullable = false, length = 200)
    private String title;

    /** NUMERIC(12,2) in the database: exact decimal money, never double. */
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PurchaseRequestStatus status;

    /**
     * Optimistic locking: JPA increases this number on every update.
     * If two people save the same request at once, the second save fails
     * instead of silently overwriting the first.
     */
    @Version
    private Long version;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    /** Required by JPA. Application code should use the constructor below. */
    protected PurchaseRequest() {
    }

        /** A new request always starts as DRAFT. Callers cannot choose another status. */
    public PurchaseRequest(User requester, String title, BigDecimal amount) {
        this.requester = requester;
        this.title = title;
        this.amount = amount;
        this.status = PurchaseRequestStatus.DRAFT;
    }

    public Long getId() {
        return id;
    }

    public User getRequester() {
        return requester;
    }

    public String getTitle() {
        return title;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public PurchaseRequestStatus getStatus() {
        return status;
    }

    public Long getVersion() {
        return version;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /** Employee sends the request for approval. */
    public void submit() {
        changeStatus(PurchaseRequestStatus.SUBMITTED);
    }

    /** Manager approves the request. */
    public void approve() {
        changeStatus(PurchaseRequestStatus.APPROVED);
    }

    /** Manager rejects the request. */
    public void reject() {
        changeStatus(PurchaseRequestStatus.REJECTED);
    }

    /** The only place where the status changes. It checks the rule first. */
    private void changeStatus(PurchaseRequestStatus newStatus) {
        if (!isAllowedTransition(this.status, newStatus)) {
            throw new IllegalStateException(
                    "Cannot change status from " + this.status + " to " + newStatus);
        }
        this.status = newStatus;
    }

    /** The rules: which status changes are allowed. */
    private static boolean isAllowedTransition(PurchaseRequestStatus from, PurchaseRequestStatus to) {
if(from == PurchaseRequestStatus.DRAFT){
    return to == PurchaseRequestStatus.SUBMITTED;
}
if (from ==PurchaseRequestStatus.SUBMITTED){
    return to == PurchaseRequestStatus.APPROVED || to == PurchaseRequestStatus.REJECTED ;
}
        
        return false; // APPROVED and REJECTED are final
    }
}