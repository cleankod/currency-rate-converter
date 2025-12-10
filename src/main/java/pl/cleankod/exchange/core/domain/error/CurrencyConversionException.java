package pl.cleankod.exchange.core.domain.error;

import org.springframework.http.HttpStatus;

import java.util.Currency;

public class CurrencyConversionException extends IllegalStateException implements CurrencyConversionError {
    public CurrencyConversionException(Currency sourceCurrency, Currency targetCurrency) {
        super(String.format("Cannot convert currency from %s to %s.", sourceCurrency, targetCurrency));
    }
    public CurrencyConversionException(){}

    @Override
    public int getStatusCode() {
        return HttpStatus.BAD_REQUEST.value();
    }
}
