package pl.cleankod.exchange.service;

import pl.cleankod.exchange.core.domain.Account;

import java.util.Optional;

public interface AccountService {
    Optional<Account> findById(String id, String currencyCode);
    Optional<Account> findByNumber(Account.Number number, String currencyCode);
}
