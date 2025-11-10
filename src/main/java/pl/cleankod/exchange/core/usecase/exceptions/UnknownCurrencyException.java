package pl.cleankod.exchange.core.usecase.exceptions;

public class UnknownCurrencyException extends IllegalStateException {

    public UnknownCurrencyException(String message) {
        super(message);
    }
}
