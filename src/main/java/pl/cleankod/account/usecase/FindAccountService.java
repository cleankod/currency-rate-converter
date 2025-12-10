package pl.cleankod.account.usecase;

import pl.cleankod.account.core.domain.Account;
import pl.cleankod.account.core.domain.AccountId;
import pl.cleankod.account.core.domain.AccountNumber;
import pl.cleankod.AppError;
import pl.cleankod.util.Result;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.Currency;
import java.util.Optional;


public class FindAccountService {

    private final FindAccountAndConvertCurrencyUseCase findAccountAndConvertCurrencyUseCase;
    private final FindAccountUseCase findAccountUseCase;

    public FindAccountService(FindAccountAndConvertCurrencyUseCase findAccountAndConvertCurrencyUseCase, FindAccountUseCase findAccountUseCase) {
        this.findAccountAndConvertCurrencyUseCase = findAccountAndConvertCurrencyUseCase;
        this.findAccountUseCase = findAccountUseCase;
    }


    public Result<Account, AppError> findById(String id, String currency){
        return Optional.ofNullable(currency)
                .map(curr -> findAccountAndConvertCurrencyUseCase.execute(AccountId.of(id),
                        Currency.getInstance(currency)))
                .orElseGet(() -> findAccountUseCase.execute(AccountId.of(id)));
       }

    public Result<Account, AppError> findAccountByNumber(String number, String currency){
        AccountNumber accountNumber = AccountNumber.of(URLDecoder.decode(number, StandardCharsets.UTF_8));
        return Optional.ofNullable(currency)
                .map(s -> findAccountAndConvertCurrencyUseCase.execute(accountNumber,
                        Currency.getInstance(s)))
                .orElseGet(() -> findAccountUseCase.execute(accountNumber));
    }
}

