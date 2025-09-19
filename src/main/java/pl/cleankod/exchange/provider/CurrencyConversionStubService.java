package pl.cleankod.exchange.provider;

import org.springframework.beans.factory.annotation.Value;
import pl.cleankod.exchange.core.domain.Money;
import pl.cleankod.exchange.core.gateway.CurrencyConversionService;
import pl.cleankod.exchange.core.usecase.CurrencyConversionException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Currency;

public class CurrencyConversionStubService implements CurrencyConversionService {
    private static final BigDecimal PLN_TO_EUR_RATE = BigDecimal.valueOf(0.22d);
    private static final BigDecimal EUR_TO_PLN_RATE = BigDecimal.valueOf(4.58d);
    @Value("${app.base-currency}")
    private Currency baseCurrency;


    @Override
    public Money convert(Money money, Currency targetCurrency) {
        return money.currency().equals(targetCurrency)
                ? money
                : calculate(money, targetCurrency);
    }

    private Money calculate(Money money, Currency targetCurrency) {
        try {
            BigDecimal rate = "PLN".equals(targetCurrency.getCurrencyCode()) ? EUR_TO_PLN_RATE : PLN_TO_EUR_RATE;
            if (rate.compareTo(BigDecimal.ZERO) == 0) {
                throw new ArithmeticException("Conversion rate cannot be zero");
            }
            return Money.of(money.amount().multiply(rate).setScale(2, RoundingMode.HALF_UP), targetCurrency);
        } catch (Exception e) {
            throw new CurrencyConversionException(money.currency(), targetCurrency, e);
        }
    }
}
