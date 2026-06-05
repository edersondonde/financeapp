package com.financeapp.transfer;

import com.financeapp.account.Account;
import com.financeapp.account.AccountRepository;
import com.financeapp.common.TransactionType;
import com.financeapp.transaction.Transaction;
import com.financeapp.transaction.TransactionRepository;
import com.financeapp.transaction.TransactionStatus;
import com.financeapp.user.User;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TransferService {

    private final TransferRepository transferRepository;
    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    public List<TransferResponse> findAll(User user, TransferMapper mapper) {
        return mapper.toResponseList(transferRepository.findAllByUser(user));
    }

    public TransferResponse findById(UUID id, User user, TransferMapper mapper) {
        return mapper.toResponse(findByIdAndUser(id, user));
    }

    @Transactional
    public TransferResponse create(TransferRequest request, User user, TransferMapper mapper) {
        if (request.originAccountId().equals(request.destinationAccountId())) {
            throw new IllegalArgumentException("Origin and destination accounts must be different");
        }

        Account origin = findAccountByIdAndUser(request.originAccountId(), user);
        Account destination = findAccountByIdAndUser(request.destinationAccountId(), user);

        origin.setBalance(origin.getBalance().subtract(request.amount()));
        destination.setBalance(destination.getBalance().add(request.amount()));
        accountRepository.save(origin);
        accountRepository.save(destination);

        Transaction originTransaction = buildTransaction(origin, request.amount(),
                TransactionType.EXPENSE, request.date(), request.description());
        Transaction destinationTransaction = buildTransaction(destination, request.amount(),
                TransactionType.INCOME, request.date(), request.description());
        transactionRepository.save(originTransaction);
        transactionRepository.save(destinationTransaction);

        Transfer transfer = new Transfer();
        transfer.setAmount(request.amount());
        transfer.setDate(request.date());
        transfer.setDescription(request.description());
        transfer.setOriginTransaction(originTransaction);
        transfer.setDestinationTransaction(destinationTransaction);
        transfer.setUser(user);

        return mapper.toResponse(transferRepository.save(transfer));
    }

    @Transactional
    public void delete(UUID id, User user) {
        Transfer transfer = findByIdAndUser(id, user);

        Account origin = transfer.getOriginTransaction().getAccount();
        Account destination = transfer.getDestinationTransaction().getAccount();

        origin.setBalance(origin.getBalance().add(transfer.getAmount()));
        destination.setBalance(destination.getBalance().subtract(transfer.getAmount()));
        accountRepository.save(origin);
        accountRepository.save(destination);

        transferRepository.delete(transfer);
        transactionRepository.delete(transfer.getOriginTransaction());
        transactionRepository.delete(transfer.getDestinationTransaction());
    }

    private Transaction buildTransaction(Account account, BigDecimal amount,
                                         TransactionType type, LocalDate date, String description) {
        Transaction transaction = new Transaction();
        transaction.setAccount(account);
        transaction.setAmount(amount);
        transaction.setType(type);
        transaction.setDate(date);
        transaction.setDescription(description);
        transaction.setStatus(TransactionStatus.COMPLETED);
        return transaction;
    }

    private Transfer findByIdAndUser(UUID id, User user) {
        return transferRepository.findByIdAndUser(id, user)
                .orElseThrow(() -> new EntityNotFoundException("Transfer not found"));
    }

    private Account findAccountByIdAndUser(UUID accountId, User user) {
        return accountRepository.findByIdAndUser(accountId, user)
                .orElseThrow(() -> new EntityNotFoundException("Account not found"));
    }
}