package pl.cleankod.unit.exchange.core.usecase

import pl.cleankod.exchange.core.domain.Account
import pl.cleankod.exchange.core.domain.Money
import pl.cleankod.exchange.core.usecase.AccountUseCase
import pl.cleankod.exchange.core.usecase.FindAccountAndConvertCurrencyUseCase
import pl.cleankod.exchange.core.usecase.FindAccountUseCase
import pl.cleankod.exchange.core.usecase.exceptions.InvalidAccountNumberException
import pl.cleankod.exchange.core.usecase.exceptions.UnknownCurrencyException
import spock.lang.Specification

class AccountUseCaseSpecification extends Specification {

    def findAccountAndConvertCurrencyUseCase = Mock(FindAccountAndConvertCurrencyUseCase)
    def findAccountUseCase = Mock(FindAccountUseCase)
    def accountUseCase = new AccountUseCase(findAccountAndConvertCurrencyUseCase, findAccountUseCase)

    def "should call FindAccountAndConvertCurrencyUseCase with accountId when currency provided"() {
        given:
        def accountIdString = "fa07c538-8ce4-11ec-9ad5-4f5a625cd744"
        def accountId = Account.Id.of(accountIdString)
        def currency = Currency.getInstance("EUR")
        def account = new Account(
                accountId,
                Account.Number.of("65 1090 1665 0000 0001 0373 7343"),
                Money.of("123.45", "PLN")
        )
        findAccountAndConvertCurrencyUseCase.execute(_, _) >> Optional.of(account)

        when:
        def result = accountUseCase.executeById(accountIdString, "EUR")

        then:
        1 * findAccountAndConvertCurrencyUseCase.execute(accountId, currency)
        0 * findAccountUseCase._
    }

    def "should call FindAccountUseCase with accountId when currency not provided"() {
        given:
        def accountIdString = "fa07c538-8ce4-11ec-9ad5-4f5a625cd744"
        def accountId = Account.Id.of(accountIdString)
        def currency = ""
        def account = new Account(
                accountId,
                Account.Number.of("65 1090 1665 0000 0001 0373 7343"),
                Money.of("123.45", "PLN")
        )
        findAccountUseCase.execute(accountId) >> Optional.of(account)

        when:
        def result = accountUseCase.executeById(accountIdString, currency)

        then:
        1 * findAccountUseCase.execute(accountId)
        0 * findAccountAndConvertCurrencyUseCase._
    }

    def "should call FindAccountAndConvertCurrencyUseCase with accountNumber when currency provided"() {
        given:
        def accountNumberString = "65%201090%201665%200000%200001%200373%207343" // URL encoded account number
        def accountNumber = Account.Number.of("65 1090 1665 0000 0001 0373 7343")
        def currency = "EUR"
        def account = new Account(
                Account.Id.of("fa07c538-8ce4-11ec-9ad5-4f5a625cd744"),
                accountNumber,
                Money.of("123.45", "PLN")
        )

        findAccountAndConvertCurrencyUseCase.execute(accountNumber, _ as Currency) >> Optional.of(account)

        when:
        def result = accountUseCase.executeByNumber(accountNumberString, currency)

        then:
        1 * findAccountAndConvertCurrencyUseCase.execute(_ as Account.Number, _ as Currency)
        0 * findAccountUseCase._
    }

    def "should call FindAccountUseCase with accountNumber when currency not provided"() {
        given:
        def accountNumberString = "65%201090%201665%200000%200001%200373%207343"
        def accountNumber = Account.Number.of("65 1090 1665 0000 0001 0373 7343")
        def currency = ""
        def account = new Account(
                Account.Id.of("fa07c538-8ce4-11ec-9ad5-4f5a625cd744"),
                accountNumber,
                Money.of("123.45", "PLN")
        )

        findAccountUseCase.execute(accountNumber) >> Optional.of(account)

        when:
        def result = accountUseCase.executeByNumber(accountNumberString, currency)

        then:
        0 * findAccountAndConvertCurrencyUseCase._
        1 * findAccountUseCase.execute(_ as Account.Number)
    }

    def "should throw InvalidAccountNumberException when account number is invalid"() {
        when:
        accountUseCase.executeByNumber("invalid", "EUR")

        then:
        thrown(InvalidAccountNumberException)
    }

    def "should throw UnknownCurrencyException when currency is unknown"() {
        when:
        accountUseCase.executeById("fa07c538-8ce4-11ec-9ad5-4f5a625cd744", "ALP")

        then:
        thrown(UnknownCurrencyException)
    }

    def "should call FindAccountUseCase when currency is null"() {
        given:
        def id = "fa07c538-8ce4-11ec-9ad5-4f5a625cd744"
        def account = new Account(
                Account.Id.of(id),
                Account.Number.of("65 1090 1665 0000 0001 0373 7343"),
                Money.of("123.45", "PLN")
        )
        findAccountUseCase.execute(_ as Account.Id) >> Optional.of(account)

        when:
        def result = accountUseCase.executeById(id, null)

        then:
        result.isPresent()
        result.get() == account
    }

    def "should return empty Optional when account not found"() {
        given:
        findAccountUseCase.execute(_ as Account.Id) >> Optional.empty()

        when:
        def result = accountUseCase.executeById("fa07c538-8ce4-11ec-9ad5-4f5a625cd744", "")

        then:
        !result.isPresent()
    }
}
