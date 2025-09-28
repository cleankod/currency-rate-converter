package pl.cleankod.exchange.provider;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import pl.cleankod.exchange.core.domain.Money;
import pl.cleankod.exchange.core.gateway.CurrencyConversionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pl.cleankod.exchange.service.ExchangeRateProvider;


import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Currency;

public class CurrencyConversionNbpService implements CurrencyConversionService {
    private static final Logger log = LoggerFactory.getLogger(CurrencyConversionNbpService.class);

    private final ExchangeRateProvider rateProvider;
    private final Currency baseCurrency;

    public CurrencyConversionNbpService(ExchangeRateProvider rateProvider, Currency baseCurrency) {
        this.rateProvider = rateProvider;
        this.baseCurrency= baseCurrency;
    }

    @Override
    @CircuitBreaker(name = "nbpService", fallbackMethod = "fallbackConvert")
    public Money convert(Money money, Currency targetCurrency) {
        log.info("Converting {} {} to {}", money.amount(), money.currency(), targetCurrency);
        if (money.currency().equals(targetCurrency)) {
            return money;
        }
        BigDecimal amountInBase = money.amount();
        amountInBase = getConvertedBaseCurrencyAmount(money, amountInBase);
        BigDecimal finalAmount = getConvertedCurrencyAmount(targetCurrency, amountInBase);
        finalAmount = finalAmount.setScale(2, RoundingMode.HALF_UP);
        log.info("Converted amount: {} {}", finalAmount, targetCurrency);
        return Money.of(finalAmount, targetCurrency);

    }

    private BigDecimal getConvertedCurrencyAmount(Currency targetCurrency, BigDecimal amountInBase) {
        BigDecimal finalAmount;
        if (targetCurrency.equals(baseCurrency)) {
            return amountInBase;
        }
        BigDecimal rateToTarget = rateProvider.getRate(targetCurrency);
        if (rateToTarget.compareTo(BigDecimal.ZERO) == 0) {
            throw new ArithmeticException("Mid rate returned by NBP API is zero");
        }
        finalAmount = amountInBase.divide(rateToTarget, 10, RoundingMode.HALF_UP);
        return finalAmount;
    }

    private BigDecimal getConvertedBaseCurrencyAmount(Money money, BigDecimal amountInBase) {
        if (!money.currency().equals(baseCurrency)) {
            BigDecimal rateToBase = rateProvider.getRate(money.currency());
            amountInBase = money.amount().multiply(rateToBase).setScale(2, RoundingMode.HALF_UP);
            log.debug("Amount in base currency {}: {}", baseCurrency, amountInBase);
        }
        return amountInBase;
    }

    private Money fallbackConvert(Money money, Currency targetCurrency, Throwable t) {
        log.warn("Conversion failed for {} -> {}. Returning original value. Cause: {}",
                money.currency(), targetCurrency, t.getMessage());
        return money;
    }
}
