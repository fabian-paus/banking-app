package de.paus.banking.demo.api.model;

import de.paus.banking.demo.data.AccountEntity;

public class AccountReference {
    public String number;

    // Link to account details including the balance
    public String details;

    public static AccountReference from(AccountEntity entity) {
        AccountReference result = new AccountReference();

        result.number = entity.number;
        result.details = "/api/accounts/" + result.number;

        return result;
    }
}
