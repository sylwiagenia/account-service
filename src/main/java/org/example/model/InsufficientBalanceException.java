package org.example.model;

public class InsufficientBalanceException extends RuntimeException{
    public InsufficientBalanceException(){
        super("Not enough balance ");
    }
}
