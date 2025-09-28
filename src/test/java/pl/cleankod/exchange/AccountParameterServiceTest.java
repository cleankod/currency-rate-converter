package pl.cleankod.exchange;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.cleankod.exchange.core.domain.Account;
import pl.cleankod.exchange.core.usecase.FindAccountAndConvertCurrencyUseCase;
import pl.cleankod.exchange.core.usecase.FindAccountUseCase;
import pl.cleankod.exchange.service.impl.AccountParameterService;

import java.util.Currency;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AccountParameterServiceTest {

    @Mock
    private FindAccountUseCase findAccountUseCase;

    @Mock
    private FindAccountAndConvertCurrencyUseCase findAccountAndConvertCurrencyUseCase;

    @InjectMocks
    private AccountParameterService accountService;


    @Test
    void findByIdWithoutCurrency() {
        String id = "11111111-1111-1111-1111-111111111111";
        Account account = new Account(Account.Id.of(id), Account.Number.of("12 3456 7890 1234 5678 9012 3456"), null);

        when(findAccountUseCase.execute(Account.Id.of(id))).thenReturn(Optional.of(account));

        Optional<Account> result = accountService.findById(id, null);

        assertTrue(result.isPresent());
        assertEquals(account, result.get());

        verify(findAccountUseCase, times(1)).execute(Account.Id.of(id));
        verifyNoInteractions(findAccountAndConvertCurrencyUseCase);
    }

    @Test
    void findByIdWithCurrency() {
        String id = "11111111-1111-1111-1111-111111111111";
        String currencyCode = "USD";
        Account account = new Account(Account.Id.of(id), Account.Number.of("12 3456 7890 1234 5678 9012 3456"), null);

        when(findAccountAndConvertCurrencyUseCase.execute(Account.Id.of(id), Currency.getInstance(currencyCode)))
                .thenReturn(Optional.of(account));

        Optional<Account> result = accountService.findById(id, currencyCode);

        assertTrue(result.isPresent());
        assertEquals(account, result.get());

        verify(findAccountAndConvertCurrencyUseCase, times(1))
                .execute(Account.Id.of(id), Currency.getInstance(currencyCode));
        verifyNoInteractions(findAccountUseCase);
    }


    @Test
    void findByNumberWithoutCurrency() {
        Account.Number number = Account.Number.of("12 3456 7890 1234 5678 9012 3456");
        Account account = new Account(Account.Id.of("11111111-1111-1111-1111-111111111111"), number, null);

        when(findAccountUseCase.execute(number)).thenReturn(Optional.of(account));

        Optional<Account> result = accountService.findByNumber(number, null);

        assertTrue(result.isPresent());
        assertEquals(account, result.get());

        verify(findAccountUseCase, times(1)).execute(number);
        verifyNoInteractions(findAccountAndConvertCurrencyUseCase);
    }

    @Test
    void findByNumberWithCurrency() {
        Account.Number number = Account.Number.of("12 3456 7890 1234 5678 9012 3456");
        String currencyCode = "EUR";
        Account account = new Account(Account.Id.of("11111111-1111-1111-1111-111111111111"), number, null);

        when(findAccountAndConvertCurrencyUseCase.execute(number, Currency.getInstance(currencyCode)))
                .thenReturn(Optional.of(account));

        Optional<Account> result = accountService.findByNumber(number, currencyCode);

        assertTrue(result.isPresent());
        assertEquals(account, result.get());

        verify(findAccountAndConvertCurrencyUseCase, times(1))
                .execute(number, Currency.getInstance(currencyCode));
        verifyNoInteractions(findAccountUseCase);
    }

    @Test
    void findByIdNotFound() {
        String id = "11111111-1111-1111-1111-111111111111";
        when(findAccountUseCase.execute(Account.Id.of(id))).thenReturn(Optional.empty());

        Optional<Account> result = accountService.findById(id, null);

        assertTrue(result.isEmpty());
    }

    @Test
    void findByNumberNotFound() {
        Account.Number number = Account.Number.of("12 3456 7890 1234 5678 9012 3456");
        when(findAccountUseCase.execute(number)).thenReturn(Optional.empty());

        Optional<Account> result = accountService.findByNumber(number, null);

        assertTrue(result.isEmpty());
    }
}
