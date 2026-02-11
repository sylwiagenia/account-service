package org.example.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

class AccountTest {

    Account account ;

    @BeforeEach
    public void beforeEach(){
        account = Account.newAccount();
    }
    @Test
    public void  deposit_whenValidAmount() {

        account.deposit(BigDecimal.ONE);
        assertEquals(BigDecimal.ONE, account.getBalance());
    }

    @Test
    public void  deposit_whenInvalidAmount_throwsException()  {

        assertThrows(IllegalArgumentException.class, ()->account.deposit(new BigDecimal(-1)));
    }

    @Test
    public void  deposit_whenValidAmount_concurrently() throws InterruptedException {
var threadsNb = 10;
        var start  = new CountDownLatch(1);
        var finish  = new CountDownLatch(threadsNb);

        var pool  = Executors.newFixedThreadPool(threadsNb);
        for(int i=0; i<threadsNb; i++){
            pool.submit(()-> { try {
                start.await();

                account.deposit(BigDecimal.TEN);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            finally {
                finish.countDown();
            }
            });

        }
        start.countDown();
        finish.await();

        assertEquals(BigDecimal.valueOf(100), account.getBalance());
    }


    @Test
    public void  withdraw_whenValidAmountAndBalance() {
        //given
        account = Account.restore(UUID.randomUUID(), BigDecimal.ONE);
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


    @Test
    public void withdraw_concurrently() throws InterruptedException {
        account = Account.restore(UUID.randomUUID(), BigDecimal.valueOf(1000));
        var threadNb = 10;
        var start = new CountDownLatch(1);
        var finish = new CountDownLatch(threadNb);

        var executors =  Executors.newFixedThreadPool(threadNb);

        for(int i=0; i<threadNb; i++){
            executors.submit(()->{
                try {
                    start.await();
                    account.withdraw(BigDecimal.valueOf(100));
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }finally {
                    finish.countDown();

                }
            });

        }

        start.countDown();
        finish.await();

        assertEquals(BigDecimal.valueOf(0), account.getBalance());

    }



}