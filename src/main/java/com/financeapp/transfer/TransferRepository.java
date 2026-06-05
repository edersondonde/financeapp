package com.financeapp.transfer;

import com.financeapp.transaction.Transaction;
import com.financeapp.user.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface TransferRepository extends JpaRepository<Transfer, UUID> {

    List<Transfer> findAllByUser(User user);

    Optional<Transfer> findByIdAndUser(UUID id, User user);

    boolean existsByOriginTransactionOrDestinationTransaction(Transaction origin, Transaction destination);

}