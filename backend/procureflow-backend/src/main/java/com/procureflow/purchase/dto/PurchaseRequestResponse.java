package com.procureflow.purchase.dto;

import com.procureflow.purchase.PurchaseRequest;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** What the API sends back. Only these fields leave the server. */
public record PurchaseRequestResponse(
        Long id,
        String title,
        BigDecimal amount,
        String status,
        String requesterName,
        LocalDateTime createdAt) {

    public static PurchaseRequestResponse from(PurchaseRequest request) {
        return new PurchaseRequestResponse(
                request.getId(),
                request.getTitle(),
                request.getAmount(),
                request.getStatus().name(),
                request.getRequester().getFullName(),
                request.getCreatedAt());
    }
}