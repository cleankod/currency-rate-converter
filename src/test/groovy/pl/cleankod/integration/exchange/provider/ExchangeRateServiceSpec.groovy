package pl.cleankod.integration.exchange.provider

import com.github.tomakehurst.wiremock.WireMockServer
import com.github.tomakehurst.wiremock.client.WireMock
import com.github.tomakehurst.wiremock.core.WireMockConfiguration
import pl.cleankod.BaseApplicationSpecification
import pl.cleankod.exchange.core.domain.Account

class ExchangeRateServiceSpec extends BaseApplicationSpecification {

    private static WireMockServer wireMockServerNBP = new WireMockServer(
            WireMockConfiguration.options()
                    .port(8081)
    )

    def setupSpec() {
        wireMockServerNBP.start()

        def body = "{\"table\":\"A\",\"currency\":\"euro\",\"code\":\"EUR\",\"rates\":[{\"no\":\"026/A/NBP/2022\",\"effectiveDate\":\"2022-02-08\",\"mid\":4.5452}]}"
        wireMockServerNBP.stubFor(
                WireMock.get("/exchangerates/rates/A/EUR/2022-02-08")
                        .willReturn(WireMock.ok(body))
        )
    }

    def cleanupSpec() {
        wireMockServerNBP.stop()
    }

    def "should hit cache calling second time NBP API"() {
        given:
        def accountId = "fa07c538-8ce4-11ec-9ad5-4f5a625cd744"
        def currency = "EUR"
        def path = "/accounts/${accountId}?currency=${currency}"

        when:
        Account firstResponse = get(path, Account)
        Account secondResponse = get(path, Account)

        then:
        secondResponse != null
        secondResponse == firstResponse

        and:
        wireMockServerNBP.verify(1, WireMock.getRequestedFor(
                WireMock.urlEqualTo("/exchangerates/rates/A/EUR/2022-02-08")
        ))
    }
}
