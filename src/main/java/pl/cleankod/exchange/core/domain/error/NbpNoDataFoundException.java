package pl.cleankod.exchange.core.domain.error;

import org.springframework.http.HttpStatus;

public class NbpNoDataFoundException implements CurrencyConversionError{

    @Override
    public int getStatusCode() {
        return HttpStatus.NO_CONTENT.value();
    }
    @Override
    public String getMessage() {
        return "NBP returned no exchange-rate data";
    }
}
