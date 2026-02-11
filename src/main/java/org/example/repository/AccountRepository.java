package org.example.repository;

import org.example.model.Account;

import java.sql.Connection;
import java.util.Optional;
import java.util.UUID;

public interface AccountRepository {

     void save(Account account);
    Optional<Account> findById(UUID id);

    Optional<Account> findByIdForUpdate(UUID id, Connection connection);

    void update(Account account, Connection connection);
}
