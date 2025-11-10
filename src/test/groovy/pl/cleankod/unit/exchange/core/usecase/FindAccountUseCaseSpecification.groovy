package pl.cleankod.unit.exchange.core.usecase

import pl.cleankod.exchange.core.domain.Account
import pl.cleankod.exchange.core.domain.Money
import pl.cleankod.exchange.core.gateway.AccountRepository
import pl.cleankod.exchange.core.usecase.FindAccountUseCase
import spock.lang.Specification

class FindAccountUseCaseSpecification extends Specification {

    def accountRepository = Mock(AccountRepository)
    def findAccountUseCase = new FindAccountUseCase(accountRepository)

    def "should find account by id"() {
        given:
        def accountId = Account.Id.of("fa07c538-8ce4-11ec-9ad5-4f5a625cd744")
        def account = new Account(
                accountId,
                Account.Number.of("65 1090 1665 0000 0001 0373 7343"),
                Money.of("100.00", "PLN")
        )

        accountRepository.find(accountId) >> Optional.of(account)

        when:
        def result = findAccountUseCase.execute(accountId)

        then:
        result.isPresent()
        result.get() == account
    }

    def "should find account by number"() {
        given:
        def accountNumber = Account.Number.of("65 1090 1665 0000 0001 0373 7343")
        def account = new Account(
                Account.Id.of("fa07c538-8ce4-11ec-9ad5-4f5a625cd744"),
                accountNumber,
                Money.of("100.00", "PLN")
        )

        accountRepository.find(accountNumber) >> Optional.of(account)

        when:
        def result = findAccountUseCase.execute(accountNumber)

        then:
        result.isPresent()
        result.get() == account
    }

    def "should return empty optional when account not found by id"() {
        given:
        def accountId = Account.Id.of("fa07c538-8ce4-11ec-9ad5-4f5a625cd744")
        accountRepository.find(accountId) >> Optional.empty()

        when:
        def result = findAccountUseCase.execute(accountId)

        then:
        result.isEmpty()
    }

    def "should return empty optional when account not found by number"() {
        given:
        def accountNumber = Account.Number.of("65 1090 1665 0000 0001 0373 7343")
        accountRepository.find(accountNumber) >> Optional.empty()

        when:
        def result = findAccountUseCase.execute(accountNumber)

        then:
        result.isEmpty()
    }
}
