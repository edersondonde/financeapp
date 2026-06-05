package com.financeapp.transfer;

import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record TransferRequest(
        @NotNull UUID originAccountId,
        @NotNull UUID destinationAccountId,
        @NotNull BigDecimal amount,
        @NotNull LocalDate date,
        String description
) {}