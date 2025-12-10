package pl.cleankod.account.core.domain;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Objects;
import java.util.regex.Pattern;

public  record AccountNumber( String value) {
    private static final Pattern PATTERN =
            Pattern.compile("\\d{2}[ ]?\\d{4}[ ]?\\d{4}[ ]?\\d{4}[ ]?\\d{4}[ ]?\\d{4}[ ]?\\d{4}");


    public AccountNumber {
        Objects.requireNonNull(value, "Given value cannot be null");
        if (!PATTERN.matcher(value).matches()) {
            throw new IllegalArgumentException("The account number does not match the pattern: " + PATTERN);
        }
    }

    @JsonCreator
    public static AccountNumber of(String value) {
        Objects.requireNonNull(value, "Given value cannot be null");
        return new AccountNumber(value);
    }

    @Override
    @JsonValue
    public String value() {
        return this.value;
    }
}
