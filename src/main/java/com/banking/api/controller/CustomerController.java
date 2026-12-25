package com.banking.api.controller;

import com.banking.api.config.CurrentCustomerId;
import com.banking.api.dto.CustomerResponse;
import com.banking.api.dto.RegisterCustomerRequest;
import com.banking.api.dto.UpdateCustomerRequest;
import com.banking.api.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CustomerResponse register(@Valid @RequestBody RegisterCustomerRequest request) {
        return customerService.register(request);
    }

    @GetMapping("/me")
    public CustomerResponse getProfile(@CurrentCustomerId Long customerId) {
        return customerService.getById(customerId);
    }

    @PutMapping("/me")
    public CustomerResponse updateProfile(
            @CurrentCustomerId Long customerId, @Valid @RequestBody UpdateCustomerRequest request) {
        return customerService.update(customerId, request);
    }
}
