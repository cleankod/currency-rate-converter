package pl.cleankod.exchange.core.usecase;

import org.springframework.stereotype.Service;
import pl.cleankod.exchange.core.domain.Account;
import pl.cleankod.exchange.core.usecase.FindAccountAndConvertCurrencyUseCase;
import pl.cleankod.exchange.core.usecase.FindAccountUseCase;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.Currency;
import java.util.Optional;

@Service
public class AccountQueryService {



    private final FindAccountAndConvertCurrencyUseCase findAccountAndConvertCurrencyUseCase;
    private final FindAccountUseCase findAccountUseCase;

    public AccountQueryService(FindAccountAndConvertCurrencyUseCase findAccountAndConvertCurrencyUseCase,
                               FindAccountUseCase findAccountUseCase) {
        this.findAccountAndConvertCurrencyUseCase = findAccountAndConvertCurrencyUseCase;
        this.findAccountUseCase = findAccountUseCase;
    }

    public Optional<Account> findById(String id, String currencyCode) {
        return Optional.ofNullable(currencyCode)
                .map(code -> findAccountAndConvertCurrencyUseCase.execute(Account.Id.of(id), Currency.getInstance(code)))
                .orElseGet(() -> findAccountUseCase.execute(Account.Id.of(id)));
    }

    public Optional<Account> findByNumber(String number, String currencyCode) {
        Account.Number accountNumber = Account.Number.of(URLDecoder.decode(number, StandardCharsets.UTF_8));
        return Optional.ofNullable(currencyCode)
                .map(code -> findAccountAndConvertCurrencyUseCase.execute(accountNumber, Currency.getInstance(code)))
                .orElseGet(() -> findAccountUseCase.execute(accountNumber));
    }
}
