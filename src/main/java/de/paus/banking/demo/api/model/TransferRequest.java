package de.paus.banking.demo.api.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import org.hibernate.validator.constraints.Length;

import java.math.BigDecimal;

@Schema(description = "A request to transfer money between accounts")
public class TransferRequest {
    @Schema(description = "Account number to transfer money to")
    @NotNull
    @Length(min = 4, max = 24)
    public String targetNumber;

    @Schema(description = "Amount of money to transfer between the accounts", example = "456.99")
    @NotNull
    @DecimalMin(value = "0.01", message = "Only positive amounts can be withdrawn")
    @DecimalMax(value = "100000000000.00", message = "Maximum value for transactions exceeded")
    @Digits(integer = 17, fraction = 2)
    public BigDecimal amount;
}
