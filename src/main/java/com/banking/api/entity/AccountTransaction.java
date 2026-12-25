package com.banking.api.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import org.hibernate.annotations.Immutable;

/**
 * One line of an account's history. Never changed or deleted: a mistake is corrected with a new
 * transaction. @Immutable makes Hibernate ignore changes to an existing row.
 */
@Entity
@Immutable
@Table(name = "account_transactions")
public class AccountTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id")
    private Account account;

    @Enumerated(EnumType.STRING)
    private TransactionType type;

    private BigDecimal amount;
    private BigDecimal balanceAfter;

    /** Same value on both rows of a transfer. Null for deposits and withdrawals. */
    private UUID transferId;

    /** The other side of a transfer. Null for deposits and withdrawals. */
    private String counterpartyAccountNumber;

    private Instant createdAt;

    /** Required by JPA. */
    protected AccountTransaction() {
    }

    /** For deposits and withdrawals. Call it after the balance has changed. */
    public AccountTransaction(Account account, TransactionType type, BigDecimal amount) {
        this(account, type, amount, null, null);
    }

    /** For one side of a transfer. Call it after the balance has changed. */
    public AccountTransaction(
            Account account,
            TransactionType type,
            BigDecimal amount,
            UUID transferId,
            String counterpartyAccountNumber) {
        this.account = account;
        this.type = type;
        this.amount = amount;
        this.balanceAfter = account.getBalance();
        this.transferId = transferId;
        this.counterpartyAccountNumber = counterpartyAccountNumber;
        this.createdAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public TransactionType getType() {
        return type;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public BigDecimal getBalanceAfter() {
        return balanceAfter;
    }

    public UUID getTransferId() {
        return transferId;
    }

    public String getCounterpartyAccountNumber() {
        return counterpartyAccountNumber;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
