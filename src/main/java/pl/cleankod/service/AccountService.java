package pl.cleankod.service;

import pl.cleankod.model.Account;
import pl.cleankod.util.Result;

public interface AccountService {
    Result<Account, String> findAccountById(String id, String currency);

    Result<Account, String> findAccountByNumber(String number, String currency);
}
