package com.banking.api.service;

import com.banking.api.dto.PageResponse;
import com.banking.api.dto.TransactionResponse;
import com.banking.api.dto.TransferRequest;
import com.banking.api.entity.Account;
import com.banking.api.entity.AccountTransaction;
import com.banking.api.entity.TransactionType;
import com.banking.api.exception.BusinessRuleException;
import com.banking.api.exception.ResourceNotFoundException;
import com.banking.api.repository.AccountRepository;
import com.banking.api.repository.AccountTransactionRepository;
import java.math.BigDecimal;
import java.util.UUID;
import org.springframework.data.domain.PageRequest;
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

    /** Returns the sender's side of the transfer. The receiver's balance is never shown to the sender. */
    @Transactional
    public TransactionResponse transfer(Long customerId, TransferRequest request) {
        Long sourceId = request.sourceAccountId();
        requireOwner(sourceId, customerId);
        Long destinationId = accountRepository.findIdByAccountNumber(request.destinationAccountNumber())
                .orElseThrow(() -> new ResourceNotFoundException("Destination account not found"));
        if (sourceId.equals(destinationId)) {
            throw new BusinessRuleException("Source and destination accounts must be different");
        }

        // Always lock the smaller id first. If A->B locked A and B->A locked B at the same time,
        // each would wait for the other forever (deadlock).
        Account source;
        Account destination;
        if (sourceId < destinationId) {
            source = lockAccount(sourceId);
            destination = lockAccount(destinationId);
        } else {
            destination = lockAccount(destinationId);
            source = lockAccount(sourceId);
        }

        BigDecimal amount = request.amount();
        source.withdraw(amount);
        destination.deposit(amount);

        UUID transferId = UUID.randomUUID();
        record(new AccountTransaction(
                destination, TransactionType.TRANSFER_IN, amount, transferId, source.getAccountNumber()));
        return record(new AccountTransaction(
                source, TransactionType.TRANSFER_OUT, amount, transferId, destination.getAccountNumber()));
    }

    @Transactional(readOnly = true)
    public PageResponse<TransactionResponse> getHistory(Long accountId, Long customerId, int page, int size) {
        requireOwner(accountId, customerId);
        return PageResponse.from(transactionRepository
                .findByAccountIdOrderByIdDesc(accountId, PageRequest.of(page, size))
                .map(TransactionResponse::from));
    }

    private void requireOwner(Long accountId, Long customerId) {
        if (!accountRepository.existsByIdAndCustomerId(accountId, customerId)) {
            throw new ResourceNotFoundException("Account not found");
        }
    }

    private Account lockAccount(Long accountId) {
        return accountRepository.findByIdForUpdate(accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found"));
    }

    private Account lockOwnedAccount(Long accountId, Long customerId) {
        return accountRepository.findOwnedForUpdate(accountId, customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found"));
    }

    private TransactionResponse record(AccountTransaction transaction) {
        return TransactionResponse.from(transactionRepository.save(transaction));
    }
}
