package pl.cleankod.account.usecase;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pl.cleankod.AppError;
import pl.cleankod.account.core.domain.Account;
import pl.cleankod.account.core.domain.AccountId;
import pl.cleankod.account.core.domain.AccountNumber;
import pl.cleankod.account.core.domain.Money;
import pl.cleankod.account.core.gateway.AccountRepository;
import pl.cleankod.exchange.core.domain.error.CurrencyConversionError;
import pl.cleankod.exchange.core.gateway.CurrencyConversionService;
import pl.cleankod.exchange.core.domain.error.CurrencyConversionException;
import pl.cleankod.util.Result;

import java.util.Currency;

public class FindAccountAndConvertCurrencyUseCase {

    private static final Logger log = LoggerFactory.getLogger(FindAccountAndConvertCurrencyUseCase.class);
    private final AccountRepository accountRepository;
    private final CurrencyConversionService currencyConversionService;
    private final Currency baseCurrency;

    public FindAccountAndConvertCurrencyUseCase(AccountRepository accountRepository,
                                                CurrencyConversionService currencyConversionService,
                                                Currency baseCurrency) {
        this.accountRepository = accountRepository;
        this.currencyConversionService = currencyConversionService;
        this.baseCurrency = baseCurrency;
    }

    public Result<Account, AppError> execute(AccountId id, Currency targetCurrency) {
        Result<Account,AppError> account = accountRepository.find(id);
        return getAccountData(targetCurrency, account);

    }

    public Result<Account, AppError> execute(AccountNumber number, Currency targetCurrency) {
        Result<Account, AppError> account = accountRepository.find(number);
        return getAccountData(targetCurrency, account);
    }

    private Result<Account, AppError> getAccountData(Currency targetCurrency, Result<Account, AppError> accountResult) {
        if (accountResult.isError()) {
            return Result.error(accountResult.getError());
        }

        Account account = accountResult.get();
        Result<Money, CurrencyConversionError> moneyResult = convert(account.balance(), targetCurrency);

        if (moneyResult.isError()) {
            return Result.error(moneyResult.getError());
        }

        Money converted = moneyResult.get();
        return Result.ok(new Account(account.id(), account.number(), converted));
    }


    private Result<Money, CurrencyConversionError> convert(Money money, Currency targetCurrency) {
        if (!baseCurrency.equals(targetCurrency)) {
            return money.convert(currencyConversionService, targetCurrency);
        }
        if (!money.currency().equals(targetCurrency)) {
            log.error("Currency conversion failed");
            return Result.error(new CurrencyConversionException(money.currency(), targetCurrency));
        }
        return Result.ok(money);
    }
}
