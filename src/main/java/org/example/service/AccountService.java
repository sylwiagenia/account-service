package org.example.service;

import org.example.model.Account;
import org.example.repository.AccountRepository;
import org.example.repository.AccountRepostitoryImpl;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

public class AccountService {

    private final AccountRepository accountRepository;

    public AccountService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    public Account createAccount() {
        Account account = Account.newAccount();
        accountRepository.save(account);
        return account;
    }

    private Account getAccount(UUID id) {
        return accountRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("No account of id:" + id));
    }

    public void deposit(UUID id, BigDecimal amount) {
        Account account = getAccount(id);
        account.deposit(amount);
        accountRepository.save(account);
    }

    public void withdraw(UUID id, BigDecimal amount) {
        Account account = getAccount(id);
        account.withdraw(amount);
        accountRepository.save(account);
    }

    public void transfer(UUID from, UUID to, BigDecimal amount) {
        Account fromAccount = getAccount(from);
        Account toAccount = getAccount(to);

        Account firstLock = from.compareTo(to) < 0 ? fromAccount : toAccount;
        Account secondLock = from.compareTo(to) < 0 ? toAccount : fromAccount;

        synchronized (firstLock) {
            synchronized (secondLock) {

                fromAccount.withdraw(amount);
                toAccount.deposit(amount);
            }
        }

    }


}
