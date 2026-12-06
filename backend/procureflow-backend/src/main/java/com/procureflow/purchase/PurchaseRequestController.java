package com.procureflow.purchase;

import com.procureflow.purchase.dto.CreatePurchaseRequest;
import com.procureflow.purchase.dto.PurchaseRequestResponse;
import com.procureflow.user.CurrentUserService;
import com.procureflow.user.User;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * HTTP endpoints for purchase requests. The rules are in the service and the entity.
 * Who may call each URL is set in SecurityConfig.
 */
@RestController
@RequestMapping("/api/purchase-requests")
public class PurchaseRequestController {

    private final PurchaseRequestService service;
    private final CurrentUserService currentUserService;

    public PurchaseRequestController(PurchaseRequestService service, CurrentUserService currentUserService) {
        this.service = service;
        this.currentUserService = currentUserService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PurchaseRequestResponse create(@Valid @RequestBody CreatePurchaseRequest body,
                                          Authentication authentication) {
        User requester = currentUserService.require(authentication);
        return PurchaseRequestResponse.from(service.createDraft(requester, body.title(), body.amount()));
    }

    @PostMapping("/{id}/submit")
    public PurchaseRequestResponse submit(@PathVariable Long id, Authentication authentication) {
        return PurchaseRequestResponse.from(service.submit(id, currentUserService.require(authentication)));
    }

    @GetMapping("/mine")
    public List<PurchaseRequestResponse> mine(Authentication authentication) {
        User requester = currentUserService.require(authentication);
        return service.listForRequester(requester).stream()
                .map(PurchaseRequestResponse::from)
                .toList();
    }

    @GetMapping("/submitted")
    public List<PurchaseRequestResponse> submitted(Authentication authentication) {
        User manager = currentUserService.require(authentication);
        return service.listSubmittedFor(manager).stream()
                .map(PurchaseRequestResponse::from)
                .toList();
    }

    @PostMapping("/{id}/approve")
    public PurchaseRequestResponse approve(@PathVariable Long id, Authentication authentication) {
        return PurchaseRequestResponse.from(service.approve(id, currentUserService.require(authentication)));
    }

    @PostMapping("/{id}/reject")
    public PurchaseRequestResponse reject(@PathVariable Long id, Authentication authentication) {
        return PurchaseRequestResponse.from(service.reject(id, currentUserService.require(authentication)));
    }
}