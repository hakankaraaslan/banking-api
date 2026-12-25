package com.banking.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.http.HttpHeaders.AUTHORIZATION;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TransferIntegrationTest extends IntegrationTest {

    private String sender;
    private int sourceId;
    private String sourceNumber;
    private String receiver;
    private int destinationId;
    private String destinationNumber;

    @BeforeEach
    void openAccounts() throws Exception {
        sender = registerAndLogin();
        String source = openAccount(sender);
        sourceId = JsonPath.read(source, "$.id");
        sourceNumber = JsonPath.read(source, "$.accountNumber");
        moveMoney(sender, sourceId, "deposits", "100.00").andExpect(status().isCreated());

        receiver = registerAndLogin();
        String destination = openAccount(receiver);
        destinationId = JsonPath.read(destination, "$.id");
        destinationNumber = JsonPath.read(destination, "$.accountNumber");
    }

    @Test
    void transferMovesMoneyAndIsRecordedOnBothSides() throws Exception {
        String response = transfer(sender, sourceId, destinationNumber, "30.25")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.type").value("TRANSFER_OUT"))
                .andExpect(jsonPath("$.balanceAfter").value(69.75))
                .andReturn().getResponse().getContentAsString();
        String transferId = JsonPath.read(response, "$.transferId");

        assertThat(balanceOf(sourceId)).isEqualByComparingTo("69.75");
        assertThat(balanceOf(destinationId)).isEqualByComparingTo("30.25");
        mockMvc.perform(get("/api/accounts/{id}/transactions", destinationId).header(AUTHORIZATION, receiver))
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].type").value("TRANSFER_IN"))
                .andExpect(jsonPath("$.content[0].transferId").value(transferId))
                .andExpect(jsonPath("$.content[0].counterpartyAccountNumber").value(sourceNumber));
    }

    @Test
    void transferAboveTheBalanceChangesNothing() throws Exception {
        transfer(sender, sourceId, destinationNumber, "100.01")
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.detail").value("Insufficient balance"));

        assertBalancesUnchanged();
    }

    /** The source has already been debited in memory when the destination refuses the money. */
    @Test
    void failureOnTheDestinationRollsTheSourceBack() throws Exception {
        mockMvc.perform(post("/api/accounts/{id}/close", destinationId).header(AUTHORIZATION, receiver))
                .andExpect(status().isOk());

        transfer(sender, sourceId, destinationNumber, "30.00")
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.detail").value("Account is closed"));

        assertBalancesUnchanged();
    }

    @Test
    void transferToTheSameAccountIsRejected() throws Exception {
        transfer(sender, sourceId, sourceNumber, "10.00")
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.detail").value("Source and destination accounts must be different"));
    }

    @Test
    void unknownDestinationIsRejected() throws Exception {
        transfer(sender, sourceId, "0000000000000000", "10.00")
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Destination account not found"));
    }

    @Test
    void strangerCannotSendFromAnotherCustomersAccount() throws Exception {
        transfer(receiver, sourceId, destinationNumber, "10.00").andExpect(status().isNotFound());

        assertBalancesUnchanged();
    }

    private void assertBalancesUnchanged() {
        assertThat(balanceOf(sourceId)).isEqualByComparingTo("100.00");
        assertThat(balanceOf(destinationId)).isEqualByComparingTo("0");
    }
}
