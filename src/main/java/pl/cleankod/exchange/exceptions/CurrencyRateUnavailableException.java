package pl.cleankod.exchange.exceptions;

public class CurrencyRateUnavailableException extends RuntimeException{
    private final String currencyCode;

    public CurrencyRateUnavailableException(String currencyCode, Throwable cause) {
        super("Currency rate unavailable for " + currencyCode, cause);
        this.currencyCode = currencyCode;
    }

    public String getCurrencyCode() {
        return currencyCode;
    }
}
