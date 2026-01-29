package de.paus.banking.demo.data;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BalanceChangeRepository extends JpaRepository<BalanceChangeEntity, Long> {
    Page<BalanceChangeEntity> findAllByAccount(AccountEntity account, Pageable pageable);
}
