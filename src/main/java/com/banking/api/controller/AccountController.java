package com.banking.api.controller;

import com.banking.api.config.CurrentCustomerId;
import com.banking.api.dto.AccountResponse;
import com.banking.api.service.AccountService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AccountResponse open(@CurrentCustomerId Long customerId) {
        return accountService.open(customerId);
    }

    @GetMapping
    public List<AccountResponse> getAll(@CurrentCustomerId Long customerId) {
        return accountService.getAll(customerId);
    }

    @GetMapping("/{accountId}")
    public AccountResponse getById(@PathVariable Long accountId, @CurrentCustomerId Long customerId) {
        return accountService.getById(accountId, customerId);
    }

    @PostMapping("/{accountId}/close")
    public AccountResponse close(@PathVariable Long accountId, @CurrentCustomerId Long customerId) {
        return accountService.close(accountId, customerId);
    }
}
