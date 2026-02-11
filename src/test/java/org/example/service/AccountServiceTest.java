package org.example.service;

import org.example.model.Account;
import org.example.model.InsufficientBalanceException;
import org.example.repository.AccountRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock
    AccountRepository accountRepository;

    @Mock
    DataSource dataSource;

    @InjectMocks
    AccountService accountService;


@Test
public void createAccount_successful(){
    Account result  = accountService.createAccount();

    ArgumentCaptor<Account> argumentCaptor = ArgumentCaptor.forClass(Account.class);
    verify(accountRepository).save(argumentCaptor.capture());
    assertEquals(result, argumentCaptor.getValue());
}

    @Test
    public void  transfer_successful(){
        UUID idFrom = UUID.randomUUID();
        UUID idTo = UUID.randomUUID();
        Account accountFrom  = Account.restore(idFrom, BigDecimal.valueOf(100));
        Account accountTo  = Account.restore(idTo, BigDecimal.valueOf(100));

        when(accountRepository.findById(idFrom)).thenReturn(Optional.of(accountFrom));
        when(accountRepository.findById(idTo)).thenReturn(Optional.of(accountTo));
        accountService.transfer(idFrom, idTo, BigDecimal.valueOf(100));

        assertEquals(BigDecimal.valueOf(0), accountFrom.getBalance());
        assertEquals(BigDecimal.valueOf(200), accountTo.getBalance());

    }

    @Test
    public void transfer_whenMissingAccount_throwsException(){

        UUID idFrom = UUID.randomUUID();
        UUID idTo = UUID.randomUUID();
        Account accountFrom  = Account.restore(idFrom, BigDecimal.valueOf(100));

        when(accountRepository.findById(idFrom)).thenReturn(Optional.of(accountFrom));
        when(accountRepository.findById(idTo)).thenReturn(Optional.empty());
        assertThrows( IllegalArgumentException.class, ()->accountService.transfer(idFrom, idTo, BigDecimal.valueOf(100)));

    }
    @Test
    public void transfer_whenInsufficientBalance_throwsException(){

        UUID idFrom = UUID.randomUUID();
        UUID idTo = UUID.randomUUID();
        Account accountFrom  = Account.restore(idFrom, BigDecimal.valueOf(0));
        Account accountTo  = Account.restore(idTo, BigDecimal.valueOf(100));

        when(accountRepository.findById(idFrom)).thenReturn(Optional.of(accountFrom));
        when(accountRepository.findById(idTo)).thenReturn(Optional.of(accountTo));

        assertThrows( InsufficientBalanceException.class, ()->accountService.transfer(idFrom, idTo, BigDecimal.valueOf(100)));

    }


    @Test
    public void transfer_concurrently() throws InterruptedException {

        UUID idFrom = UUID.randomUUID();
        UUID idTo = UUID.randomUUID();
        Account accountFrom  = Account.restore(idFrom, BigDecimal.valueOf(1000));
        Account accountTo  = Account.restore(idTo, BigDecimal.valueOf(1000));

        when(accountRepository.findById(idFrom)).thenReturn(Optional.of(accountFrom));
        when(accountRepository.findById(idTo)).thenReturn(Optional.of(accountTo));

        var threadsNb = 10;
        var start =new CountDownLatch(1);
        var finish = new CountDownLatch(threadsNb);

        var executorsFrom = Executors.newFixedThreadPool(threadsNb/2);
        var executorsTo = Executors.newFixedThreadPool(threadsNb/2);


        for(int i=0; i<threadsNb/2; i++){
            executorsFrom.submit(()-> {
                try {
                    start.await();
                    accountService.transfer(idFrom, idTo, BigDecimal.TEN);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
                finally {
                    finish.countDown();
                }
            });
        }

        for(int i=0; i<threadsNb/2; i++){
            executorsTo.submit(()-> {
                try {
                    start.await();
                    accountService.transfer(idTo, idFrom, BigDecimal.TEN);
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


        assertEquals(BigDecimal.valueOf(1000), accountTo.getBalance());
        assertEquals(BigDecimal.valueOf(1000), accountFrom.getBalance());
    }

}