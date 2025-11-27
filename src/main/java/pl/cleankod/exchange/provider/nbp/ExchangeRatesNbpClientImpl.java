package pl.cleankod.exchange.provider.nbp;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.cache.annotation.Cacheable;
import pl.cleankod.exchange.provider.nbp.model.RateWrapper;

public class ExchangeRatesNbpClientImpl implements ExchangeRatesNbpClient {

    @Override
    @CircuitBreaker(name = "nbpApiClient", fallbackMethod = "fallbackGetRates")
    @Cacheable(cacheNames = "exchangeRates", key = "#table + '_' + #currency")
    public RateWrapper fetch(String table, String currency) {
        return null;
    }
    public RateWrapper fallbackGetRates(String currencyCode, Throwable t) {
        // Handle fallback, e.g., return cached data or a default response
        return null;
    }
}
