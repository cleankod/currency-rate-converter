package pl.cleankod.exchange.provider;

import feign.FeignException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pl.cleankod.account.core.domain.Money;
import pl.cleankod.CaffeineCacheManager;
import pl.cleankod.exchange.core.domain.error.CurrencyConversionError;
import pl.cleankod.exchange.core.domain.error.NbpAPIException;
import pl.cleankod.exchange.core.domain.error.NbpNoDataFoundException;
import pl.cleankod.exchange.core.gateway.CurrencyConversionService;
import pl.cleankod.exchange.core.gateway.ExchangeRatesNbpClient;
import pl.cleankod.exchange.usecase.ConvertCurrencyUseCase;
import pl.cleankod.util.Result;

import java.math.BigDecimal;
import java.util.Currency;

public class CurrencyConversionNbpService implements CurrencyConversionService {

    private final Logger log = LoggerFactory.getLogger(CurrencyConversionNbpService.class);

    private final ExchangeRatesNbpClient exchangeRatesNbpClient;
    private final ConvertCurrencyUseCase convertCurrencyUseCase;
    private final CaffeineCacheManager cacheManager;

    public CurrencyConversionNbpService(ExchangeRatesNbpClient exchangeRatesNbpClient, ConvertCurrencyUseCase convertCurrencyUseCase, CaffeineCacheManager cacheManager) {
        this.exchangeRatesNbpClient = exchangeRatesNbpClient;
        this.convertCurrencyUseCase = convertCurrencyUseCase;
        this.cacheManager = cacheManager;
    }

    @Override
    public Result<Money, CurrencyConversionError> convert(Money money, Currency targetCurrency) {
        BigDecimal midRate;
        try {
            midRate = getMidRate(money.currency(), targetCurrency);
            return convertCurrencyUseCase.convert(money, midRate, targetCurrency);
        } catch (FeignException.BadRequest e) {
            log.error("Bad Request sent to NBP.");
            return Result.error(new NbpAPIException());
        } catch (FeignException.NotFound e) {
            log.error("Data not found in NBP for source currency {}.", money.currency().getCurrencyCode());
            return Result.error(new NbpNoDataFoundException());
        }
    }

    private BigDecimal getMidRate(Currency base, Currency target) {
        String key = base + "-" + target;
        return cacheManager.getOrLoad(key, () -> {
            var wrapper = exchangeRatesNbpClient.fetch("A", target.getCurrencyCode());
            return wrapper.rates().get(0).mid();
        });
    }

}
