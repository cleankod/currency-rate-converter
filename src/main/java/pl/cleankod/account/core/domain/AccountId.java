package pl.cleankod.account.core.domain;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Objects;
import java.util.UUID;

public record AccountId( UUID value) {
    public AccountId {
        Objects.requireNonNull(value, "Given value cannot be null");
    }

    public static AccountId of(UUID value) {
        return new AccountId(value);
    }

    @JsonCreator
    public static AccountId of(String value) {
        Objects.requireNonNull(value, "Given value cannot be null");
        return new AccountId(UUID.fromString(value));
    }

    @Override
    @JsonValue
    public UUID value() {
        return this.value;
    }

    /*@JsonCreator
    public static AccountId from(String value) {
        Objects.requireNonNull(value, "Given value cannot be null");
        return new AccountId(UUID.fromString(value));
    }*/
}
