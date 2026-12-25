package com.banking.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.Test;

/** These tests fail if the row locks are removed from AccountRepository. */
class ConcurrencyIntegrationTest extends IntegrationTest {

    @Test
    void simultaneousWithdrawalsCannotOverdrawTheAccount() throws Exception {
        String token = registerAndLogin();
        int accountId = openAccountId(token);
        moveMoney(token, accountId, "deposits", "100.00").andExpect(status().isCreated());

        List<Integer> statuses = runAtTheSameTime(Collections.nCopies(10,
                () -> moveMoney(token, accountId, "withdrawals", "30.00").andReturn().getResponse().getStatus()));

        assertThat(statuses).filteredOn(status -> status == 201).hasSize(3);
        assertThat(statuses).filteredOn(status -> status == 422).hasSize(7);
        assertThat(balanceOf(accountId)).isEqualByComparingTo("10.00");
    }

    /** Without a fixed lock order, A to B and B to A would wait for each other (deadlock). */
    @Test
    void transfersInOppositeDirectionsAllSucceed() throws Exception {
        String token = registerAndLogin();
        String first = openAccount(token);
        String second = openAccount(token);
        int firstId = JsonPath.read(first, "$.id");
        int secondId = JsonPath.read(second, "$.id");
        String firstNumber = JsonPath.read(first, "$.accountNumber");
        String secondNumber = JsonPath.read(second, "$.accountNumber");
        moveMoney(token, firstId, "deposits", "100.00").andExpect(status().isCreated());
        moveMoney(token, secondId, "deposits", "100.00").andExpect(status().isCreated());

        List<Callable<Integer>> transfers = new ArrayList<>();
        for (int i = 0; i < 20; i++) {
            transfers.add(() -> transfer(token, firstId, secondNumber, "1.00").andReturn().getResponse().getStatus());
            transfers.add(() -> transfer(token, secondId, firstNumber, "1.00").andReturn().getResponse().getStatus());
        }
        List<Integer> statuses = runAtTheSameTime(transfers);

        assertThat(statuses).hasSize(40).containsOnly(201);
        assertThat(balanceOf(firstId)).isEqualByComparingTo("100.00");
        assertThat(balanceOf(secondId)).isEqualByComparingTo("100.00");
    }

    private List<Integer> runAtTheSameTime(List<Callable<Integer>> requests) throws Exception {
        try (ExecutorService executor = Executors.newFixedThreadPool(10)) {
            List<Integer> statuses = new ArrayList<>();
            for (Future<Integer> future : executor.invokeAll(requests)) {
                statuses.add(future.get());
            }
            return statuses;
        }
    }
}
