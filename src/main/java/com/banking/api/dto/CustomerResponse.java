package com.banking.api.dto;

import com.banking.api.entity.Customer;
import java.time.Instant;

public record CustomerResponse(Long id, String firstName, String lastName, String email, Instant createdAt) {

    public static CustomerResponse from(Customer customer) {
        return new CustomerResponse(
                customer.getId(),
                customer.getFirstName(),
                customer.getLastName(),
                customer.getEmail(),
                customer.getCreatedAt());
    }
}
