package pl.cleankod.exchange.entrypoint;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.cleankod.exchange.core.domain.Account;
import pl.cleankod.exchange.core.usecase.AccountUseCase;
import pl.cleankod.exchange.entrypoint.model.ApiError;

@RestController
@RequestMapping("/accounts")
@Slf4j
@RequiredArgsConstructor
public class AccountController {

    private final AccountUseCase accountUseCase;

    @Operation(summary = "Find account by ID", description = "Fetches account details by ID with optional currency conversion.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Account found", content = @Content(schema = @Schema(implementation = Account.class))),
            @ApiResponse(responseCode = "400", description = "Invalid parameter", content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Account not found", content = @Content(schema = @Schema()))
    })
    @GetMapping(path = "/{id}")
    public ResponseEntity<Account> findAccountById(@PathVariable String id,
                                                   @RequestParam(required = false) String currency) {
        log.info("GET/findAccountById id=[{}] currency=[{}]", id, currency);
        return accountUseCase.executeById(id, currency)
                .map(ResponseEntity::ok)
                .orElseGet(() -> {
                    log.warn("Account could not be found for id=[{}] currency=[{}]", id, currency);
                    return ResponseEntity.notFound().build();
                });
    }

    @Operation(summary = "Find account by Number", description = "Fetches account details by Number with optional currency conversion.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Account found", content = @Content(schema = @Schema(implementation = Account.class))),
            @ApiResponse(responseCode = "400", description = "Invalid parameter", content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Account not found", content = @Content(schema = @Schema()))
    })
    @GetMapping(path = "/number={number}")
    public ResponseEntity<Account> findAccountByNumber(@PathVariable String number,
                                                       @RequestParam(required = false) String currency) {
        log.info("GET/findAccountByNumber id=[{}] currency=[{}]", number, currency);
        return accountUseCase.executeByNumber(number, currency)
                .map(ResponseEntity::ok)
                .orElseGet(() -> {
                    log.warn("Account could not be found for number=[{}] currency=[{}]", number, currency);
                    return ResponseEntity.notFound().build();
                });
    }

}
