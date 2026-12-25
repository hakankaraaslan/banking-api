package com.banking.api.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

/** The sender knows the receiver's account number, not the internal id of the account. */
public record TransferRequest(
        @NotNull Long sourceAccountId,
        @NotBlank String destinationAccountNumber,
        @NotNull @Positive @Digits(integer = 12, fraction = 2) BigDecimal amount) {
}
