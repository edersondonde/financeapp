package com.financeapp.transfer;

import com.financeapp.common.BaseEntity;
import com.financeapp.transaction.Transaction;
import com.financeapp.user.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Getter
@Setter
@Table(name = "transfers")
public class Transfer extends BaseEntity {

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false)
    private LocalDate date;

    private String description;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "origin_transaction_id", nullable = false)
    private Transaction originTransaction;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "destination_transaction_id", nullable = false)
    private Transaction destinationTransaction;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
}