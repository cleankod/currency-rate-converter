package pl.cleankod.exchange.core.domain;

import com.fasterxml.jackson.annotation.JsonUnwrapped;
import pl.cleankod.util.Preconditions;

import java.util.UUID;
import java.util.regex.Pattern;

public record Account(@JsonUnwrapped Id id, @JsonUnwrapped Number number, Money balance) {

    public static record Id(UUID id) {
        public Id {
            Preconditions.requireNonNull(id);
        }

        public static Id of(UUID id) {
            return new Id(id);
        }

        public static Id of(String id) {
            Preconditions.requireNonNull(id);
            return new Id(UUID.fromString(id));
        }
    }

    public static record Number(String number) {
        private static final Pattern PATTERN =
                Pattern.compile("\\d{2}[ ]?\\d{4}[ ]?\\d{4}[ ]?\\d{4}[ ]?\\d{4}[ ]?\\d{4}[ ]?\\d{4}");

        public Number {
            Preconditions.requireNonNull(number);
            if (!PATTERN.matcher(number).matches()) {
                throw new IllegalArgumentException("The account number does not match the pattern: " + PATTERN);
            }
        }

        public static Number of(String value) {
            return new Number(value);
        }
    }
}
