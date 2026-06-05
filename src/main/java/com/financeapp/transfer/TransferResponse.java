package com.financeapp.transfer;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record TransferResponse(
        UUID id,
        UUID originAccountId,
        String originAccountName,
        UUID destinationAccountId,
        String destinationAccountName,
        BigDecimal amount,
        LocalDate date,
        String description,
        Instant createdAt
) {}