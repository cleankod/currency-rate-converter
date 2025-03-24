package pl.cleankod.exchange.core.usecase;

import java.util.Currency;

public class CurrencyConversionException extends RuntimeException {

    public CurrencyConversionException(Currency sourceCurrency, Currency targetCurrency) {
        super(String.format("Cannot convert currency from %s to %s.", sourceCurrency, targetCurrency));
    }

    public CurrencyConversionException(String message) {
        super(message);
    }
}
