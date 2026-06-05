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
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final AccountService accountService;
    private final TransactionRepository transactionRepository;
    private final TransferRepository transferRepository;
    private final AccountRepository accountRepository;
    private final CategoryRepository categoryRepository;

    public List<TransactionResponse> findAll(User user, TransactionMapper mapper) {
        return mapper.toResponseList(transactionRepository.findAllByAccountUser(user));
    }

    public TransactionResponse findById(UUID id, User user, TransactionMapper mapper) {
        return mapper.toResponse(findByIdAndUser(id, user));
    }

    @Transactional
    public TransactionResponse create(TransactionRequest request, User user, TransactionMapper mapper) {
        Account account = findAccountByIdAndUser(request.accountId(), user);
        Category category = findCategoryByIdAndUser(request.categoryId(), user);

        Transaction transaction = new Transaction();
        transaction.setAmount(request.amount());
        transaction.setDate(request.date());
        transaction.setDescription(request.description());
        transaction.setType(request.type());
        transaction.setStatus(request.status());
        transaction.setAccount(account);
        transaction.setCategory(category);

        accountService.applyBalanceChange(account, request.type(), request.amount());

        return mapper.toResponse(transactionRepository.save(transaction));
    }

    @Transactional
    public TransactionResponse update(UUID id, TransactionRequest request, User user, TransactionMapper mapper) {
        Transaction transaction = findByIdAndUser(id, user);
        Account oldAccount = transaction.getAccount();
        Category category = findCategoryByIdAndUser(request.categoryId(), user);
        Account newAccount = findAccountByIdAndUser(request.accountId(), user);

        // reverte o efeito da transação antiga
        accountService.applyBalanceChange(oldAccount, transaction.getType().reverse(), transaction.getAmount());

        // se mudou de conta, salva a conta antiga
        if (!oldAccount.getId().equals(newAccount.getId())) {
            accountRepository.save(oldAccount);
        }

        transaction.setAmount(request.amount());
        transaction.setDate(request.date());
        transaction.setDescription(request.description());
        transaction.setType(request.type());
        transaction.setStatus(request.status());
        transaction.setAccount(newAccount);
        transaction.setCategory(category);

        accountService.applyBalanceChange(newAccount, request.type(), request.amount());

        return mapper.toResponse(transactionRepository.save(transaction));
    }

    @Transactional
    public void delete(UUID id, User user) {
        Transaction transaction = findByIdAndUser(id, user);

        if (transferRepository.existsByOriginTransactionOrDestinationTransaction(transaction, transaction)) {
            throw new IllegalStateException("Cannot delete a transaction that belongs to a transfer. Delete the transfer instead.");
        }

        Account account = transaction.getAccount();

        accountService.applyBalanceChange(account, transaction.getType().reverse(), transaction.getAmount());
        accountRepository.save(account);
        transactionRepository.delete(transaction);
    }

    private void updateBalance(Account account, TransactionType type, BigDecimal amount) {
        if (type == TransactionType.INCOME) {
            account.setBalance(account.getBalance().add(amount));
        } else {
            account.setBalance(account.getBalance().subtract(amount));
        }
        accountRepository.save(account);
    }

    private void reverseBalance(Account account, TransactionType type, BigDecimal amount) {
        if (type == TransactionType.INCOME) {
            account.setBalance(account.getBalance().subtract(amount));
        } else {
            account.setBalance(account.getBalance().add(amount));
        }
    }

    private Transaction findByIdAndUser(UUID id, User user) {
        return transactionRepository.findByIdAndAccountUser(id, user)
                .orElseThrow(() -> new EntityNotFoundException("Transaction not found"));
    }

    private Account findAccountByIdAndUser(UUID accountId, User user) {
        return accountRepository.findByIdAndUser(accountId, user)
                .orElseThrow(() -> new EntityNotFoundException("Account not found"));
    }

    private Category findCategoryByIdAndUser(UUID categoryId, User user) {
        return categoryRepository.findByIdAndUser(categoryId, user)
                .orElseThrow(() -> new EntityNotFoundException("Category not found"));
    }
}