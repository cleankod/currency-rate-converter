package pl.cleankod.exchange.provider;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import pl.cleankod.exchange.core.domain.Money;
import pl.cleankod.exchange.core.gateway.CurrencyConversionService;
import pl.cleankod.exchange.core.usecase.CurrencyConversionException;
import pl.cleankod.exchange.provider.nbp.ExchangeRatesNbpClient;
import pl.cleankod.exchange.provider.nbp.model.RateWrapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.Instant;
import java.util.Currency;
import java.util.HashMap;
import java.util.Map;

public class CurrencyConversionNbpService implements CurrencyConversionService {
    private static final Logger log = LoggerFactory.getLogger(CurrencyConversionNbpService.class);

    private final ExchangeRatesNbpClient exchangeRatesNbpClient;
    private final Currency baseCurrency;
    private final Map<String, CachedRate> rateCache = new HashMap<>();
    private static final Duration CACHE_TTL = Duration.ofDays(1);

    public CurrencyConversionNbpService(ExchangeRatesNbpClient exchangeRatesNbpClient, Currency baseCurrency) {
        this.exchangeRatesNbpClient = exchangeRatesNbpClient;
        this.baseCurrency= baseCurrency;
    }

    @Override
    @CircuitBreaker(name = "nbpService", fallbackMethod = "fallbackConvert")
    public Money convert(Money money, Currency targetCurrency) {
        log.info("Converting {} {} to {}", money.amount(), money.currency(), targetCurrency);

        if (money.currency().equals(targetCurrency)) {
            return money;
        }

        try {
            BigDecimal amountInBase = money.amount();
            if (!money.currency().equals(baseCurrency)) {
                BigDecimal rateToBase = fetchRate(money.currency());
                amountInBase = money.amount().multiply(rateToBase).setScale(2, RoundingMode.HALF_UP);
                log.debug("Amount in base currency {}: {}", baseCurrency, amountInBase);
            }
            BigDecimal finalAmount = amountInBase;
            if (!targetCurrency.equals(baseCurrency)) {
                BigDecimal rateToTarget = fetchRate(targetCurrency);
                if (rateToTarget.compareTo(BigDecimal.ZERO) == 0) {
                    throw new ArithmeticException("Mid rate returned by NBP API is zero");
                }
                finalAmount = amountInBase.divide(rateToTarget, 10, RoundingMode.HALF_UP);
            }
            finalAmount = finalAmount.setScale(2, RoundingMode.HALF_UP);
            log.info("Converted amount: {} {}", finalAmount, targetCurrency);
            return Money.of(finalAmount, targetCurrency);

        } catch (Exception e) {
            log.error("Conversion failed from {} to {}", money.currency(), targetCurrency, e);
            throw new CurrencyConversionException(money.currency(), targetCurrency, e);
        }
    }

    private BigDecimal fetchRate(Currency targetCurrency) {
        String code = targetCurrency.getCurrencyCode();

        CachedRate cached = rateCache.get(code);
        if (cached != null && Instant.now().isBefore(cached.timestamp.plus(CACHE_TTL))) {
            log.debug("Using cached rate for currency {}: {}", code, cached.rate);
            return cached.rate;
        }
        try {
            log.debug("Fetching rate from NBP API for currency {}", code);
            RateWrapper rateWrapper = exchangeRatesNbpClient.fetch("A", code);
            BigDecimal rate = rateWrapper.rates().get(0).mid();
            log.info("Fetched rate from NBP API for {}: {}", code, rate);
            rateCache.put(code, new CachedRate(rate, Instant.now()));
            return rate;
        } catch (Exception e) {
            log.error("Error fetching rate from NBP API for {}: {}", code, e.getMessage(), e);
            throw new CurrencyConversionException(baseCurrency, targetCurrency, e);
        }
    }

    private Money fallbackConvert(Money money, Currency targetCurrency, Throwable t) {
        BigDecimal fallbackAmount = money.amount();
        log.warn("Fallback triggered for converting {} {} to {}: {}", money.amount(), money.currency(), targetCurrency, t.getMessage());
        return Money.of(fallbackAmount, targetCurrency);
    }

    private record CachedRate(BigDecimal rate, Instant timestamp) {
    }
}
