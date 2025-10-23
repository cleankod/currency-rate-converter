package pl.cleankod.exchange.provider;

import com.github.tomakehurst.wiremock.WireMockServer;
import feign.Feign;
import feign.jackson.JacksonDecoder;
import org.junit.jupiter.api.*;
import pl.cleankod.exchange.core.domain.Money;
import pl.cleankod.exchange.provider.nbp.ExchangeRatesNbpClient;

import java.math.BigDecimal;
import java.util.Currency;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class nbpApiIntegrationTest {

    private static WireMockServer wireMockServer;
    private ExchangeRatesNbpClient nbpClient;

    @BeforeAll
    static void setupServer() {
        wireMockServer = new WireMockServer(8089);
        wireMockServer.start();
        configureFor("localhost", 8089);
    }

    @AfterAll
    static void stopServer() {
        if (wireMockServer != null) {
            wireMockServer.stop();
        }
    }

    @BeforeEach
    void setupClient() {
        // Feign client pointing to WireMock stub
        nbpClient = Feign.builder()
                .decoder(new JacksonDecoder())
                .target(ExchangeRatesNbpClient.class, "http://localhost:8089");

        // Stub the NBP API response
        String jsonResponse = """
                {
                    "table":"A",
                    "currency":"euro",
                    "code":"EUR",
                    "rates":[{"no":"001/A/NBP/2022","effectiveDate":"2022-02-08","mid":4.5}]
                }
                """;

        wireMockServer.stubFor(get(urlEqualTo("/exchangerates/rates/A/EUR/2022-02-08"))
                .willReturn(aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody(jsonResponse)
                        .withStatus(200)));
    }

    @Test
    void shouldConvertPLNtoEURUsingStub() {
        // Currency conversion service
        CurrencyConversionNbpService service = new CurrencyConversionNbpService(nbpClient);
        Money sourceMoney = new Money(new BigDecimal("100"), Currency.getInstance("PLN"));

        // Convert PLN to EUR
        Money result = service.convert(sourceMoney, Currency.getInstance("EUR"));

        // Assertions
        assertNotNull(result, "Conversion result should not be null");
        assertTrue(result.amount().compareTo(BigDecimal.ZERO) > 0, "Converted amount must be positive");

        // Print result
        System.out.printf("Converted: %s %s -> %s %s%n",
                sourceMoney.amount(), sourceMoney.currency(),
                result.amount(), result.currency());
    }
}