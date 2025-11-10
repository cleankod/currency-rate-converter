package pl.cleankod.exchange.core.usecase.exceptions;

public class InvalidAccountNumberException extends IllegalStateException {

    public InvalidAccountNumberException(String message) {
        super(message);
    }
}
