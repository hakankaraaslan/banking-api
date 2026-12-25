package com.banking.api;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.matchesPattern;
import static org.springframework.http.HttpHeaders.AUTHORIZATION;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;

class AccountIntegrationTest extends IntegrationTest {

    @Test
    void newAccountIsActiveAndEmpty() throws Exception {
        mockMvc.perform(post("/api/accounts").header(AUTHORIZATION, registerAndLogin()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accountNumber").value(matchesPattern("\\d{16}")))
                .andExpect(jsonPath("$.balance").value(0.0))
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    void listContainsOnlyOwnAccounts() throws Exception {
        String owner = registerAndLogin();
        int accountId = openAccountId(owner);
        openAccountId(registerAndLogin());

        mockMvc.perform(get("/api/accounts").header(AUTHORIZATION, owner))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(accountId));
    }

    /** 404 instead of 403: the answer does not reveal that the account exists. */
    @Test
    void accountOfAnotherCustomerLooksLikeAMissingAccount() throws Exception {
        int accountId = openAccountId(registerAndLogin());
        String stranger = registerAndLogin();

        mockMvc.perform(get("/api/accounts/{id}", accountId).header(AUTHORIZATION, stranger))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Account not found"));
        mockMvc.perform(post("/api/accounts/{id}/close", accountId).header(AUTHORIZATION, stranger))
                .andExpect(status().isNotFound());
    }

    @Test
    void emptyAccountCanBeClosedOnce() throws Exception {
        String token = registerAndLogin();
        int accountId = openAccountId(token);

        mockMvc.perform(post("/api/accounts/{id}/close", accountId).header(AUTHORIZATION, token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CLOSED"));
        mockMvc.perform(post("/api/accounts/{id}/close", accountId).header(AUTHORIZATION, token))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.detail").value("Account is closed"));
    }
}
