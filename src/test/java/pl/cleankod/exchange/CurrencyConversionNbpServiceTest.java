package pl.cleankod.exchange;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.cleankod.exchange.core.domain.Money;
import pl.cleankod.exchange.exceptions.CurrencyRateUnavailableException;
import pl.cleankod.exchange.provider.CurrencyConversionNbpService;
import pl.cleankod.exchange.service.ExchangeRateProvider;

import java.math.BigDecimal;
import java.util.Currency;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CurrencyConversionNbpServiceTest {

    @Mock
    private ExchangeRateProvider rateProvider;

    @InjectMocks
    private CurrencyConversionNbpService conversionService;
    private final Currency USD = Currency.getInstance("USD");
    private final Currency EUR = Currency.getInstance("EUR");
    private final Currency PLN = Currency.getInstance("PLN");


    @Test
    void convert_sameCurrency_returnsSameMoney() {
        Money money = Money.of(new BigDecimal("100"), USD);
        Money result = conversionService.convert(money, USD);
        assertEquals(money, result);
        verifyNoInteractions(rateProvider);
    }

    @Test
    void convert_nonBaseToOtherCurrency() {
        Money money = Money.of(new BigDecimal("100"), USD);
        Currency base = PLN;
        Currency target = EUR;
        when(rateProvider.getRate(USD)).thenReturn(new BigDecimal("4"));
        when(rateProvider.getRate(EUR)).thenReturn(new BigDecimal("2"));
        Money result = conversionService.convert(money, target);
        assertEquals(new BigDecimal("200.00"), result.amount());
        assertEquals(EUR, result.currency());
        verify(rateProvider, times(1)).getRate(USD);
        verify(rateProvider, times(1)).getRate(EUR);
    }

    @Test
    void convert_otherCurrencyToBase() {
        Money money = Money.of(new BigDecimal("100"), EUR);
        when(rateProvider.getRate(EUR)).thenReturn(new BigDecimal("2")); // EUR → PLN
        when(rateProvider.getRate(USD)).thenReturn(new BigDecimal("4")); // PLN → USD
        Money result = conversionService.convert(money, USD);
        assertEquals(new BigDecimal("50.00"), result.amount());
        assertEquals(USD, result.currency());
        verify(rateProvider, times(1)).getRate(EUR);
        verify(rateProvider, times(1)).getRate(USD);
    }


    @Test
    void convert_otherCurrencyToOtherCurrency() {
        Money money = Money.of(new BigDecimal("100"), EUR);
        when(rateProvider.getRate(EUR)).thenReturn(new BigDecimal("2"));
        when(rateProvider.getRate(Currency.getInstance("GBP"))).thenReturn(new BigDecimal("4")); // 1 GBP = 4 USD
        Money result = conversionService.convert(money, Currency.getInstance("GBP"));
        assertEquals(new BigDecimal("50.00"), result.amount());
        assertEquals(Currency.getInstance("GBP"), result.currency());
        verify(rateProvider, times(1)).getRate(EUR);
        verify(rateProvider, times(1)).getRate(Currency.getInstance("GBP"));
    }

}
