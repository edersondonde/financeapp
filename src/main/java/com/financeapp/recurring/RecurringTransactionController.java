package com.financeapp.recurring;

import com.financeapp.user.User;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/recurring-transactions")
@RequiredArgsConstructor
public class RecurringTransactionController {

    private final RecurringTransactionService recurringTransactionService;
    private final RecurringTransactionMapper recurringTransactionMapper;
    private final RecurringTransactionJob recurringTransactionJob;

    @GetMapping
    public ResponseEntity<List<RecurringTransactionResponse>> findAll(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(recurringTransactionService.findAll(user, recurringTransactionMapper));
    }

    @GetMapping("/{id}")
    public ResponseEntity<RecurringTransactionResponse> findById(@PathVariable UUID id,
                                                                  @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(recurringTransactionService.findById(id, user, recurringTransactionMapper));
    }

    @PostMapping
    public ResponseEntity<RecurringTransactionResponse> create(@RequestBody @Valid RecurringTransactionRequest request,
                                                               @AuthenticationPrincipal User user) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(recurringTransactionService.create(request, user, recurringTransactionMapper));
    }

    @PutMapping("/{id}")
    public ResponseEntity<RecurringTransactionResponse> update(@PathVariable UUID id,
                                                               @RequestBody @Valid RecurringTransactionRequest request,
                                                               @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(recurringTransactionService.update(id, request, user, recurringTransactionMapper));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id, @AuthenticationPrincipal User user) {
        recurringTransactionService.delete(id, user);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/execute")
    public ResponseEntity<Void> executeJob() {
        recurringTransactionJob.generateRecurringTransactions();
        return ResponseEntity.noContent().build();
    }
}