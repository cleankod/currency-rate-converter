package pl.cleankod.exchange.core.usecase.exceptions;

import feign.FeignException;

import java.util.Currency;

public class CurrencyConversionException extends IllegalStateException {
    public CurrencyConversionException(Currency sourceCurrency, Currency targetCurrency) {
        super(String.format("Cannot convert currency from %s to %s.", sourceCurrency, targetCurrency));
    }

    public CurrencyConversionException(String message) {
        super(message);
    }

    public CurrencyConversionException(String message, FeignException e) {
        super(message, e);
    }

}
