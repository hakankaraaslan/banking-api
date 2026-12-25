package com.banking.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.http.HttpHeaders.AUTHORIZATION;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class DepositWithdrawalIntegrationTest extends IntegrationTest {

    private String token;
    private int accountId;

    @BeforeEach
    void openAccount() throws Exception {
        token = registerAndLogin();
        accountId = openAccountId(token);
    }

    @Test
    void depositIncreasesTheBalanceAndIsRecorded() throws Exception {
        moveMoney(token, accountId, "deposits", "100.50")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.type").value("DEPOSIT"))
                .andExpect(jsonPath("$.amount").value(100.50))
                .andExpect(jsonPath("$.balanceAfter").value(100.50));

        assertThat(balanceOf(accountId)).isEqualByComparingTo("100.50");
        assertThat(recordedTypes()).containsExactly("DEPOSIT");
    }

    @Test
    void withdrawalCanEmptyTheAccount() throws Exception {
        moveMoney(token, accountId, "deposits", "100.00").andExpect(status().isCreated());

        moveMoney(token, accountId, "withdrawals", "100.00")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.type").value("WITHDRAWAL"))
                .andExpect(jsonPath("$.balanceAfter").value(0.0));

        assertThat(balanceOf(accountId)).isEqualByComparingTo("0");
    }

    @Test
    void withdrawalAboveTheBalanceChangesNothing() throws Exception {
        moveMoney(token, accountId, "deposits", "100.00").andExpect(status().isCreated());

        moveMoney(token, accountId, "withdrawals", "100.01")
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.detail").value("Insufficient balance"));

        assertThat(balanceOf(accountId)).isEqualByComparingTo("100.00");
        assertThat(recordedTypes()).containsExactly("DEPOSIT");
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-5", "1.001", "1000000000000", "null"})
    void invalidAmountIsRejected(String amount) throws Exception {
        moveMoney(token, accountId, "deposits", amount)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.amount").exists());
    }

    @Test
    void strangerCannotMoveMoney() throws Exception {
        moveMoney(token, accountId, "deposits", "100.00").andExpect(status().isCreated());
        String stranger = registerAndLogin();

        moveMoney(stranger, accountId, "withdrawals", "10.00").andExpect(status().isNotFound());
        moveMoney(stranger, accountId, "deposits", "10.00").andExpect(status().isNotFound());

        assertThat(balanceOf(accountId)).isEqualByComparingTo("100.00");
    }

    @Test
    void accountWithMoneyCannotBeClosed() throws Exception {
        moveMoney(token, accountId, "deposits", "0.01").andExpect(status().isCreated());

        mockMvc.perform(post("/api/accounts/{id}/close", accountId).header(AUTHORIZATION, token))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.detail").value("Account balance must be zero before closing"));
    }

    @Test
    void closedAccountAcceptsNoDeposit() throws Exception {
        mockMvc.perform(post("/api/accounts/{id}/close", accountId).header(AUTHORIZATION, token))
                .andExpect(status().isOk());

        moveMoney(token, accountId, "deposits", "10.00")
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.detail").value("Account is closed"));
    }

    private List<String> recordedTypes() {
        return jdbcTemplate.queryForList(
                "SELECT type FROM account_transactions WHERE account_id = ? ORDER BY id", String.class, accountId);
    }
}
