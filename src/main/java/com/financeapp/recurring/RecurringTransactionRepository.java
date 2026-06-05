package com.financeapp.recurring;

import com.financeapp.user.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RecurringTransactionRepository extends JpaRepository<RecurringTransaction, UUID> {

    List<RecurringTransaction> findAllByAccountUser(User user);

    Optional<RecurringTransaction> findByIdAndAccountUser(UUID id, User user);

    List<RecurringTransaction> findAllByNextOccurrenceLessThanEqual(LocalDate date);
}