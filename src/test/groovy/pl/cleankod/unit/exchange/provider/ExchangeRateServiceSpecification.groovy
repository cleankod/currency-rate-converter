package pl.cleankod.unit.exchange.provider

import feign.FeignException
import pl.cleankod.exchange.core.usecase.exceptions.CurrencyConversionException
import pl.cleankod.exchange.provider.nbp.ExchangeRateService
import pl.cleankod.exchange.provider.nbp.ExchangeRatesNbpClient
import pl.cleankod.exchange.provider.nbp.model.Rate
import pl.cleankod.exchange.provider.nbp.model.RateWrapper
import spock.lang.Specification

class ExchangeRateServiceSpecification extends Specification {

    def exchangeRatesNbpClient = Mock(ExchangeRatesNbpClient)
    def service

    def setup() {
        service = new ExchangeRateService(exchangeRatesNbpClient)
    }

    def "should throw CurrencyConversionException when FeignException occurs"() {
        given:
        exchangeRatesNbpClient.fetch(_ as String, _ as String) >> { throw Mock(FeignException) }

        when:
        service.fetchRate("A", "EUR")

        then:
        def ex = thrown(CurrencyConversionException)
        ex.message == "Failed to fetch rate from NBP API"
    }

    def "should fetch rate successfully from NBP API"() {
        given:
        def rateWrapper = new RateWrapper("A", "EUR", "euro", [new Rate("026/A/NBP/2022", "2022-02-08", new BigDecimal("4.5452"))])
        exchangeRatesNbpClient.fetch(_ as String, _ as String) >> { rateWrapper }

        when:
        def result = service.fetchRate("A", "EUR")

        then:
        result == rateWrapper
    }

}
