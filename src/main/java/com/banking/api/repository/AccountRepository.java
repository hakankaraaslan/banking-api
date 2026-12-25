package com.banking.api.repository;

import com.banking.api.entity.Account;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

public interface AccountRepository extends JpaRepository<Account, Long> {

    List<Account> findByCustomerIdOrderById(Long customerId);

    Optional<Account> findByIdAndCustomerId(Long id, Long customerId);

    /**
     * SELECT ... FOR UPDATE: other transactions that want to change this row wait until the
     * current transaction ends. Must be used before every change to an account.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from Account a where a.id = :id and a.customer.id = :customerId")
    Optional<Account> findOwnedForUpdate(Long id, Long customerId);
}
