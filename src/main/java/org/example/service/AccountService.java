package org.example.service;

import org.example.model.Account;
import org.example.repository.AccountRepository;
import org.example.repository.AccountRepostitoryImpl;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Optional;
import java.util.UUID;

public class AccountService {

    private final AccountRepository accountRepository;
    private final DataSource dataSource;

    public AccountService(AccountRepository accountRepository, DataSource dataSource) {
        this.accountRepository = accountRepository;
        this.dataSource = dataSource;
    }

    public Account createAccount() {
        Account account = Account.newAccount();
        accountRepository.save(account);
        return account;
    }

    private Account getAccount(UUID id) {
        return accountRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("No account of id:" + id));
    }

    //    public void deposit(UUID id, BigDecimal amount) {
//        try (Connection connection = dataSource.getConnection()) {
//            try {
//                connection.setAutoCommit(false);
//                Account account = accountRepository.findByIdForUpdate(id).orElseThrow(() -> new IllegalArgumentException("No account of id:" + id));
//                account.deposit(amount);
//                accountRepository.update(account);
//                connection.commit();
//                log.info("Deposit to {} of amount {} sucessful", id, amount);
//            } catch (Exception e) {
//                connection.rollback();
//                log.info("Deposit to {} of amount {} not successful", id, amount);
//
//            }
//        } catch (SQLException e) {
//
//            throw new RuntimeException(e);
//        }
//    }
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

    public void transferWithPersistance(UUID from, UUID to, BigDecimal amount) {

        try (Connection connection = dataSource.getConnection()) {
            connection.setAutoCommit(false);

            UUID firstLock = from.compareTo(to) < 0 ? from : to;
            UUID secondLock = from.compareTo(to) < 0 ? to : from;
            try {
                Account firstAccount = accountRepository.findByIdForUpdate(firstLock, connection).orElseThrow(() -> new IllegalArgumentException("No account of id:" + firstLock));
                Account secondAccount = accountRepository.findByIdForUpdate(secondLock, connection).orElseThrow(() -> new IllegalArgumentException("No account of id:" + secondLock));

                Account fromAccount = firstAccount.getId().equals(from) ? firstAccount : secondAccount;
                Account toAccount = firstAccount.getId().equals(to) ? firstAccount : secondAccount;
                fromAccount.withdraw(amount);
                toAccount.deposit(amount);

                accountRepository.update(fromAccount, connection);
                accountRepository.update(toAccount, connection);
                connection.commit();

            } catch (Exception e) {
                connection.rollback();
            }

        } catch (
                SQLException e) {
            throw new RuntimeException(e);
        }

    }


}
