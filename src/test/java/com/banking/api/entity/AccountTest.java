package com.banking.api.entity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.banking.api.exception.BusinessRuleException;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

/** Plain unit test: no Spring, no database, no mocks. */
class AccountTest {

    private final Account account = new Account(null, "1234567890123456");

    @Test
    void addsAndSubtractsExactly() {
        account.deposit(new BigDecimal("0.10"));
        account.deposit(new BigDecimal("0.20"));

        // With double this would be 0.30000000000000004
        assertThat(account.getBalance()).isEqualByComparingTo("0.30");
    }

    /** 10.0 and 10.00 are the same amount although equals() says otherwise. */
    @Test
    void wholeBalanceCanBeWithdrawnWhateverTheScale() {
        account.deposit(new BigDecimal("10.00"));

        account.withdraw(new BigDecimal("10.0"));

        assertThat(account.getBalance()).isEqualByComparingTo("0");
    }

    @Test
    void refusedWithdrawalLeavesTheBalanceAlone() {
        account.deposit(new BigDecimal("10.00"));

        assertThatThrownBy(() -> account.withdraw(new BigDecimal("10.01")))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("Insufficient balance");
        assertThat(account.getBalance()).isEqualByComparingTo("10.00");
    }

    @Test
    void closedAccountRefusesEveryOperation() {
        account.close();

        assertThatThrownBy(() -> account.deposit(BigDecimal.ONE)).hasMessage("Account is closed");
        assertThatThrownBy(() -> account.withdraw(BigDecimal.ONE)).hasMessage("Account is closed");
        assertThatThrownBy(account::close).hasMessage("Account is closed");
    }
}
