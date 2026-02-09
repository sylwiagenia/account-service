package org.example.repository;

import org.example.model.Account;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public class AccountRepostitoryImpl implements AccountRepository {
    Map<UUID, Account> accountRepoMap = new HashMap<>();
    @Override
    public void save(Account account){
        accountRepoMap.put(account.getId(), account);

    }

    public Optional<Account> findById(UUID id){
        return  Optional.ofNullable(accountRepoMap.get(id));
    }
}
