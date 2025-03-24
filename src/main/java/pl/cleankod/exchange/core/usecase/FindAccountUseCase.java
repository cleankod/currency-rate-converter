package pl.cleankod.exchange.core.usecase;

import pl.cleankod.exchange.core.domain.Account;
import pl.cleankod.exchange.core.gateway.AccountRepository;

import java.util.Currency;
import java.util.Optional;

public class FindAccountUseCase {
    private final AccountRepository accountRepository;
    private final FindAccountAndConvertCurrencyUseCase findAccountAndConvertCurrencyUseCase;

    public FindAccountUseCase(AccountRepository accountRepository, FindAccountAndConvertCurrencyUseCase findAccountAndConvertCurrencyUseCase) {
        this.accountRepository = accountRepository;
        this.findAccountAndConvertCurrencyUseCase = findAccountAndConvertCurrencyUseCase;
    }

    public Optional<Account> execute(Account.Id id, String currency) {
        if(currency == null) {
            return accountRepository.find(id);
        }
        return findAccountAndConvertCurrencyUseCase.execute(id, Currency.getInstance(currency));
    }

    public Optional<Account> execute(Account.Number number, String currency) {
        if (currency == null) {
            return accountRepository.find(number);
        }
        return findAccountAndConvertCurrencyUseCase.execute(number, Currency.getInstance(currency));
    }
}
