package com.financeapp.common;

public enum TransactionType {
    INCOME,
    EXPENSE;

    public TransactionType reverse() {
        return this == INCOME ? EXPENSE : INCOME;
    }
}