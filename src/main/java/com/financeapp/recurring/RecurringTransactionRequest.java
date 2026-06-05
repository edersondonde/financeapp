package com.financeapp.recurring;

import com.financeapp.common.TransactionType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record RecurringTransactionRequest(
        @NotBlank String description,
        @NotNull BigDecimal amount,
        @NotNull TransactionType type,
        @NotNull RecurringFrequency frequency,
        @NotNull LocalDate startDate,
        LocalDate endDate,
        @NotNull UUID accountId,
        @NotNull UUID categoryId
) {}