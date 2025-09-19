package pl.cleankod.exchange.service.impl;

import pl.cleankod.exchange.core.domain.Account;
import pl.cleankod.exchange.core.usecase.FindAccountAndConvertCurrencyUseCase;
import pl.cleankod.exchange.core.usecase.FindAccountUseCase;
import pl.cleankod.exchange.service.AccountService;

import java.util.Currency;
import java.util.Optional;

public class AccountParameterService implements AccountService {

    private final FindAccountUseCase findAccountUseCase;
    private final FindAccountAndConvertCurrencyUseCase findAccountAndConvertCurrencyUseCase;

    public AccountParameterService(
            FindAccountUseCase findAccountUseCase,
            FindAccountAndConvertCurrencyUseCase findAccountAndConvertCurrencyUseCase) {
        this.findAccountUseCase = findAccountUseCase;
        this.findAccountAndConvertCurrencyUseCase = findAccountAndConvertCurrencyUseCase;
    }

    @Override
    public Optional<Account> findById(String id, String currencyCode) {
        Account.Id accountId = Account.Id.of(id);
        if (currencyCode != null) {
            return findAccountAndConvertCurrencyUseCase.execute(accountId, Currency.getInstance(currencyCode));
        } else {
            return findAccountUseCase.execute(accountId);
        }
    }

    @Override
    public Optional<Account> findByNumber(String number, String currencyCode) {
        Account.Number accountNumber = Account.Number.of(number);
        if (currencyCode != null) {
            return findAccountAndConvertCurrencyUseCase.execute(accountNumber, Currency.getInstance(currencyCode));
        } else {
            return findAccountUseCase.execute(accountNumber);
        }
    }
}
