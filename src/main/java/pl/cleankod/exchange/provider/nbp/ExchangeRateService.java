package pl.cleankod.exchange.provider.nbp;

import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import pl.cleankod.exchange.core.usecase.exceptions.CurrencyConversionException;
import pl.cleankod.exchange.provider.nbp.model.RateWrapper;

@Service
@Slf4j
@RequiredArgsConstructor
public class ExchangeRateService {

    private final ExchangeRatesNbpClient exchangeRatesNbpClient;

    @Cacheable(value = "exchangeRates", key = "#table + '-' + #currency")
    public RateWrapper fetchRate(String table, String currency) {
        log.info("Fetching currency rate for currency=[{}] from NBP API", currency);
        try {
            return exchangeRatesNbpClient.fetch(table, currency);
        } catch (FeignException e) {
            log.error("Failed to fetch rate from NBP API for {} {}", table, currency, e);
            throw new CurrencyConversionException("Failed to fetch rate from NBP API", e);
        }
    }
}
