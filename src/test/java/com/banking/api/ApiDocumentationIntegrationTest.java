package com.banking.api;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;

class ApiDocumentationIntegrationTest extends IntegrationTest {

    @Test
    void documentationIsPublicAndDescribesTheApi() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/transfers'].post").exists())
                .andExpect(jsonPath("$.components.securitySchemes.bearerAuth.scheme").value("bearer"));
    }

    /** The customer id comes from the token, so the documentation must not ask for it. */
    @Test
    void customerIdIsNotDocumentedAsAParameter() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(jsonPath("$.paths['/api/accounts/{accountId}'].get.parameters", hasSize(1)))
                .andExpect(jsonPath("$.paths['/api/accounts/{accountId}'].get.parameters[0].name")
                        .value("accountId"));
    }
}
