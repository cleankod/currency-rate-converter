package pl.cleankod.exchange.provider;

import feign.FeignException;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import pl.cleankod.exchange.core.domain.Money;
import pl.cleankod.exchange.core.gateway.CurrencyConversionService;
import pl.cleankod.exchange.core.usecase.CurrencyConversionException;
import pl.cleankod.exchange.provider.nbp.ExchangeRatesNbpClient;
import pl.cleankod.exchange.provider.nbp.model.RateWrapper;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Currency;

@Service
@Profile("!test")
public class CurrencyConversionNbpService implements CurrencyConversionService {
    private final ExchangeRatesNbpClient exchangeRatesNbpClient;

    public CurrencyConversionNbpService(ExchangeRatesNbpClient exchangeRatesNbpClient) {
        this.exchangeRatesNbpClient = exchangeRatesNbpClient;
    }

    @Override
    @CircuitBreaker(name = "currencyConversionService", fallbackMethod = "fallbackConvert")
    @Cacheable(value = "currencyRates", key = "#targetCurrency.getCurrencyCode() + #lastBusinessDay")
    public Money convert(Money money, Currency targetCurrency) {

        String lastBusinessDay = getLastBusinessDay();

        try {
            // Fetch the rate from NBP
            RateWrapper rateWrapper = exchangeRatesNbpClient.fetch("A", targetCurrency.getCurrencyCode(), lastBusinessDay);
            if (rateWrapper == null || rateWrapper.rates().isEmpty()) {
                throw new IllegalStateException("No rates available from NBP for " + targetCurrency.getCurrencyCode() + " on " + lastBusinessDay);
            }

            // Get the rate from result
            BigDecimal rate = rateWrapper.rates().get(0).mid();

            BigDecimal calculatedRate = money.amount().divide(rate, RoundingMode.HALF_DOWN);
            return new Money(calculatedRate, targetCurrency);

        } catch (FeignException fe) {
            throw new CurrencyConversionException(money.currency(), targetCurrency);
        }
    }

    public Money fallbackConvert(Exception ex) {
        System.out.println("Fallback method called due to" + ex.getMessage());
        throw new CurrencyConversionException("Currency conversion failed and fallback was triggered." + ex);
    }

    private String getLastBusinessDay() {
        LocalDate today = LocalDate.now();
        LocalDate lastBusinessDay = today;

        if (today.getDayOfWeek().getValue() == 6) {
            lastBusinessDay = today.minusDays(1); // Go to Friday
        }
        else if (today.getDayOfWeek().getValue() == 7) {
            lastBusinessDay = today.minusDays(2); // Go to Friday
        }

        while (isHoliday(lastBusinessDay)) {
            lastBusinessDay = lastBusinessDay.minusDays(1); // Keep going back until we find a valid business day
        }

        return lastBusinessDay.format(DateTimeFormatter.ISO_LOCAL_DATE);
    }

    private boolean isHoliday(LocalDate date) {
        // Ideally use a proper holiday API or a database to check for holidays
        return (date.getMonthValue() == 12 && date.getDayOfMonth() == 25)
                || (date.getMonthValue() == 1 && date.getDayOfMonth() == 1);
    }


}
