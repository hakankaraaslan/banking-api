package com.banking.api.dto;

import com.banking.api.entity.AccountTransaction;
import com.banking.api.entity.TransactionType;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record TransactionResponse(
        Long id,
        TransactionType type,
        BigDecimal amount,
        BigDecimal balanceAfter,
        UUID transferId,
        String counterpartyAccountNumber,
        Instant createdAt) {

    public static TransactionResponse from(AccountTransaction transaction) {
        return new TransactionResponse(
                transaction.getId(),
                transaction.getType(),
                transaction.getAmount(),
                transaction.getBalanceAfter(),
                transaction.getTransferId(),
                transaction.getCounterpartyAccountNumber(),
                transaction.getCreatedAt());
    }
}
