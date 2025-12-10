package pl.cleankod.exchange.core.gateway;

import pl.cleankod.account.core.domain.Money;
import pl.cleankod.exchange.core.domain.error.CurrencyConversionError;
import pl.cleankod.util.Result;

import java.util.Currency;

public interface CurrencyConversionService {
    Result<Money, CurrencyConversionError> convert(Money money, Currency targetCurrency);
}
