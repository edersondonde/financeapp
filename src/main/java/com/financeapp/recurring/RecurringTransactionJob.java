package com.financeapp.recurring;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class RecurringTransactionJob {

    private final RecurringTransactionRepository recurringTransactionRepository;
    private final RecurringTransactionService recurringTransactionService;

    @Scheduled(cron = "0 0 0 * * *")
    @Transactional
    public void generateRecurringTransactions() {
        log.info("Running recurring transaction job at {}", LocalDate.now());

        List<RecurringTransaction> due = recurringTransactionRepository
                .findAllByNextOccurrenceLessThanEqual(LocalDate.now());

        due.forEach(recurringTransactionService::generateTransactions);

        log.info("Generated transactions for {} recurring rules", due.size());
    }
}