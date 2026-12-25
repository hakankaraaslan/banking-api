package com.banking.api.controller;

import com.banking.api.config.CurrentCustomerId;
import com.banking.api.dto.AmountRequest;
import com.banking.api.dto.TransactionResponse;
import com.banking.api.service.TransactionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping("/accounts/{accountId}/deposits")
    @ResponseStatus(HttpStatus.CREATED)
    public TransactionResponse deposit(
            @PathVariable Long accountId,
            @CurrentCustomerId Long customerId,
            @Valid @RequestBody AmountRequest request) {
        return transactionService.deposit(accountId, customerId, request.amount());
    }

    @PostMapping("/accounts/{accountId}/withdrawals")
    @ResponseStatus(HttpStatus.CREATED)
    public TransactionResponse withdraw(
            @PathVariable Long accountId,
            @CurrentCustomerId Long customerId,
            @Valid @RequestBody AmountRequest request) {
        return transactionService.withdraw(accountId, customerId, request.amount());
    }
}
