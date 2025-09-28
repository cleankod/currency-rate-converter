package pl.cleankod.exchange.exceptions;

public class InvalidAccountNumberException extends RuntimeException {
    private final String accountNumber;

    public InvalidAccountNumberException(String accountNumber) {
        super("Invalid account number: " + accountNumber);
        this.accountNumber = accountNumber;
    }

    public String getAccountNumber() {
        return accountNumber;
    }
}
