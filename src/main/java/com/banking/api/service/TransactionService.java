package com.banking.api.service;

import com.banking.api.dto.TransactionResponse;
import com.banking.api.entity.Account;
import com.banking.api.entity.AccountTransaction;
import com.banking.api.entity.TransactionType;
import com.banking.api.exception.ResourceNotFoundException;
import com.banking.api.repository.AccountRepository;
import com.banking.api.repository.AccountTransactionRepository;
import java.math.BigDecimal;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Every operation that moves money. Each method is one database transaction: the balance and the
 * history row are saved together, or an exception rolls both back.
 */
@Service
public class TransactionService {

    private final AccountRepository accountRepository;
    private final AccountTransactionRepository transactionRepository;

    public TransactionService(
            AccountRepository accountRepository, AccountTransactionRepository transactionRepository) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
    }

    @Transactional
    public TransactionResponse deposit(Long accountId, Long customerId, BigDecimal amount) {
        Account account = lockOwnedAccount(accountId, customerId);
        account.deposit(amount);
        return record(new AccountTransaction(account, TransactionType.DEPOSIT, amount));
    }

    @Transactional
    public TransactionResponse withdraw(Long accountId, Long customerId, BigDecimal amount) {
        Account account = lockOwnedAccount(accountId, customerId);
        account.withdraw(amount);
        return record(new AccountTransaction(account, TransactionType.WITHDRAWAL, amount));
    }

    private Account lockOwnedAccount(Long accountId, Long customerId) {
        return accountRepository.findOwnedForUpdate(accountId, customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found"));
    }

    private TransactionResponse record(AccountTransaction transaction) {
        return TransactionResponse.from(transactionRepository.save(transaction));
    }
}
