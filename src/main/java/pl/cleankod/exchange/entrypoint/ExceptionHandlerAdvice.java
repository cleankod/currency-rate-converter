package pl.cleankod.exchange.entrypoint;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import pl.cleankod.exchange.core.usecase.exceptions.CurrencyConversionException;
import pl.cleankod.exchange.core.usecase.exceptions.InvalidAccountNumberException;
import pl.cleankod.exchange.core.usecase.exceptions.UnknownCurrencyException;
import pl.cleankod.exchange.entrypoint.model.ApiError;

@RestControllerAdvice
public class ExceptionHandlerAdvice {

    @ExceptionHandler({
            CurrencyConversionException.class,
            IllegalArgumentException.class,
            UnknownCurrencyException.class,
            InvalidAccountNumberException.class
    })
    protected ResponseEntity<ApiError> handleBadRequest(RuntimeException ex) {
        return ResponseEntity.badRequest().body(new ApiError(ex.getMessage()));
    }
}
