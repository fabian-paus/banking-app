package de.paus.banking.demo.api.model;

import de.paus.banking.demo.data.AccountEntity;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "A reference to an existing account")
public class AccountReference {
    public String number;

    @Schema(description = "Link to account details including the balance")
    public String details;

    public static AccountReference from(AccountEntity entity) {
        AccountReference result = new AccountReference();

        result.number = entity.number;
        result.details = "/api/accounts/" + result.number;

        return result;
    }
}
