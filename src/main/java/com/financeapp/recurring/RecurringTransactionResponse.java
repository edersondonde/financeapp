package com.financeapp.recurring;

import com.financeapp.common.TransactionType;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record RecurringTransactionResponse(
        UUID id,
        String description,
        BigDecimal amount,
        TransactionType type,
        RecurringFrequency frequency,
        LocalDate startDate,
        LocalDate endDate,
        LocalDate nextOccurrence,
        UUID accountId,
        String accountName,
        UUID categoryId,
        String categoryName,
        Instant createdAt
) {}