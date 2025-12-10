package pl.cleankod.account.core.domain;



public record Account(AccountId id, AccountNumber number, Money balance) {
}
