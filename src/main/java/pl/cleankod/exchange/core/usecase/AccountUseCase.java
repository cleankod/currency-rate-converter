package pl.cleankod.exchange.core.usecase;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.util.Strings;
import pl.cleankod.exchange.core.domain.Account;
import pl.cleankod.exchange.core.usecase.exceptions.InvalidAccountNumberException;
import pl.cleankod.exchange.core.usecase.exceptions.UnknownCurrencyException;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.Currency;
import java.util.Optional;

@Slf4j
@RequiredArgsConstructor
public class AccountUseCase {

    private final FindAccountAndConvertCurrencyUseCase findAccountAndConvertCurrencyUseCase;
    private final FindAccountUseCase findAccountUseCase;

    public Optional<Account> executeById(String id, String currency) {
        log.debug("ExecuteById id=[{}], currency=[{}]", id, currency);

        Account.Id accountId = Account.Id.of(id);
        if (Strings.isNotBlank(currency)) {
            log.info("Finding accountById [{}] with currency [{}]", id, currency);
            return findAccountAndConvertCurrencyUseCase.execute(accountId, getCurrency(currency));
        }
        log.info("Finding accountById [{}] without currency", id);
        return findAccountUseCase.execute(accountId);
    }

    public Optional<Account> executeByNumber(String number, String currency) {
        log.debug("ExecuteByNumber number=[{}], currency=[{}]", number, currency);

        Account.Number accountNumber;
        try {
            accountNumber = Account.Number.of(URLDecoder.decode(number, StandardCharsets.UTF_8));
        } catch (IllegalArgumentException e) {
            log.error("Account number [{}] is not valid", number, e);
            throw new InvalidAccountNumberException(String.format("Account number ['%s'] is not valid", number));
        }

        if (Strings.isNotBlank(currency)) {
            log.info("Finding accountByNumber [{}] with currency [{}]", number, currency);
            return findAccountAndConvertCurrencyUseCase.execute(accountNumber, getCurrency(currency));
        }
        log.info("Finding accountByNumber [{}] without currency", number);
        return findAccountUseCase.execute(accountNumber);
    }

    private Currency getCurrency(String currency) {
        try {
            return Currency.getInstance(currency);
        } catch (IllegalArgumentException e) {
            log.error("Currency [{}] is unknown", currency);
            throw new UnknownCurrencyException(String.format("Currency ['%s'] is unknown", currency));
        }
    }

}
