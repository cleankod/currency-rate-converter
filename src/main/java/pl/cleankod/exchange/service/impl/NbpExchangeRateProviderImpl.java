package pl.cleankod.exchange.service.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pl.cleankod.exchange.exceptions.CurrencyRateUnavailableException;
import pl.cleankod.exchange.provider.nbp.ExchangeRatesNbpClient;
import pl.cleankod.exchange.provider.nbp.model.RateWrapper;
import pl.cleankod.exchange.service.ExchangeRateProvider;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.Currency;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class NbpExchangeRateProviderImpl implements ExchangeRateProvider {

    private static final Logger log = LoggerFactory.getLogger(NbpExchangeRateProviderImpl.class);

    private final ExchangeRatesNbpClient nbpClient;
    private final Map<String, CachedRate> cache = new ConcurrentHashMap<>();
    private static final Duration CACHE_TTL = Duration.ofDays(1);

    public NbpExchangeRateProviderImpl(ExchangeRatesNbpClient nbpClient) {
        this.nbpClient = nbpClient;
    }

    @Override
    public BigDecimal getRate(Currency currency) {
        String code = currency.getCurrencyCode();
        return cache.compute(code, (k, cached) -> {
            if (cached != null && Instant.now().isBefore(cached.timestamp.plus(CACHE_TTL))) {
                log.debug("Using cached rate for {}: {}", code, cached.rate);
                return cached;
            }
            try {
                log.debug("Fetching rate from NBP API for {}", code);
                RateWrapper wrapper = nbpClient.fetch("A", code);
                BigDecimal rate = wrapper.rates().get(0).mid();
                log.info("Fetched rate for {}: {}", code, rate);
                return new CachedRate(rate, Instant.now());
            } catch (Exception e) {
                log.error("Failed to fetch rate for {}", code, e);
                if (cached != null) {
                    log.warn("Falling back to stale cached rate for {}", code);
                    return cached;
                }
                throw new CurrencyRateUnavailableException(code, e);
            }
        }).rate();
    }

    private record CachedRate(BigDecimal rate, Instant timestamp) {}
}

