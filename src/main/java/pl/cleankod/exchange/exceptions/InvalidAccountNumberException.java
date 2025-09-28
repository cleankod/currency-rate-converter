package pl.cleankod.exchange.exceptions;

public class InvalidAccountNumberException extends RuntimeException {

    public InvalidAccountNumberException(String message) {
        super(message);
    }

}
