package pl.cleankod.unit.exchange.provider


import io.github.resilience4j.circuitbreaker.CircuitBreaker
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry
import pl.cleankod.exchange.core.domain.Money
import pl.cleankod.exchange.core.usecase.exceptions.CurrencyConversionException
import pl.cleankod.exchange.provider.CurrencyConversionNbpService
import pl.cleankod.exchange.provider.nbp.ExchangeRateService
import pl.cleankod.exchange.provider.nbp.model.Rate
import pl.cleankod.exchange.provider.nbp.model.RateWrapper
import spock.lang.Specification

import java.util.function.Supplier

class CurrencyConversionNbpServiceSpecification extends Specification {

    def exchangeRateService = Mock(ExchangeRateService)
    def circuitBreakerRegistry = Mock(CircuitBreakerRegistry)
    def circuitBreaker = Mock(CircuitBreaker)
    def service

    def setup() {
        circuitBreakerRegistry.circuitBreaker("nbpApi") >> circuitBreaker
        service = new CurrencyConversionNbpService(exchangeRateService, circuitBreakerRegistry)
    }

    def "should convert PLN to EUR correctly"() {
        given:
        def money = Money.of("123.45", "PLN")
        def rateWrapper = new RateWrapper("A", "EUR", "euro", [new Rate("026/A/NBP/2022", "2022-02-08", new BigDecimal("4.5274"))])
        circuitBreaker.decorateSupplier(_ as CircuitBreaker, _ as Supplier<Object>) >> { supplier -> supplier }
        exchangeRateService.fetchRate(_ as String, _ as String) >> rateWrapper

        when:
        def result = service.convert(money, Currency.getInstance("EUR"))

        then:
        result.amount() == new BigDecimal("27.27")
        result.currency() == Currency.getInstance("EUR")
    }

    def "should throw CurrencyConversionException when rateWrapper is null"() {
        given:
        def money = Money.of("100.00", "PLN")
        circuitBreaker.decorateSupplier(_ as CircuitBreaker, _ as Supplier<Object>) >> { supplier -> supplier }
        exchangeRateService.fetchRate(_ as String, _ as String) >> null

        when:
        service.convert(money, Currency.getInstance("EUR"))

        then:
        thrown(CurrencyConversionException)
    }

    def "should throw CurrencyConversionException when rateWrapper has empty rates"() {
        given:
        def money = Money.of("100.00", "PLN")
        def rateWrapper = new RateWrapper("A", "EUR", "euro", [])
        circuitBreaker.decorateSupplier(_ as CircuitBreaker, _ as Supplier<Object>) >> { supplier -> supplier }
        exchangeRateService.fetchRate(_ as String, _ as String) >> rateWrapper

        when:
        service.convert(money, Currency.getInstance("EUR"))

        then:
        def ex = thrown(CurrencyConversionException)
        ex.message == "No rates from NBP API"
    }

}
