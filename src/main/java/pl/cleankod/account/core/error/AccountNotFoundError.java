package pl.cleankod.account.core.error;

import org.springframework.http.HttpStatus;
import pl.cleankod.AppError;

public class AccountNotFoundError implements AppError {

    @Override
    public int getStatusCode() {
        return HttpStatus.NOT_FOUND.value();
    }

    @Override
    public String getMessage() {
        return "Account not found";
    }
}
