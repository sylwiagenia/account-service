package org.example.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
public class Account {

 private final UUID id;
 private volatile BigDecimal balance;


   public Account(){
     this.id = UUID.randomUUID();
     this.balance = BigDecimal.ZERO;
 }
    public Account(UUID id){
        this.id = id;
        this.balance = BigDecimal.ZERO;
    }

    public synchronized void withdraw( BigDecimal amount)  {

        if( amount.signum()<0){
            throw new IllegalArgumentException("Negative amount");
        }
        if(balance.compareTo(amount) < 0){
            throw new InsufficientBalanceException();
        }
        balance = balance.subtract( amount);
    }


    public synchronized void deposit( BigDecimal amount)  {

        if( amount.signum()<0){
            throw new IllegalArgumentException("Negative amount");
        }
       balance  =  balance.add( amount);
    }



}
