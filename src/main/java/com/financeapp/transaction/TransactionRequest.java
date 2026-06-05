package com.financeapp.transaction;

import com.financeapp.common.TransactionType;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record TransactionRequest(
        @NotNull BigDecimal amount,
        @NotNull LocalDate date,
        String description,
        @NotNull TransactionType type,
        @NotNull TransactionStatus status,
        @NotNull UUID accountId,
        @NotNull UUID categoryId
) {}