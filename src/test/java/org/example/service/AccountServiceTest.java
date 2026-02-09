package org.example.service;

import org.example.model.Account;
import org.example.repository.AccountRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock
    AccountRepository accountRepository;

    @InjectMocks
    AccountService accountService;


    @Test
    public void getAccount_whenAccountExists(){
        UUID id = UUID.randomUUID();
        Account account  = new Account(id);
        when(accountRepository.findById(id)).thenReturn(Optional.of(account));

        Account result =accountService.getAccount(id);

        assertEquals(account, result);

    }

    @Test
    public void getAccount_whenAccountDoesNotExists_throwsException(){
        UUID id = UUID.randomUUID();
        when(accountRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, ()->accountService.getAccount(id));


    }



}