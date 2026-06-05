package com.financeapp.transaction;

import com.financeapp.category.Category;
import com.financeapp.recurring.RecurringTransaction;
import com.financeapp.user.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, UUID> {

    List<Transaction> findAllByAccountUser(User user);

    Optional<Transaction> findByIdAndAccountUser(UUID id, User user);

    List<Transaction> findByRecurringTransaction(RecurringTransaction recurring);

    List<Transaction> findByRecurringTransactionAndStatus(RecurringTransaction recurring, TransactionStatus status);

    @Modifying
    @Query("UPDATE Transaction t SET t.category = :defaultCategory WHERE t.category = :category")
    void updateCategory(@Param("category") Category category,
                        @Param("defaultCategory") Category defaultCategory);

    @Modifying
    @Query("DELETE FROM Transaction t WHERE t.recurringTransaction = :recurring AND t.status = :status")
    void deleteByRecurringTransactionAndStatus(@Param("recurring") RecurringTransaction recurring,
                                               @Param("status") TransactionStatus status);
}