package org.example.repository;

import org.example.model.Account;

import java.sql.Connection;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class AccountRepostitoryImpl implements AccountRepository {
    Map<UUID, Account> accountRepoMap = new ConcurrentHashMap<>();

    @Override
    public void save(Account account) {
        accountRepoMap.put(account.getId(), account);

    }

    @Override
    public Optional<Account> findById(UUID id) {
        return Optional.ofNullable(accountRepoMap.get(id));
    }

    //For real db select * where id for update - locks row untill commited or rollbacked
    @Override
    public Optional<Account> findByIdForUpdate(UUID id, Connection connection) {
        return Optional.ofNullable(accountRepoMap.get(id));
    }

    @Override
    public void update(Account account, Connection connection) {
        accountRepoMap.put(account.getId(), account);

    }
}
