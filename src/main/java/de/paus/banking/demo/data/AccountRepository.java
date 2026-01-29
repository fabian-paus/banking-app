package de.paus.banking.demo.data;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountRepository extends JpaRepository<AccountEntity, Long> {
    AccountEntity findAccountEntityByNumber(String number);
}
