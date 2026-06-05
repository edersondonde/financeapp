package com.financeapp.transaction;

import com.financeapp.account.Account;
import com.financeapp.account.AccountRepository;
import com.financeapp.account.AccountService;
import com.financeapp.category.Category;
import com.financeapp.category.CategoryRepository;
import com.financeapp.common.TransactionType;
import com.financeapp.transfer.TransferRepository;
import com.financeapp.user.User;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class TransactionServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private AccountService accountService;

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private TransferRepository transferRepository;

    private final TransactionMapper transactionMapper = Mappers.getMapper(TransactionMapper.class);

    @InjectMocks
    private TransactionService transactionService;

    @Test
    void shouldReturnAllUserTransactionsWhenFindAllIsCalled() {
        User user = createMockUser();
        Account account = createMockAccount(user);
        Category category = createMockCategory(user);
        Transaction transaction = createMockTransaction(account, category);
        TransactionResponse expected = createMockResponse(transaction);

        when(transactionRepository.findAllByAccountUser(user)).thenReturn(List.of(transaction));

        List<TransactionResponse> resultList = transactionService.findAll(user, transactionMapper);

        assertEquals(1, resultList.size());
        var result = resultList.getFirst();
        assertEquals(expected.id(), result.id());
        assertEquals(expected.accountId(), result.accountId());
        assertEquals(expected.categoryId(), result.categoryId());
    }

    @Test
    void shouldReturnTransactionWhenFindByIdIsCalled() {
        User user = createMockUser();
        Account account = createMockAccount(user);
        Category category = createMockCategory(user);
        Transaction transaction = createMockTransaction(account, category);
        TransactionResponse expected = createMockResponse(transaction);

        when(transactionRepository.findByIdAndAccountUser(transaction.getId(), user)).thenReturn(Optional.of(transaction));

        TransactionResponse result = transactionService.findById(transaction.getId(), user, transactionMapper);

        assertEquals(expected.id(), result.id());

    }

    @Test
    void shouldUpdateBalanceWhenTransactionIsCreated() {
        User user = createMockUser();
        Account account = createMockAccount(user);
        Category category = createMockCategory(user);

        TransactionRequest request = createMockRequest(account, category);
        Transaction transaction = createMockTransaction(account, category);

        TransactionResponse expected = createMockResponse(transaction);

        when(accountRepository.findByIdAndUser(account.getId(), user)).thenReturn(Optional.of(account));
        when(categoryRepository.findByIdAndUser(category.getId(), user)).thenReturn(Optional.of(category));
        when(transactionRepository.save(any(Transaction.class))).thenReturn(transaction);

        TransactionResponse result = transactionService.create(request, user, transactionMapper);

        assertEquals(expected.id(), result.id());
        assertEquals(expected.accountId(), result.accountId());
        assertEquals(expected.categoryId(), result.categoryId());
        verify(accountService).applyBalanceChange(account, TransactionType.EXPENSE, BigDecimal.ONE);
    }

    @Test
    void shouldThrowEntityNotFoundWhenTransactionDoesNotExist() {
        User user = createMockUser();
        UUID transactionId = UUID.randomUUID();

        when(transactionRepository.findByIdAndAccountUser(transactionId, user)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> transactionService.findById(transactionId, user, transactionMapper));
    }

    @Test
    void shouldUpdateAccountBalanceWhenTransactionIsDeleted(){
        User user = createMockUser();
        Account account = createMockAccount(user);
        Category category = createMockCategory(user);
        Transaction transaction = createMockTransaction(account, category);

        when(transactionRepository.findByIdAndAccountUser(transaction.getId(), user)).thenReturn(Optional.of(transaction));

        transactionService.delete(transaction.getId(), user);

        verify(transactionRepository).delete(transaction);
        verify(accountService).applyBalanceChange(account, TransactionType.INCOME, transaction.getAmount());
    }

    @Test
    void shouldUpdateBalanceWhenTransactionIsUpdated() {
        User user = createMockUser();
        Account account = createMockAccount(user);
        Category category = createMockCategory(user);
        TransactionRequest request = createMockRequest(account, category);
        Transaction transaction = createMockTransaction(account, category);
        transaction.setAmount(BigDecimal.TEN);

        when(transactionRepository.findByIdAndAccountUser(transaction.getId(), user)).thenReturn(Optional.of(transaction));
        when(categoryRepository.findByIdAndUser(category.getId(), user)).thenReturn(Optional.of(category));
        when(accountRepository.findByIdAndUser(account.getId(), user)).thenReturn(Optional.of(account));

        transactionService.update(transaction.getId(), request, user, transactionMapper);

        verify(accountService).applyBalanceChange(account, TransactionType.INCOME, BigDecimal.TEN);
        verify(accountService).applyBalanceChange(account, TransactionType.EXPENSE, BigDecimal.ONE);
    }

    @Test
    void shouldUpdateBothAccountBalancesWhenTransactionIsMovedToAnotherAccount() {
        User user = createMockUser();
        Account account1 = createMockAccount(user);
        Account account2 = createMockAccount(user);
        account2.setId(UUID.randomUUID());
        Category category = createMockCategory(user);
        Transaction transaction = createMockTransaction(account1, category);
        TransactionRequest request = createMockRequest(account2, category);
        transaction.setAmount(BigDecimal.TEN);

        when(transactionRepository.findByIdAndAccountUser(transaction.getId(), user)).thenReturn(Optional.of(transaction));
        when(categoryRepository.findByIdAndUser(category.getId(), user)).thenReturn(Optional.of(category));
        when(accountRepository.findByIdAndUser(account2.getId(), user)).thenReturn(Optional.of(account2));

        transactionService.update(transaction.getId(), request, user, transactionMapper);

        assertEquals(transaction.getAmount(), request.amount());
        verify(accountService).applyBalanceChange(account1, TransactionType.INCOME, BigDecimal.TEN);
        verify(accountService).applyBalanceChange(account2, TransactionType.EXPENSE, BigDecimal.ONE);
    }

    private User createMockUser() {
        User user = new User();
        user.setId(UUID.randomUUID());
        return user;
    }

    private Account createMockAccount(User user) {
        Account account = new Account();
        account.setId(UUID.randomUUID());
        account.setUser(user);
        account.setBalance(BigDecimal.ZERO);
        return account;
    }

    private Category createMockCategory(User user) {
        Category category = new Category();
        category.setId(UUID.randomUUID());
        category.setUser(user);
        category.setName("Mock Category");
        category.setDefault(false);
        return category;
    }

    private Transaction createMockTransaction(Account account, Category category) {
        Transaction transaction = new Transaction();
        transaction.setId(UUID.randomUUID());
        transaction.setAccount(account);
        transaction.setCategory(category);
        transaction.setAmount(BigDecimal.ONE);
        transaction.setType(TransactionType.EXPENSE);
        return transaction;
    }

    private TransactionRequest createMockRequest(Account account, Category category) {
        return new TransactionRequest(
                BigDecimal.ONE,
                LocalDate.now(),
                "",
                TransactionType.EXPENSE,
                TransactionStatus.PENDING,
                account.getId(),
                category.getId()
        );
    }

    private TransactionResponse createMockResponse(Transaction transaction) {
        return new TransactionResponse(
                transaction.getId(),
                BigDecimal.ZERO,
                LocalDate.now(),
                "",
                TransactionType.EXPENSE,
                TransactionStatus.PENDING,
                transaction.getAccount().getId(),
                transaction.getAccount().getName(),
                transaction.getCategory().getId(),
                transaction.getCategory().getName(),
                Instant.now()
        );
    }
}
