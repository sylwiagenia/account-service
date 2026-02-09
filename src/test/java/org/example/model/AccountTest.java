package org.example.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class AccountTest {

    Account account ;

    @BeforeEach
    public void beforeEach(){
        account = new Account();
    }
    @Test
    public void  deposit_whenValidAmount() {

        account.deposit(BigDecimal.ONE);
        assertEquals(BigDecimal.TWO, account.getBalance());
    }

    @Test
    public void  deposit_whenInvalidAmount_throwsException()  {

        assertThrows(IllegalArgumentException.class, ()->account.deposit(new BigDecimal(-1)));
    }

    @Test
    public void  withdraw_whenValidAmountAndBalance() {
        //given
        account.deposit(BigDecimal.TEN);
        //when
        account.withdraw(BigDecimal.ONE);
        //then
        assertEquals(BigDecimal.ZERO, account.getBalance());
    }

    @Test
    public void  withdraw_whenValidAmountAndNotEnoughBalance_throwsException()  {

        assertThrows(InsufficientBalanceException.class, ()->account.withdraw(BigDecimal.TEN));
    }
    @Test
    public void  withdraw_whenInvalidAmount_throwsException()  {

        assertThrows(IllegalArgumentException.class, ()->account.withdraw(BigDecimal.TEN.negate()));
    }
}