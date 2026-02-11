package org.example.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.extern.log4j.Log4j;
import lombok.extern.log4j.Log4j2;

import java.math.BigDecimal;
import java.util.UUID;
@Log4j2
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
        log.info("Withdraw in account id: {} amount: {} SUCCESSFUL current balance {}", this.id, amount, balance);
    }


    public synchronized void deposit(BigDecimal amount) {

        if (amount.signum() < 0) {
            throw new IllegalArgumentException("Negative amount");
        }
        balance = balance.add(amount);

        log.info("Deposit in account id: {} amount: {} SUCCESSFUL current balance {}", this.id, amount, balance);
    }


}
