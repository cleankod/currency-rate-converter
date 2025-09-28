package pl.cleankod.exchange.service;

import java.math.BigDecimal;
import java.util.Currency;

public interface ExchangeRateProvider {
    BigDecimal getRate(Currency currency);
}
