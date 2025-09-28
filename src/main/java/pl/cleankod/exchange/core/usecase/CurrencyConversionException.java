package pl.cleankod.exchange.core.usecase;

import java.util.Currency;

public class CurrencyConversionException extends IllegalStateException {
    public CurrencyConversionException(Currency sourceCurrency, Currency targetCurrency) {
        super(String.format("Cannot convert currency from %s to %s.", sourceCurrency, targetCurrency));
    }

    public CurrencyConversionException(Currency sourceCurrency, Currency targetCurrency, Throwable cause) {
        super(String.format("Cannot convert currency from %s to %s.", sourceCurrency, targetCurrency), cause);
    }

    public CurrencyConversionException(String message, Throwable cause) {
        super(message, cause);
    }
}
