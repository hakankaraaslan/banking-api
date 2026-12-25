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

    boolean existsByIdAndCustomerId(Long id, Long customerId);

    /**
     * Returns only the id on purpose. Loading the entity here would put it in Hibernate's
     * persistence context, and the locking query below would then return that older copy.
     */
    @Query("select a.id from Account a where a.accountNumber = :accountNumber")
    Optional<Long> findIdByAccountNumber(String accountNumber);

    /**
     * SELECT ... FOR UPDATE: other transactions that want to change this row wait until the
     * current transaction ends. Must be used before every change to an account.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from Account a where a.id = :id and a.customer.id = :customerId")
    Optional<Account> findOwnedForUpdate(Long id, Long customerId);

    /** Same lock without the owner check, because a transfer may go to anybody's account. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from Account a where a.id = :id")
    Optional<Account> findByIdForUpdate(Long id);
}
