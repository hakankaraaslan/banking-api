package com.banking.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.ResultActions;

class CustomerRegistrationIntegrationTest extends IntegrationTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void registersCustomerWithoutReturningThePassword() throws Exception {
        String email = uniqueEmail();

        register("Ada", email, "correct-password")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.firstName").value("Ada"))
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.passwordHash").doesNotExist());
    }

    @Test
    void storesThePasswordAsBcryptHash() throws Exception {
        String email = uniqueEmail();

        register("Ada", email, "correct-password").andExpect(status().isCreated());

        String stored = jdbcTemplate.queryForObject(
                "SELECT password_hash FROM customers WHERE email = ?", String.class, email);
        assertThat(stored).startsWith("$2").doesNotContain("correct-password");
    }

    @Test
    void rejectsEmailThatDiffersOnlyInCase() throws Exception {
        String email = uniqueEmail();
        register("Ada", email, "correct-password").andExpect(status().isCreated());

        register("Ada", email.toUpperCase(), "correct-password")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Email is already in use"));
    }

    @Test
    void reportsEveryInvalidField() throws Exception {
        register("", "not-an-email", "short")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.firstName").exists())
                .andExpect(jsonPath("$.errors.email").exists())
                .andExpect(jsonPath("$.errors.password").exists());
    }

    /** BCrypt accepts at most 72 bytes, and "ş" takes two bytes in UTF-8. */
    @Test
    void rejectsPasswordLongerThan72Bytes() throws Exception {
        register("Ada", uniqueEmail(), "ş".repeat(40)).andExpect(status().isBadRequest());
    }

    private ResultActions register(String firstName, String email, String password) throws Exception {
        return mockMvc.perform(post("/api/customers")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"firstName": "%s", "lastName": "Lovelace", "email": "%s", "password": "%s"}
                        """.formatted(firstName, email, password)));
    }

    private String uniqueEmail() {
        return "ada-" + UUID.randomUUID() + "@example.com";
    }
}
