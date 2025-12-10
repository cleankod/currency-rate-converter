package pl.cleankod.exchange.core.domain.nbp;

import java.math.BigDecimal;

public record Rate(String no, String effectiveDate, BigDecimal mid) {
}
