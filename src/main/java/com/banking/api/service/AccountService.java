package com.banking.api.service;

import com.banking.api.dto.AccountResponse;
import com.banking.api.entity.Account;
import com.banking.api.entity.Customer;
import com.banking.api.exception.ResourceNotFoundException;
import com.banking.api.repository.AccountRepository;
import com.banking.api.repository.CustomerRepository;
import java.security.SecureRandom;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AccountService {

    private static final long SMALLEST_ACCOUNT_NUMBER = 1_000_000_000_000_000L;
    private static final long LARGEST_ACCOUNT_NUMBER = 9_999_999_999_999_999L;

    private final AccountRepository accountRepository;
    private final CustomerRepository customerRepository;
    private final SecureRandom random = new SecureRandom();

    public AccountService(AccountRepository accountRepository, CustomerRepository customerRepository) {
        this.accountRepository = accountRepository;
        this.customerRepository = customerRepository;
    }

    @Transactional
    public AccountResponse open(Long customerId) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
        Account account = new Account(customer, generateAccountNumber());
        return AccountResponse.from(accountRepository.save(account));
    }

    @Transactional(readOnly = true)
    public List<AccountResponse> getAll(Long customerId) {
        return accountRepository.findByCustomerIdOrderById(customerId).stream()
                .map(AccountResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public AccountResponse getById(Long accountId, Long customerId) {
        return accountRepository.findByIdAndCustomerId(accountId, customerId)
                .map(AccountResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found"));
    }

    /** Accounts are closed, never deleted, because their transaction history must stay. */
    @Transactional
    public AccountResponse close(Long accountId, Long customerId) {
        Account account = accountRepository.findOwnedForUpdate(accountId, customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found"));
        account.close();
        return AccountResponse.from(account);
    }

    /** A duplicate is extremely unlikely, and the UNIQUE constraint would reject it. */
    private String generateAccountNumber() {
        return Long.toString(random.nextLong(SMALLEST_ACCOUNT_NUMBER, LARGEST_ACCOUNT_NUMBER + 1));
    }
}
