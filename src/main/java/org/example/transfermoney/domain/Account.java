package org.example.transfermoney.domain;

import java.math.BigDecimal;
import java.util.UUID;

public class Account {

    private UUID id;
    private String firstName;
    private String lastName;
    private String middleName;
    private BigDecimal balance;

    public Account(UUID id, BigDecimal balance) {
        this.id = id;
        this.balance = balance;
    }

    public UUID getId() {
        return id;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getMiddleName() {
        return middleName;
    }

    public void setMiddleName(String middleName) {
        this.middleName = middleName;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        if (!Thread.holdsLock(this)) {
            throw new IllegalStateException("Cannot modify balance without holding account lock");
        }
        this.balance = balance;
    }
}
