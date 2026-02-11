package org.example.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.UUID;

public class Account {
    @Getter
    private final UUID id;
    private  BigDecimal balance;

    private Account(UUID id, BigDecimal balance) {
        this.id = id;
        this.balance = balance;
    }

    public static Account newAccount() {
        return new Account(UUID.randomUUID(), BigDecimal.ZERO);
    }

    public static Account restore(UUID id, BigDecimal balance) {
        if (balance.signum() < 0) {
            throw new IllegalArgumentException("Negative balance");
        }
        return new Account(id, balance);
    }

    public synchronized BigDecimal getBalance(){
        return balance;
    }

    public synchronized void withdraw(BigDecimal amount) {

        if (amount.signum() < 0) {
            throw new IllegalArgumentException("Negative amount");
        }
        if (balance.compareTo(amount) < 0) {
            throw new InsufficientBalanceException();
        }
        balance = balance.subtract(amount);
    }


    public synchronized void deposit(BigDecimal amount) {

        if (amount.signum() < 0) {
            throw new IllegalArgumentException("Negative amount");
        }
        balance = balance.add(amount);
    }


}
