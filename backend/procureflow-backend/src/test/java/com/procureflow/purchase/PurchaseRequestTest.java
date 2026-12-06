package com.procureflow.purchase;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.procureflow.user.Role;
import com.procureflow.user.User;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class PurchaseRequestTest {

    private final User employee =
            new User("Test Employee", "employee@test.com", "hash", Role.EMPLOYEE, null);

    /** A brand-new request: always starts as DRAFT. */
    private PurchaseRequest draft() {
        return new PurchaseRequest(employee, "Office chairs", new BigDecimal("450.00"));
    }

    /** Built the same way the real app would: draft, then submit. */
    private PurchaseRequest submitted() {
        PurchaseRequest request = draft();
        request.submit();
        return request;
    }

    /** Built the same way the real app would: draft, submit, then approve. */
    private PurchaseRequest approved() {
        PurchaseRequest request = submitted();
        request.approve();
        return request;
    }

    /** Built the same way the real app would: draft, submit, then reject. */
    private PurchaseRequest rejected() {
        PurchaseRequest request = submitted();
        request.reject();
        return request;
    }

    @Test
    void newRequestStartsAsDraft() {
        assertEquals(PurchaseRequestStatus.DRAFT, draft().getStatus());
    }

    @Test
    void draftCanBeSubmitted() {
        PurchaseRequest request = draft();
        request.submit();
        assertEquals(PurchaseRequestStatus.SUBMITTED, request.getStatus());
    }

    @Test
    void submittedCanBeApproved() {
        PurchaseRequest request = submitted();
        request.approve();
        assertEquals(PurchaseRequestStatus.APPROVED, request.getStatus());
    }

    @Test
    void submittedCanBeRejected() {
        PurchaseRequest request = submitted();
        request.reject();
        assertEquals(PurchaseRequestStatus.REJECTED, request.getStatus());
    }

    @Test
    void draftCannotBeApproved() {
        PurchaseRequest request = draft();
        assertThrows(IllegalStateException.class, request::approve);
        assertEquals(PurchaseRequestStatus.DRAFT, request.getStatus());
    }

    @Test
    void draftCannotBeRejected() {
        PurchaseRequest request = draft();
        assertThrows(IllegalStateException.class, request::reject);
        assertEquals(PurchaseRequestStatus.DRAFT, request.getStatus());
    }

    @Test
    void submittedCannotBeSubmittedAgain() {
        PurchaseRequest request = submitted();
        assertThrows(IllegalStateException.class, request::submit);
        assertEquals(PurchaseRequestStatus.SUBMITTED, request.getStatus());
    }

    @Test
    void approvedCannotBeChanged() {
        PurchaseRequest request = approved();
        assertThrows(IllegalStateException.class, request::submit);
        assertThrows(IllegalStateException.class, request::reject);
        assertEquals(PurchaseRequestStatus.APPROVED, request.getStatus());
    }

    @Test
    void rejectedCannotBeChanged() {
        PurchaseRequest request = rejected();
        assertThrows(IllegalStateException.class, request::submit);
        assertThrows(IllegalStateException.class, request::approve);
        assertEquals(PurchaseRequestStatus.REJECTED, request.getStatus());
    }
}