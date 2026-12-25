package com.banking.api.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.banking.api.dto.TransferRequest;
import com.banking.api.entity.Account;
import com.banking.api.exception.BusinessRuleException;
import com.banking.api.exception.ResourceNotFoundException;
import com.banking.api.repository.AccountRepository;
import com.banking.api.repository.AccountTransactionRepository;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/** The repositories are mocks, so only the logic of the service is tested here. */
@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    private static final long CUSTOMER_ID = 7L;
    private static final BigDecimal AMOUNT = new BigDecimal("40.00");

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private AccountTransactionRepository transactionRepository;

    @InjectMocks
    private TransactionService transactionService;

    @Test
    void locksTheSmallerIdFirstEvenWhenItIsTheDestination() {
        Account source = accountWithBalance("1000000000000002", "100.00");
        Account destination = accountWithBalance("1000000000000001", "0.00");
        when(accountRepository.existsByIdAndCustomerId(2L, CUSTOMER_ID)).thenReturn(true);
        when(accountRepository.findIdByAccountNumber("1000000000000001")).thenReturn(Optional.of(1L));
        when(accountRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(destination));
        when(accountRepository.findByIdForUpdate(2L)).thenReturn(Optional.of(source));
        when(transactionRepository.save(any())).thenAnswer(call -> call.getArgument(0));

        transactionService.transfer(CUSTOMER_ID, new TransferRequest(2L, "1000000000000001", AMOUNT));

        InOrder order = inOrder(accountRepository);
        order.verify(accountRepository).findByIdForUpdate(1L);
        order.verify(accountRepository).findByIdForUpdate(2L);
        assertThat(source.getBalance()).isEqualByComparingTo("60.00");
        assertThat(destination.getBalance()).isEqualByComparingTo("40.00");
    }

    @Test
    void refusedWithdrawalIsNotRecorded() {
        when(accountRepository.findOwnedForUpdate(1L, CUSTOMER_ID))
                .thenReturn(Optional.of(accountWithBalance("1000000000000001", "39.99")));

        assertThatThrownBy(() -> transactionService.withdraw(1L, CUSTOMER_ID, AMOUNT))
                .isInstanceOf(BusinessRuleException.class);
        verify(transactionRepository, never()).save(any());
    }

    @Test
    void transferFromSomebodyElsesAccountStopsBeforeAnyLock() {
        when(accountRepository.existsByIdAndCustomerId(2L, CUSTOMER_ID)).thenReturn(false);

        assertThatThrownBy(() -> transactionService.transfer(
                CUSTOMER_ID, new TransferRequest(2L, "1000000000000001", AMOUNT)))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(accountRepository, never()).findByIdForUpdate(any());
    }

    private Account accountWithBalance(String accountNumber, String balance) {
        Account account = new Account(null, accountNumber);
        account.deposit(new BigDecimal(balance));
        return account;
    }
}
