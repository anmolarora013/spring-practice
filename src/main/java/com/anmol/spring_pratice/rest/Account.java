package com.anmol.spring_pratice.rest;

import java.math.BigDecimal;

public class Account {
    public long getId() {
        return id;
    }

    private final long id;

    public String getHolderName() {
        return holderName;
    }

    public void setHolderName(String holderName) {
        this.holderName = holderName;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public AccountStatus getStatus() {
        return status;
    }

    public void setStatus(AccountStatus status) {
        this.status = status;
    }

    private String holderName;
    private BigDecimal balance;
    private AccountStatus status;

    public Account(long id,String holderName,BigDecimal balance,AccountStatus status) {
        this.id = id;
        this.holderName = holderName;
        this.balance = balance;
        this.status = status;
    }

}
