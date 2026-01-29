package de.paus.banking.demo.api.model;

import de.paus.banking.demo.data.AccountEntity;

import java.util.ArrayList;
import java.util.List;

public class AccountReferenceList {
    public final List<AccountReference> accounts = new ArrayList<>();

    public static AccountReferenceList from(List<AccountEntity> entities) {
        AccountReferenceList result = new AccountReferenceList();
        for (AccountEntity entity : entities) {
            result.accounts.add(AccountReference.from(entity));
        }
        return result;
    }
}
