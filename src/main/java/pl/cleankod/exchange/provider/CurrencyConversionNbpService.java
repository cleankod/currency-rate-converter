package pl.cleankod.exchange.provider;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pl.cleankod.exchange.core.domain.Money;
import pl.cleankod.exchange.core.gateway.CurrencyConversionService;
import pl.cleankod.exchange.provider.nbp.ExchangeRatesNbpClient;
import pl.cleankod.exchange.provider.nbp.model.RateWrapper;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Currency;

public class CurrencyConversionNbpService implements CurrencyConversionService {
    private final ExchangeRatesNbpClient exchangeRatesNbpClient;

    private static final Logger logger = LoggerFactory.getLogger(CurrencyConversionNbpService.class);


    public CurrencyConversionNbpService(ExchangeRatesNbpClient exchangeRatesNbpClient) {
        this.exchangeRatesNbpClient = exchangeRatesNbpClient;
    }


    public Money convert(Money money, Currency targetCurrency) {
        logger.info("Converting {} {} → {}",money.amount(), money.currency().getCurrencyCode(), targetCurrency.getCurrencyCode());

        try {
            // Validate input
            if (money == null || targetCurrency == null) {
                throw new IllegalArgumentException("Money and targetCurrency cannot be null");
            }

            // Fetch exchange rate
            RateWrapper rateWrapper = exchangeRatesNbpClient.fetch("A", targetCurrency.getCurrencyCode());
            if (rateWrapper == null || rateWrapper.rates() == null || rateWrapper.rates().isEmpty()) {
                throw new RuntimeException("No exchange rate data found for currency: " + targetCurrency.getCurrencyCode());
            }

            BigDecimal midRate = rateWrapper.rates().get(0).mid();
            if (midRate == null || midRate.compareTo(BigDecimal.ZERO) == 0) {
                throw new ArithmeticException("Invalid exchange rate value: " + midRate);
            }

            // Perform conversion
            BigDecimal calculatedRate = money.amount().divide(midRate, RoundingMode.HALF_UP);
            Money converted = new Money(calculatedRate, targetCurrency);

            logger.info("Converted successfully: {} {} = {} {}",
                    money.amount(), money.currency().getCurrencyCode(),
                    calculatedRate, targetCurrency.getCurrencyCode());

            return converted;
        }
        catch (IllegalArgumentException | ArithmeticException e) {
            logger.error("Validation error during conversion: {}", e.getMessage(), e);
            throw e;
        }
        catch (Exception e) {
            logger.error("Unexpected error during currency conversion: {}", e.getMessage(), e);
            throw new RuntimeException("Currency conversion failed. Please try again later.", e);
        }
    }


//    @Override
//    public Money convert(Money money, Currency targetCurrency) {
//        RateWrapper rateWrapper = exchangeRatesNbpClient.fetch("A", targetCurrency.getCurrencyCode());
//        BigDecimal midRate = rateWrapper.rates().get(0).mid();
//        BigDecimal calculatedRate = money.amount().divide(midRate, RoundingMode.HALF_UP);
//        return new Money(calculatedRate, targetCurrency);
//    }
}
