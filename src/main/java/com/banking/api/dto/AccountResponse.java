package com.banking.api.dto;

import com.banking.api.entity.Account;
import com.banking.api.entity.AccountStatus;
import java.math.BigDecimal;
import java.time.Instant;

public record AccountResponse(
        Long id, String accountNumber, BigDecimal balance, AccountStatus status, Instant createdAt) {

    public static AccountResponse from(Account account) {
        return new AccountResponse(
                account.getId(),
                account.getAccountNumber(),
                account.getBalance(),
                account.getStatus(),
                account.getCreatedAt());
    }
}
