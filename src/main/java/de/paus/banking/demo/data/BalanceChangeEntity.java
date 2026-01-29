package de.paus.banking.demo.data;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "balance_changes",
        indexes = {
            @Index(columnList = "account_id, timestamp DESC"),
        }
)
public class BalanceChangeEntity {
    @Id
    @GeneratedValue
    public Long id;

    @ManyToOne()
    public AccountEntity account;

    @Column(length = 8, nullable = false)
    public String type;

    @Column(nullable = false, precision = 19, scale = 2)
    public BigDecimal amount;

    @Column(nullable = false)
    public OffsetDateTime timestamp;
}
