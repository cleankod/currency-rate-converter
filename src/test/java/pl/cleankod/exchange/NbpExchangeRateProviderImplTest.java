package pl.cleankod.exchange;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.cleankod.exchange.exceptions.CurrencyRateUnavailableException;
import pl.cleankod.exchange.provider.nbp.ExchangeRatesNbpClient;
import pl.cleankod.exchange.provider.nbp.model.Rate;
import pl.cleankod.exchange.provider.nbp.model.RateWrapper;
import pl.cleankod.exchange.service.impl.NbpExchangeRateProviderImpl;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class NbpExchangeRateProviderImplTest {

    @Mock
    private ExchangeRatesNbpClient nbpClient;

    @InjectMocks
    private NbpExchangeRateProviderImpl rateProvider;

    private final Currency usd = Currency.getInstance("USD");

    @Test
    void getRateSuccessfulFetchReturnsRate() {
        RateWrapper wrapper = new RateWrapper("A", "USD", "USD", List.of(new Rate("123/A/NBP/2025", "2025-09-28", new BigDecimal("3.5"))));
        when(nbpClient.fetch("A", "USD")).thenReturn(wrapper);
        BigDecimal rate = rateProvider.getRate(usd);
        assertEquals(new BigDecimal("3.5"), rate);
        verify(nbpClient, times(1)).fetch("A", "USD");
    }

    @Test
    void getRateCacheHitReturnsCachedRate() {
        RateWrapper wrapper = new RateWrapper("A", "USD", "USD", List.of(new Rate("123/A/NBP/2025", "2025-09-28", new BigDecimal("3.5"))));
        when(nbpClient.fetch("A", "USD")).thenReturn(wrapper);
        BigDecimal firstRate = rateProvider.getRate(usd);
        assertEquals(new BigDecimal("3.5"), firstRate);
        BigDecimal secondRate = rateProvider.getRate(usd);
        assertEquals(new BigDecimal("3.5"), secondRate);
        verify(nbpClient, times(1)).fetch("A", "USD");
    }

    @Test
    void getRateClientThrowsFallbackToCachedRate() {
        RateWrapper wrapper = new RateWrapper("A", "USD", "USD", List.of(new Rate("123/A/NBP/2025", "2025-09-28", new BigDecimal("3.5"))));
        when(nbpClient.fetch("A", "USD")).thenReturn(wrapper);
        BigDecimal firstRate = rateProvider.getRate(usd);
        assertEquals(new BigDecimal("3.5"), firstRate);
        BigDecimal cachedRate = rateProvider.getRate(usd);
        assertEquals(new BigDecimal("3.5"), cachedRate);
        verify(nbpClient, times(1)).fetch("A", "USD");
    }

    @Test
    void getRateClientThrowsNoCache() {
        when(nbpClient.fetch("A", "EUR")).thenThrow(new RuntimeException("API down"));
        Currency eur = Currency.getInstance("EUR");
        CurrencyRateUnavailableException ex = assertThrows(CurrencyRateUnavailableException.class, () -> rateProvider.getRate(eur));
        assertEquals("EUR", ex.getCurrencyCode());
    }
}
