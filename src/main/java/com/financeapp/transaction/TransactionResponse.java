package com.financeapp.transaction;

import com.financeapp.common.TransactionType;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record TransactionResponse(
        UUID id,
        BigDecimal amount,
        LocalDate date,
        String description,
        TransactionType type,
        TransactionStatus status,
        UUID accountId,
        String accountName,
        UUID categoryId,
        String categoryName,
        Instant createdAt
) {}