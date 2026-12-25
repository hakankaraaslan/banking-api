package com.banking.api;

import static org.springframework.http.HttpHeaders.AUTHORIZATION;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import java.math.BigDecimal;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/** Base class: full application context, HTTP calls through MockMvc, real PostgreSQL. */
@SpringBootTest(properties = "jwt.secret=test-only-secret-with-at-least-32-characters")
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
abstract class IntegrationTest {

    protected static final String PASSWORD = "correct-password";

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected JdbcTemplate jdbcTemplate;

    protected String uniqueEmail() {
        return "ada-" + UUID.randomUUID() + "@example.com";
    }

    /** Registers a customer and returns the generated email. */
    protected String registerCustomer() throws Exception {
        String email = uniqueEmail();
        mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"firstName": "Ada", "lastName": "Lovelace", "email": "%s", "password": "%s"}
                                """.formatted(email, PASSWORD)))
                .andExpect(status().isCreated());
        return email;
    }

    /** Returns the value for the Authorization header. */
    protected String login(String email) throws Exception {
        String body = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email": "%s", "password": "%s"}
                                """.formatted(email, PASSWORD)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return "Bearer " + JsonPath.read(body, "$.accessToken");
    }

    protected String registerAndLogin() throws Exception {
        return login(registerCustomer());
    }

    /** Opens an account and returns its response body, to be read with JsonPath. */
    protected String openAccount(String token) throws Exception {
        return mockMvc.perform(post("/api/accounts").header(AUTHORIZATION, token))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
    }

    protected int openAccountId(String token) throws Exception {
        return JsonPath.read(openAccount(token), "$.id");
    }

    /** Sends a deposit or a withdrawal. */
    protected ResultActions moveMoney(String token, int accountId, String operation, String amount) throws Exception {
        return mockMvc.perform(post("/api/accounts/{id}/{operation}", accountId, operation)
                .header(AUTHORIZATION, token)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"amount\": %s}".formatted(amount)));
    }

    protected ResultActions transfer(
            String token, int sourceAccountId, String destinationAccountNumber, String amount) throws Exception {
        return mockMvc.perform(post("/api/transfers")
                .header(AUTHORIZATION, token)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"sourceAccountId": %d, "destinationAccountNumber": "%s", "amount": %s}
                        """.formatted(sourceAccountId, destinationAccountNumber, amount)));
    }

    protected BigDecimal balanceOf(int accountId) {
        return jdbcTemplate.queryForObject("SELECT balance FROM accounts WHERE id = ?", BigDecimal.class, accountId);
    }
}
