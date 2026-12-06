package com.procureflow.purchase;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.procureflow.common.ForbiddenException;
import com.procureflow.common.NotFoundException;
import com.procureflow.user.User;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PurchaseRequestServiceTest {

    private PurchaseRequestRepository repository;
    private PurchaseRequestService service;
    private User employee;
    private User otherEmployee;
    private User manager;
    private User otherManager;

    @BeforeEach
    void setUp() {
        repository = mock(PurchaseRequestRepository.class);
        service = new PurchaseRequestService(repository);

        manager = mock(User.class);
        when(manager.getId()).thenReturn(3L);

        otherManager = mock(User.class);
        when(otherManager.getId()).thenReturn(4L);

        employee = mock(User.class);
        when(employee.getId()).thenReturn(1L);
        when(employee.getManager()).thenReturn(manager);

        otherEmployee = mock(User.class);
        when(otherEmployee.getId()).thenReturn(2L);
    }

    /** A new request, as the service would create it: DRAFT. */
    private PurchaseRequest draft() {
        return new PurchaseRequest(employee, "Office chairs", new BigDecimal("450.00"));
    }

    /** A request the employee has already submitted. */
    private PurchaseRequest submitted() {
        PurchaseRequest request = draft();
        request.submit();
        return request;
    }

    @Test
    void createDraftSavesRequestAsDraft() {
        when(repository.save(any(PurchaseRequest.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        PurchaseRequest result = service.createDraft(employee, "Office chairs", new BigDecimal("450.00"));

        assertEquals(PurchaseRequestStatus.DRAFT, result.getStatus());
        verify(repository).save(result);
    }

    @Test
    void createDraftRefusesZeroAmount() {
        assertThrows(IllegalArgumentException.class,
                () -> service.createDraft(employee, "Pens", BigDecimal.ZERO));
        verify(repository, never()).save(any(PurchaseRequest.class));
    }

    @Test
    void requesterCanSubmitOwnDraft() {
        PurchaseRequest request = draft();
        when(repository.findById(10L)).thenReturn(Optional.of(request));

        service.submit(10L, employee);

        assertEquals(PurchaseRequestStatus.SUBMITTED, request.getStatus());
    }

    @Test
    void otherUserCannotSubmitRequest() {
        PurchaseRequest request = draft();
        when(repository.findById(10L)).thenReturn(Optional.of(request));

        assertThrows(IllegalStateException.class, () -> service.submit(10L, otherEmployee));
        assertEquals(PurchaseRequestStatus.DRAFT, request.getStatus());
    }

    @Test
    void requesterManagerCanApproveSubmittedRequest() {
        PurchaseRequest request = submitted();
        when(repository.findById(10L)).thenReturn(Optional.of(request));

        service.approve(10L, manager);

        assertEquals(PurchaseRequestStatus.APPROVED, request.getStatus());
    }

    @Test
    void otherManagerCannotDecideRequest() {
        PurchaseRequest request = submitted();
        when(repository.findById(10L)).thenReturn(Optional.of(request));

        assertThrows(ForbiddenException.class, () -> service.approve(10L, otherManager));
        assertEquals(PurchaseRequestStatus.SUBMITTED, request.getStatus());
    }

    @Test
    void managerCannotApproveDraft() {
        PurchaseRequest request = draft();
        when(repository.findById(10L)).thenReturn(Optional.of(request));

        assertThrows(IllegalStateException.class, () -> service.approve(10L, manager));
        assertEquals(PurchaseRequestStatus.DRAFT, request.getStatus());
    }

    @Test
    void requesterManagerCanRejectSubmittedRequest() {
        PurchaseRequest request = submitted();
        when(repository.findById(10L)).thenReturn(Optional.of(request));

        service.reject(10L, manager);

        assertEquals(PurchaseRequestStatus.REJECTED, request.getStatus());
    }

    @Test
    void managerSeesOnlyTheirTeamsSubmittedRequests() {
        when(repository.findByStatusAndRequesterManagerId(PurchaseRequestStatus.SUBMITTED, 3L))
                .thenReturn(List.of(submitted()));

        assertEquals(1, service.listSubmittedFor(manager).size());
    }

    @Test
    void unknownRequestIsRefused() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> service.approve(99L, manager));
    }
}