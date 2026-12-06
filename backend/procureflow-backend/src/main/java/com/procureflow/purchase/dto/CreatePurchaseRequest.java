package com.procureflow.purchase.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

/** What the browser sends when an employee creates a request. */
public record CreatePurchaseRequest(
        @NotBlank @Size(max = 200) String title,
        @NotNull @Positive BigDecimal amount) {
}