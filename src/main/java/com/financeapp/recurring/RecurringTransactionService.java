package com.financeapp.recurring;

import com.financeapp.account.Account;
import com.financeapp.account.AccountRepository;
import com.financeapp.account.AccountService;
import com.financeapp.category.Category;
import com.financeapp.category.CategoryRepository;
import com.financeapp.transaction.Transaction;
import com.financeapp.transaction.TransactionRepository;
import com.financeapp.transaction.TransactionService;
import com.financeapp.transaction.TransactionStatus;
import com.financeapp.user.User;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.jpa.repository.JpaContext;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class RecurringTransactionService {

    private final RecurringTransactionRepository recurringTransactionRepository;
    private final AccountRepository accountRepository;
    private final CategoryRepository categoryRepository;
    private final TransactionRepository transactionRepository;
    private final AccountService accountService;
    private final EntityManager entityManager;

    public List<RecurringTransactionResponse> findAll(User user, RecurringTransactionMapper mapper) {
        return mapper.toResponseList(recurringTransactionRepository.findAllByAccountUser(user));
    }

    public RecurringTransactionResponse findById(UUID id, User user, RecurringTransactionMapper mapper) {
        return mapper.toResponse(findByIdAndUser(id, user));
    }

    @Transactional
    public RecurringTransactionResponse create(RecurringTransactionRequest request, User user,
                                               RecurringTransactionMapper mapper) {
        Account account = accountRepository.findByIdAndUser(request.accountId(), user)
                .orElseThrow(() -> new EntityNotFoundException("Account not found"));
        Category category = categoryRepository.findByIdAndUser(request.categoryId(), user)
                .orElseThrow(() -> new EntityNotFoundException("Category not found"));

        RecurringTransaction recurring = new RecurringTransaction();
        recurring.setDescription(request.description());
        recurring.setAmount(request.amount());
        recurring.setType(request.type());
        recurring.setFrequency(request.frequency());
        recurring.setStartDate(request.startDate());
        recurring.setEndDate(request.endDate());
        recurring.setNextOccurrence(request.startDate());
        recurring.setAccount(account);
        recurring.setCategory(category);

        return mapper.toResponse(recurringTransactionRepository.save(recurring));
    }

    @Transactional
    public RecurringTransactionResponse update(UUID id, RecurringTransactionRequest request, User user,
                                               RecurringTransactionMapper mapper) {
        RecurringTransaction recurring = findByIdAndUser(id, user);
        Account account = accountRepository.findByIdAndUser(request.accountId(), user)
                .orElseThrow(() -> new EntityNotFoundException("Account not found"));
        Category category = categoryRepository.findByIdAndUser(request.categoryId(), user)
                .orElseThrow(() -> new EntityNotFoundException("Category not found"));

        recurring.setDescription(request.description());
        recurring.setAmount(request.amount());
        recurring.setType(request.type());
        recurring.setFrequency(request.frequency());
        recurring.setStartDate(request.startDate());
        recurring.setEndDate(request.endDate());
        recurring.setAccount(account);
        recurring.setCategory(category);

        return mapper.toResponse(recurringTransactionRepository.save(recurring));
    }

    @Transactional
    public void delete(UUID id, User user) {
        RecurringTransaction recurring = findByIdAndUser(id, user);

        transactionRepository.findByRecurringTransactionAndStatus(recurring, TransactionStatus.PENDING)
                .forEach(t -> accountService.applyBalanceChange(t.getAccount(), t.getType().reverse(), t.getAmount()));

        transactionRepository.deleteByRecurringTransactionAndStatus(recurring, TransactionStatus.PENDING);
        entityManager.flush();
        entityManager.clear();

        transactionRepository.findByRecurringTransaction(recurring)
                .forEach(t->{
                        t.setRecurringTransaction(null);
                        transactionRepository.save(t);
                });
        entityManager.flush();

        recurringTransactionRepository.delete(recurring);
    }

//    @Transactional
//    public void delete(UUID id, User user) {
//        RecurringTransaction recurring = findByIdAndUser(id, user);
//
//        List<Transaction> pending = transactionRepository.findByRecurringTransactionAndStatus(recurring, TransactionStatus.PENDING);
//        log.info("Found {} PENDING transactions", pending.size());
//        pending.forEach(t -> accountService.applyBalanceChange(t.getAccount(), t.getType().reverse(), t.getAmount()));
//
//        transactionRepository.deleteByRecurringTransactionAndStatus(recurring, TransactionStatus.PENDING);
//        entityManager.flush();
//        log.info("Deleted PENDING transactions");
//
//        List<Transaction> completed = transactionRepository.findByRecurringTransaction(recurring);
//        log.info("Found {} COMPLETED transactions still referencing recurring", completed.size());
//        completed.forEach(t -> {
//            t.setRecurringTransaction(null);
//            transactionRepository.save(t);
//            log.info("Saved transaction {} with null recurring", t.getId());
//        });
//        entityManager.flush();
//        log.info("Flushed COMPLETED transactions");
//
//        recurringTransactionRepository.delete(recurring);
//        log.info("Deleted recurring transaction");
//    }

    public void generateTransactions(RecurringTransaction recurring) {
        while (!recurring.getNextOccurrence().isAfter(LocalDate.now())) {
            if (recurring.getEndDate() != null && LocalDate.now().isAfter(recurring.getEndDate())) {
                return;
            }

            Transaction transaction = new Transaction();
            transaction.setDescription(recurring.getDescription());
            transaction.setAmount(recurring.getAmount());
            transaction.setType(recurring.getType());
            transaction.setDate(recurring.getNextOccurrence());
            transaction.setStatus(TransactionStatus.PENDING);
            transaction.setAccount(recurring.getAccount());
            transaction.setCategory(recurring.getCategory());
            transaction.setRecurringTransaction(recurring);
            transactionRepository.save(transaction);

            accountService.applyBalanceChange(recurring.getAccount(), recurring.getType(), recurring.getAmount());

            recurring.setNextOccurrence(calculateNextOccurrence(recurring));
            recurringTransactionRepository.save(recurring);
        }
    }

    private LocalDate calculateNextOccurrence(RecurringTransaction recurring) {
        return switch (recurring.getFrequency()) {
            case DAILY -> recurring.getNextOccurrence().plusDays(1);
            case WEEKLY -> recurring.getNextOccurrence().plusWeeks(1);
            case MONTHLY -> recurring.getNextOccurrence().plusMonths(1);
            case YEARLY -> recurring.getNextOccurrence().plusYears(1);
        };
    }

    private RecurringTransaction findByIdAndUser(UUID id, User user) {
        return recurringTransactionRepository.findByIdAndAccountUser(id, user)
                .orElseThrow(() -> new EntityNotFoundException("Recurring transaction not found"));
    }
}