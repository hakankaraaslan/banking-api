package com.banking.api.entity;

import com.banking.api.exception.BusinessRuleException;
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

/**
 * A bank account. There is no setBalance(): the balance changes only through methods that check
 * the rules, so no service can bypass them.
 */
@Entity
@Table(name = "accounts")
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** LAZY: the customer row is read only if it is really used. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    private String accountNumber;
    private BigDecimal balance;

    /** STRING: with the default (ORDINAL), reordering the enum would change stored data. */
    @Enumerated(EnumType.STRING)
    private AccountStatus status;

    private Instant createdAt;

    /** Required by JPA. */
    protected Account() {
    }

    public Account(Customer customer, String accountNumber) {
        this.customer = customer;
        this.accountNumber = accountNumber;
        this.balance = BigDecimal.ZERO;
        this.status = AccountStatus.ACTIVE;
        this.createdAt = Instant.now();
    }

    public void deposit(BigDecimal amount) {
        requireActive();
        balance = balance.add(amount);
    }

    public void withdraw(BigDecimal amount) {
        requireActive();
        // compareTo, not equals: for BigDecimal, 1.0 and 1.00 are not equal
        if (balance.compareTo(amount) < 0) {
            throw new BusinessRuleException("Insufficient balance");
        }
        balance = balance.subtract(amount);
    }

    public void close() {
        requireActive();
        if (balance.signum() != 0) {
            throw new BusinessRuleException("Account balance must be zero before closing");
        }
        status = AccountStatus.CLOSED;
    }

    private void requireActive() {
        if (status != AccountStatus.ACTIVE) {
            throw new BusinessRuleException("Account is closed");
        }
    }

    public Long getId() {
        return id;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public AccountStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
