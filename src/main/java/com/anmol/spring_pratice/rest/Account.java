package com.anmol.spring_pratice.rest;


import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity                          // ← was missing
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;             // ← Long (not long), not final

    private String holderName;
    private BigDecimal balance;

    @Enumerated(EnumType.STRING) // ← moved to field (consistent field access)
    private AccountStatus status;

    protected Account() {}       // ← required by JPA

    public Account(String holderName, BigDecimal balance, AccountStatus status) {
        this.holderName = holderName;
        this.balance = balance;
        this.status = status;
    }

    // getters & setters
    public Long getId() { return id; }
    public String getHolderName() { return holderName; }
    public void setHolderName(String holderName) { this.holderName = holderName; }
    public BigDecimal getBalance() { return balance; }
    public void setBalance(BigDecimal balance) { this.balance = balance; }
    public AccountStatus getStatus() { return status; }
    public void setStatus(AccountStatus status) { this.status = status; }
}