package pl.cleankod.exchange.core.domain.error;

import org.springframework.http.HttpStatus;

public class NbpAPIException implements CurrencyConversionError{

    @Override
    public int getStatusCode() {
        return HttpStatus.BAD_REQUEST.value();
    }
    @Override
    public String getMessage() {
        return "NBP API failure";
    }
}
