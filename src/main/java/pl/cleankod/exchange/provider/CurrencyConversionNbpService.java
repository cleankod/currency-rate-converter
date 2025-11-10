package pl.cleankod.exchange.provider;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import lombok.extern.slf4j.Slf4j;
import pl.cleankod.exchange.core.domain.Money;
import pl.cleankod.exchange.core.gateway.CurrencyConversionService;
import pl.cleankod.exchange.core.usecase.exceptions.CurrencyConversionException;
import pl.cleankod.exchange.provider.nbp.ExchangeRateService;
import pl.cleankod.exchange.provider.nbp.model.RateWrapper;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Currency;
import java.util.Objects;

@Slf4j
public class CurrencyConversionNbpService implements CurrencyConversionService {
    private final ExchangeRateService exchangeRateService;
    private final CircuitBreaker circuitBreaker;
    private static final String currencyTable = "A";

    public CurrencyConversionNbpService(ExchangeRateService exchangeRateService,
                                        CircuitBreakerRegistry circuitBreakerRegistry) {
        this.exchangeRateService = exchangeRateService;
        String circuitBreakerName = System.getProperty("provider.nbp-api.circuitbreaker-name", "nbpApi");
        this.circuitBreaker = circuitBreakerRegistry.circuitBreaker(circuitBreakerName);
    }

    @Override
    public Money convert(Money money, Currency targetCurrency) {
        log.debug("Converting money=[{}] from currency=[{}] to currency=[{}]", money.amount(), money.currency(), targetCurrency);

        RateWrapper rateWrapper = CircuitBreaker
                .decorateSupplier(circuitBreaker, () -> exchangeRateService.fetchRate(currencyTable, targetCurrency.getCurrencyCode()))
                .get();

        if (Objects.isNull(rateWrapper) || rateWrapper.rates().isEmpty()) {
            log.error("No rates from NBP API");
            throw new CurrencyConversionException("No rates from NBP API");
        }

        BigDecimal midRate = rateWrapper.rates().get(0).mid();
        BigDecimal calculatedRate = money.amount().divide(midRate, 2, RoundingMode.HALF_EVEN);
        log.info("Currency rate=[{}], calculatedRate=[{}]", midRate, calculatedRate);
        return new Money(calculatedRate, targetCurrency);
    }
}
