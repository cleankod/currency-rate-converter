package pl.cleankod.exchange.entrypoint;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import pl.cleankod.exchange.core.usecase.CurrencyConversionException;
import pl.cleankod.exchange.entrypoint.model.ApiError;
import pl.cleankod.exchange.exceptions.CurrencyRateUnavailableException;
import pl.cleankod.exchange.exceptions.InvalidAccountNumberException;

import javax.servlet.http.HttpServletRequest;

@ControllerAdvice
public class ExceptionHandlerAdvice {

    @ExceptionHandler(CurrencyConversionException.class)
    public ResponseEntity<ApiError> handleCurrencyConversionException(CurrencyConversionException ex, HttpServletRequest request) {
        ApiError error = ApiError.of("Currency conversion failed", ex.getMessage(), request.getRequestURI());
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(error);
    }

    @ExceptionHandler(CurrencyRateUnavailableException.class)
    public ResponseEntity<ApiError> handleCurrencyRateUnavailableException(CurrencyRateUnavailableException ex, HttpServletRequest request) {
        ApiError error = ApiError.of("Currency rate unavailable for " + ex.getCurrencyCode(), ex.getMessage(), request.getRequestURI());
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(error);
    }

    @ExceptionHandler(InvalidAccountNumberException.class)
    public ResponseEntity<ApiError> handleInvalidAccountNumberException(InvalidAccountNumberException ex, HttpServletRequest request) {
        ApiError error = ApiError.of("Invalid account number", "The provided account number is invalid: " + ex.getAccountNumber(), request.getRequestURI());
        return ResponseEntity.badRequest().body(error);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiError> handleIllegalArgumentException(IllegalArgumentException ex, HttpServletRequest request) {
        ApiError error = ApiError.of("Invalid request", ex.getMessage(), request.getRequestURI());
        return ResponseEntity.badRequest().body(error);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleGenericException(Exception ex, HttpServletRequest request) {
        ApiError error = ApiError.of("Internal server error", ex.getMessage(), request.getRequestURI());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }
}
