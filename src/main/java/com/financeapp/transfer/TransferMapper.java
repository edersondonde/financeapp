package com.financeapp.transfer;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface TransferMapper {

    @Mapping(source = "originTransaction.account.id", target = "originAccountId")
    @Mapping(source = "originTransaction.account.name", target = "originAccountName")
    @Mapping(source = "destinationTransaction.account.id", target = "destinationAccountId")
    @Mapping(source = "destinationTransaction.account.name", target = "destinationAccountName")
    TransferResponse toResponse(Transfer transfer);

    List<TransferResponse> toResponseList(List<Transfer> transfers);
}