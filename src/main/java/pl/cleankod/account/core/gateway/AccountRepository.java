package pl.cleankod.account.core.gateway;

import org.springframework.stereotype.Component;
import pl.cleankod.AppError;
import pl.cleankod.account.core.domain.Account;
import pl.cleankod.account.core.domain.AccountId;
import pl.cleankod.account.core.domain.AccountNumber;
import pl.cleankod.util.Result;

@Component
public interface AccountRepository {
    Result<Account, AppError> find(AccountId id);
    Result<Account, AppError> find(AccountNumber number);
}
