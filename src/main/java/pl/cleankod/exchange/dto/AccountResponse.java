package pl.cleankod.exchange.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import pl.cleankod.exchange.core.domain.Account;
import java.math.BigDecimal;

@Schema(description = "Account response DTO")
public record AccountResponse(
        @Schema(description = "Account ID (UUID)")
        String id,
        @Schema(description = "Account number")
        String number,
        @Schema(description = "Account balance amount")
        BigDecimal balance,
        @Schema(description = "Currency code of the account balance")
        String currency
) {
    public static AccountResponse from(Account account) {
        return new AccountResponse(
                account.id().value().toString(),
                account.number().value(),
                account.balance().amount(),
                account.balance().currency().getCurrencyCode()
        );
    }
}
