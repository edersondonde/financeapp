package com.financeapp.recurring;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface RecurringTransactionMapper {

    @Mapping(source = "account.id", target = "accountId")
    @Mapping(source = "account.name", target = "accountName")
    @Mapping(source = "category.id", target = "categoryId")
    @Mapping(source = "category.name", target = "categoryName")
    RecurringTransactionResponse toResponse(RecurringTransaction recurringTransaction);

    List<RecurringTransactionResponse> toResponseList(List<RecurringTransaction> recurringTransactions);
}