package pl.cleankod.exchange.provider;

import pl.cleankod.account.core.domain.Money;
import pl.cleankod.exchange.core.domain.error.CurrencyConversionError;
import pl.cleankod.exchange.core.gateway.CurrencyConversionService;
import pl.cleankod.exchange.usecase.ConvertCurrencyUseCase;
import pl.cleankod.util.Result;

import java.math.BigDecimal;
import java.util.Currency;

public class CurrencyConversionStubService implements CurrencyConversionService {
    private static final BigDecimal PLN_TO_EUR_RATE = BigDecimal.valueOf(0.22d);
    private static final BigDecimal EUR_TO_PLN_RATE = BigDecimal.valueOf(4.58d);

    private final ConvertCurrencyUseCase convertCurrencyUseCase;

    public CurrencyConversionStubService(ConvertCurrencyUseCase convertCurrencyUseCase) {
        this.convertCurrencyUseCase = convertCurrencyUseCase;
    }

    @Override
    public Result<Money, CurrencyConversionError> convert(Money money, Currency targetCurrency) {
        return money.currency().equals(targetCurrency)
                ? Result.ok(money)
                : calculate(money, targetCurrency);
    }

    private Result<Money, CurrencyConversionError> calculate(Money money, Currency targetCurrency) {
         if("PLN".equals(targetCurrency.getCurrencyCode())) {
           return  convertCurrencyUseCase.convert(money, EUR_TO_PLN_RATE, targetCurrency );
        } else
          return  convertCurrencyUseCase.convert(money, PLN_TO_EUR_RATE, targetCurrency);
    }
}
