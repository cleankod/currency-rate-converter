package pl.cleankod.integration.exchange.provider

import com.github.tomakehurst.wiremock.WireMockServer
import com.github.tomakehurst.wiremock.client.WireMock
import com.github.tomakehurst.wiremock.core.WireMockConfiguration
import pl.cleankod.BaseApplicationSpecification
import pl.cleankod.exchange.core.domain.Account

class CurrencyConversionNbpServiceSpec extends BaseApplicationSpecification {

    private static WireMockServer wireMockServerNBP = new WireMockServer(
            WireMockConfiguration.options()
                    .port(8081)
    )

    def setupSpec() {
        wireMockServerNBP.start()

        wireMockServerNBP.stubFor(WireMock.get(WireMock.urlMatching("/exchangerates/.*"))
                .willReturn(WireMock.serverError()))
    }

    def cleanupSpec() {
        wireMockServerNBP.stop()
    }

    def "should open circuit breaker after 3 failures"() {
        given:
        def accountId = "fa07c538-8ce4-11ec-9ad5-4f5a625cd744"

        when:
        (1..3).each {
            try {
                get("/accounts/${accountId}?currency=${['CZK', 'USD', 'CHF'][it - 1]}", Account)
            } catch (ignored) {
            }
        }

        and:
        try {
            get("/accounts/${accountId}?currency=GBP", Account)
        } catch (ignored) {
        }

        then:
        wireMockServerNBP.verify(3, WireMock.getRequestedFor(WireMock.urlMatching("/exchangerates/.*")))
    }

}
