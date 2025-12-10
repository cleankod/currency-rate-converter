package pl.cleankod.account.usecase;

import pl.cleankod.AppError;
import pl.cleankod.account.core.domain.Account;
import pl.cleankod.account.core.domain.AccountId;
import pl.cleankod.account.core.domain.AccountNumber;
import pl.cleankod.account.core.gateway.AccountRepository;
import pl.cleankod.util.Result;

public class FindAccountUseCase {
    private final AccountRepository accountRepository;

    public FindAccountUseCase(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    public Result<Account, AppError> execute(AccountId id) {
        return accountRepository.find(id);
    }

    public Result<Account, AppError> execute(AccountNumber number) {
        return accountRepository.find(number);
    }
}
