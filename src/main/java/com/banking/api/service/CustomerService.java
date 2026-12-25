package com.banking.api.service;

import com.banking.api.dto.CustomerResponse;
import com.banking.api.dto.RegisterCustomerRequest;
import com.banking.api.dto.UpdateCustomerRequest;
import com.banking.api.entity.Customer;
import com.banking.api.exception.EmailAlreadyUsedException;
import com.banking.api.exception.ResourceNotFoundException;
import com.banking.api.repository.CustomerRepository;
import java.util.Locale;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;

    public CustomerService(CustomerRepository customerRepository, PasswordEncoder passwordEncoder) {
        this.customerRepository = customerRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public CustomerResponse register(RegisterCustomerRequest request) {
        String email = normalizeEmail(request.email());
        if (customerRepository.existsByEmail(email)) {
            throw new EmailAlreadyUsedException();
        }
        Customer customer = new Customer(
                request.firstName(), request.lastName(), email, passwordEncoder.encode(request.password()));
        return CustomerResponse.from(customerRepository.save(customer));
    }

    @Transactional(readOnly = true)
    public CustomerResponse getById(Long customerId) {
        return CustomerResponse.from(findCustomer(customerId));
    }

    /** No save() call: Hibernate writes changes to a loaded entity when the transaction commits. */
    @Transactional
    public CustomerResponse update(Long customerId, UpdateCustomerRequest request) {
        Customer customer = findCustomer(customerId);
        customer.rename(request.firstName(), request.lastName());
        return CustomerResponse.from(customer);
    }

    private Customer findCustomer(Long customerId) {
        return customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
    }

    /** Locale.ROOT matters: with a Turkish locale "I" would become "ı". */
    static String normalizeEmail(String email) {
        return email.toLowerCase(Locale.ROOT);
    }
}
