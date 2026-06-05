package com.financeapp.account;

import com.financeapp.common.TransactionType;
import com.financeapp.user.User;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AccountService {

    private final AccountRepository accountRepository;

    public List<AccountResponse> findAll(User user, AccountMapper mapper) {
        return mapper.toResponseList(accountRepository.findAllByUser(user));
    }

    public AccountResponse findById(UUID id, User user, AccountMapper mapper) {
        Account account = findByIdAndUser(id, user);
        return mapper.toResponse(account);
    }

    public AccountResponse create(AccountRequest request, User user, AccountMapper mapper) {
        Account account = new Account();
        account.setName(request.name());
        account.setType(request.type());
        account.setUser(user);
        return mapper.toResponse(accountRepository.save(account));
    }

    public AccountResponse update(UUID id, AccountRequest request, User user, AccountMapper mapper) {
        Account account = findByIdAndUser(id, user);
        account.setName(request.name());
        account.setType(request.type());
        return mapper.toResponse(accountRepository.save(account));
    }

    public void delete(UUID id, User user) {
        Account account = findByIdAndUser(id, user);
        accountRepository.delete(account);
    }

    private Account findByIdAndUser(UUID id, User user) {
        return accountRepository.findByIdAndUser(id, user)
                .orElseThrow(() -> new EntityNotFoundException("Account not found"));
    }

    public void applyBalanceChange(Account account, TransactionType type, BigDecimal amount) {
        if (type == TransactionType.INCOME) {
            account.setBalance(account.getBalance().add(amount));
        } else {
            account.setBalance(account.getBalance().subtract(amount));
        }
        accountRepository.save(account);
    }
}