package de.paus.banking.demo.data;


import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "accounts")
public class AccountEntity {

    @Id
    @GeneratedValue
    @SuppressWarnings("unused")
    public Long id;

    @Column(unique = true, length = 32, nullable = false)
    public String number;

    @Column(nullable = false, precision = 19, scale = 2)
    public BigDecimal balance;
}
