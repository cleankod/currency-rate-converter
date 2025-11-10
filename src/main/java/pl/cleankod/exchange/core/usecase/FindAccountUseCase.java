package pl.cleankod.exchange.core.usecase;

import lombok.RequiredArgsConstructor;
import pl.cleankod.exchange.core.domain.Account;
import pl.cleankod.exchange.core.gateway.AccountRepository;

import java.util.Optional;

@RequiredArgsConstructor
public class FindAccountUseCase {
    private final AccountRepository accountRepository;

    public Optional<Account> execute(Account.Id id) {
        return accountRepository.find(id);
    }

    public Optional<Account> execute(Account.Number number) {
        return accountRepository.find(number);
    }
}
