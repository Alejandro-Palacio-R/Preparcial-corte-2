package com.openbanking.finlink.model;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import java.math.BigDecimal;

@Entity
public class Account {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    private BankConnection bankConnection;

    private String name;
    private String type;
    private String currency;
    private BigDecimal balance;

    protected Account() {
    }

    public Account(BankConnection bankConnection, String name, String type, String currency, BigDecimal balance) {
        this.bankConnection = bankConnection;
        this.name = name;
        this.type = type;
        this.currency = currency;
        this.balance = balance;
    }

    public Long getId() {
        return id;
    }

    public BankConnection getBankConnection() {
        return bankConnection;
    }

    public String getName() {
        return name;
    }

    public String getType() {
        return type;
    }

    public String getCurrency() {
        return currency;
    }

    public BigDecimal getBalance() {
        return balance;
    }
}
