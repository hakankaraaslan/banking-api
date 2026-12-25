package com.banking.api;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.http.HttpHeaders.AUTHORIZATION;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TransactionHistoryIntegrationTest extends IntegrationTest {

    private String token;
    private int accountId;

    @BeforeEach
    void makeThreeDeposits() throws Exception {
        token = registerAndLogin();
        accountId = openAccountId(token);
        for (String amount : new String[] {"1.00", "2.00", "3.00"}) {
            moveMoney(token, accountId, "deposits", amount).andExpect(status().isCreated());
        }
    }

    @Test
    void historyIsPagedWithTheNewestFirst() throws Exception {
        mockMvc.perform(get("/api/accounts/{id}/transactions?page=0&size=2", accountId).header(AUTHORIZATION, token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.content[0].amount").value(3.0))
                .andExpect(jsonPath("$.content[1].amount").value(2.0))
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.totalPages").value(2));
    }

    @Test
    void pageSizeIsLimited() throws Exception {
        mockMvc.perform(get("/api/accounts/{id}/transactions?size=101", accountId).header(AUTHORIZATION, token))
                .andExpect(status().isBadRequest());
    }

    @Test
    void strangerCannotReadTheHistory() throws Exception {
        mockMvc.perform(get("/api/accounts/{id}/transactions", accountId).header(AUTHORIZATION, registerAndLogin()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Account not found"));
    }
}
