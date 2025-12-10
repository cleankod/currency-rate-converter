package pl.cleankod.exchange.usecase;

import pl.cleankod.account.core.domain.Money;
import pl.cleankod.exchange.core.domain.error.CurrencyConversionError;
import pl.cleankod.exchange.core.domain.error.CurrencyConversionException;
import pl.cleankod.util.Result;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Currency;


public class ConvertCurrencyUseCase {

    public Result<Money, CurrencyConversionError> convert(Money source, BigDecimal midRate, Currency targetCurrency){
        if(source.currency().getCurrencyCode().equals(targetCurrency.getCurrencyCode())){
            return Result.ok(source);
        }
        try {
          return Result.ok(Money.of(source.amount().divide(midRate, RoundingMode.HALF_EVEN), targetCurrency));
        } catch (ArithmeticException e) {
            return Result.error(new CurrencyConversionException());
        }
    }

}
