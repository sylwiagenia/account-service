package org.example.dump;

public class AccountException extends  RuntimeException{

    private AccountExceptionEnum accountExceptionEnum;
    AccountException (AccountExceptionEnum accountExceptionEnum){
        super(accountExceptionEnum.getMessage());

    }
}
