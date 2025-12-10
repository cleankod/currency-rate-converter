package pl.cleankod.exchange.core.domain.error;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import pl.cleankod.AppError;
import pl.cleankod.account.core.domain.Account;
import pl.cleankod.account.core.error.AccountNotFoundError;;
import pl.cleankod.util.Result;

@ControllerAdvice
public class ExceptionHandlerAdvice {

    private static final Logger log = LoggerFactory.getLogger(ExceptionHandlerAdvice.class);

    @ExceptionHandler({
            CurrencyConversionException.class,
            IllegalArgumentException.class
    })

    protected ResponseEntity<ApiError> handleBadRequest(RuntimeException ex) {
        return ResponseEntity.badRequest().body(new ApiError(HttpStatus.BAD_REQUEST.value(), ex.getMessage()));
    }

    public ResponseEntity<ApiError> handle(Result<Account, AppError> result) {
        var error = result.getError();
        ApiError body = new ApiError(error.getStatusCode(), error.getMessage());
        if (error instanceof AccountNotFoundError) {
            log.error("Account not found.");
        }
        if (error instanceof NbpNoDataFoundException) {
            log.error("Account data not found.");
        }
        if (error instanceof NbpAPIException) {
            log.error("Cannot fetch result from external service.");
        }
        if (error instanceof CurrencyConversionException){
            log.error("Currency conversion failed: {}", body);
        }
        return ResponseEntity.status(body.statusCode()).body(body);
    }

}
