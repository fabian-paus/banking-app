package de.paus.banking.demo.api.model;

import de.paus.banking.demo.data.AccountEntity;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

@Schema(description = "An account and its current balance")
public class Account {
    @Schema(description = "The account number uniquely identifies an account")
    public String number;

    @Schema(description = "The current balance in the account")
    public BigDecimal balance;

    // Should we store the currency?

    public static Account from(AccountEntity entity) {
        Account result = new Account();
        result.number = entity.number;
        result.balance = entity.balance;
        return result;
    }
}
