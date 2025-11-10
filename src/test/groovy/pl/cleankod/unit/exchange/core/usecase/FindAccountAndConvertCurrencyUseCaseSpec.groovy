package pl.cleankod.unit.exchange.core.usecase

import pl.cleankod.exchange.core.domain.Account
import pl.cleankod.exchange.core.domain.Money
import pl.cleankod.exchange.core.gateway.AccountRepository
import pl.cleankod.exchange.core.gateway.CurrencyConversionService
import pl.cleankod.exchange.core.usecase.FindAccountAndConvertCurrencyUseCase
import pl.cleankod.exchange.core.usecase.exceptions.CurrencyConversionException
import spock.lang.Specification

class FindAccountAndConvertCurrencyUseCaseSpec extends Specification {

    def accountRepository = Mock(AccountRepository)
    def currencyConversionService = Mock(CurrencyConversionService)
    def baseCurrency = Currency.getInstance("PLN")
    def useCase = new FindAccountAndConvertCurrencyUseCase(accountRepository, currencyConversionService, baseCurrency)

    def "should convert account balance when target currency differs from base"() {
        given:
        def accountId = Account.Id.of("fa07c538-8ce4-11ec-9ad5-4f5a625cd744")
        def targetCurrency = Currency.getInstance("EUR")
        def money = Money.of("100.00", "PLN")
        def convertedMoney = Money.of("23.00", "EUR")
        def account = new Account(accountId, Account.Number.of("65 1090 1665 0000 0001 0373 7343"), money)

        accountRepository.find(accountId) >> Optional.of(account)
        currencyConversionService.convert(money, targetCurrency) >> convertedMoney

        when:
        def result = useCase.execute(accountId, targetCurrency)

        then:
        result.isPresent()
        result.get().balance() == convertedMoney
    }

    def "should not convert when target equals base and money currency equals target"() {
        given:
        def number = Account.Number.of("65 1090 1665 0000 0001 0373 7343")
        def targetCurrency = Currency.getInstance("PLN")
        def money = Money.of("50.00", "PLN")
        def account = new Account(Account.Id.of("fa07c538-8ce4-11ec-9ad5-4f5a625cd744"), number, money)

        accountRepository.find(number) >> Optional.of(account)

        when:
        def result = useCase.execute(number, targetCurrency)

        then:
        result.isPresent()
        result.get().balance() == money
    }

    def "should throw CurrencyConversionException when base equals target but money currency differs"() {
        given:
        def number = Account.Number.of("65 1090 1665 0000 0001 0373 7343")
        def targetCurrency = Currency.getInstance("PLN")
        def money = Money.of("75.00", "EUR")
        def account = new Account(Account.Id.of("fa07c538-8ce4-11ec-9ad5-4f5a625cd744"), number, money)

        accountRepository.find(number) >> Optional.of(account)

        when:
        useCase.execute(number, targetCurrency)

        then:
        thrown(CurrencyConversionException)
    }

    def "should return empty optional when account not found"() {
        given:
        def accountId = Account.Id.of("fa07c538-8ce4-11ec-9ad5-4f5a625cd744")
        def targetCurrency = Currency.getInstance("EUR")
        accountRepository.find(accountId) >> Optional.empty()

        when:
        def result = useCase.execute(accountId, targetCurrency)

        then:
        result.isEmpty()
    }
}
