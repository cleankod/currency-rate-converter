package pl.cleankod.account.provider;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pl.cleankod.AppError;
import pl.cleankod.account.core.domain.Account;
import pl.cleankod.account.core.domain.AccountId;
import pl.cleankod.account.core.domain.AccountNumber;
import pl.cleankod.account.core.domain.Money;
import pl.cleankod.account.core.gateway.AccountRepository;
import pl.cleankod.account.core.error.AccountNotFoundError;
import pl.cleankod.util.Result;

import java.util.Set;

public class AccountInMemoryRepository implements AccountRepository {

    private static final Logger log = LoggerFactory.getLogger(AccountInMemoryRepository.class);
    private final Set<Account> accounts = Set.of(
            new Account(
                    AccountId.of("fa07c538-8ce4-11ec-9ad5-4f5a625cd744"),
                    AccountNumber.of("65 1090 1665 0000 0001 0373 7343"),
                    Money.of("123.45", "PLN")
            ),
            new Account(
                    AccountId.of("78743420-8ce9-11ec-b0d0-57b77255c208"),
                    AccountNumber.of("75 1240 2034 1111 0000 0306 8582"),
                    Money.of("456.78", "EUR")
            )
    );

    @Override
    public Result<Account, AppError> find(AccountId id) {
        log.debug("checking account info in repository for id: {}", id);
        return  accounts.stream()
                .filter(acc -> acc.id().equals(id))
                .findFirst()
                .<Result<Account, AppError>>map(Result::ok)
                .orElseGet(() -> Result.error(new AccountNotFoundError()));
    }

    @Override
    public Result<Account, AppError> find(AccountNumber number) {
        log.debug("checking account info in repository for number: {}", number);
        return accounts.stream()
                .filter(account -> account.number().equals(number))
                .findFirst()
                .<Result<Account, AppError>>map(Result::ok)
                .orElseGet(() -> Result.error(new AccountNotFoundError()));
    }
}
