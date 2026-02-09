package org.example.repository;

import org.example.model.Account;

import java.util.Optional;
import java.util.UUID;

public interface AccountRepository {

     void save(Account account);
    Optional<Account> findById(UUID id);
}
