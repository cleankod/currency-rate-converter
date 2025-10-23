package pl.cleankod.exchange.entrypoint;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.cleankod.exchange.core.domain.Account;
import pl.cleankod.exchange.core.usecase.AccountQueryService;
import pl.cleankod.exchange.core.usecase.FindAccountAndConvertCurrencyUseCase;
import pl.cleankod.exchange.core.usecase.FindAccountUseCase;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.Currency;
import java.util.Optional;

@RestController
@RequestMapping("/accounts")
public class AccountController {

    private static final Logger log = LoggerFactory.getLogger(AccountController.class);


//    private final FindAccountAndConvertCurrencyUseCase findAccountAndConvertCurrencyUseCase;
//    private final FindAccountUseCase findAccountUseCase;
//
//    public AccountController(FindAccountAndConvertCurrencyUseCase findAccountAndConvertCurrencyUseCase,
//                             FindAccountUseCase findAccountUseCase) {
//        this.findAccountAndConvertCurrencyUseCase = findAccountAndConvertCurrencyUseCase;
//        this.findAccountUseCase = findAccountUseCase;
//    }
//
//    @GetMapping(path = "/{id}")
//    public ResponseEntity<Account> findAccountById(@PathVariable String id, @RequestParam(required = false) String currency) {
//        return Optional.ofNullable(currency)
//                .map(s ->
//                        findAccountAndConvertCurrencyUseCase.execute(Account.Id.of(id), Currency.getInstance(s))
//                                .map(ResponseEntity::ok)
//                                .orElse(ResponseEntity.notFound().build())
//                )
//                .orElseGet(() ->
//                        findAccountUseCase.execute(Account.Id.of(id))
//                                .map(ResponseEntity::ok)
//                                .orElse(ResponseEntity.notFound().build())
//                );
//    }
//
//    @GetMapping(path = "/number={number}")
//    public ResponseEntity<Account> findAccountByNumber(@PathVariable String number, @RequestParam(required = false) String currency) {
//        Account.Number accountNumber = Account.Number.of(URLDecoder.decode(number, StandardCharsets.UTF_8));
//        return Optional.ofNullable(currency)
//                .map(s ->
//                        findAccountAndConvertCurrencyUseCase.execute(accountNumber, Currency.getInstance(s))
//                                .map(ResponseEntity::ok)
//                                .orElse(ResponseEntity.notFound().build())
//                )
//                .orElseGet(() ->
//                        findAccountUseCase.execute(accountNumber)
//                                .map(ResponseEntity::ok)
//                                .orElse(ResponseEntity.notFound().build())
//                );
//    }

    private final AccountQueryService accountQueryService;

    public AccountController(AccountQueryService accountQueryService) {
        this.accountQueryService = accountQueryService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<Account> findAccountById(
            @PathVariable String id,
            @RequestParam(required = false) String currency) {
        log.info("Received request to fetch account with id{}, with currency{}", id, currency);

        try {
            Optional<Account> accountOpt = accountQueryService.findById(id, currency);

            if (accountOpt.isPresent()) {
                log.debug("Account found for ID {}: {}", id, accountOpt.get());
                return ResponseEntity.ok(accountOpt.get());
            } else {
                log.warn("No account found for ID: {}", id);
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            log.error("Error while fetching account by ID: {}", id, e);
            return ResponseEntity.internalServerError()
                    .body(null);
        }
//        return accountQueryService.findById(id, currency)
//                .map(ResponseEntity::ok)
//                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/number={number}")
    public ResponseEntity<Account> findAccountByNumber(
            @PathVariable String number,
            @RequestParam(required = false) String currency) {
        log.info("Received request to fetch account with number: {}", number);

        try {
            Optional<Account> accountOpt = accountQueryService.findByNumber(number, currency);

            if (accountOpt.isPresent()) {
                log.debug("Account found for number {}: {}", number, accountOpt.get());
                return ResponseEntity.ok(accountOpt.get());
            } else {
                log.warn("No account found for number: {}", number);
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            log.error("Error while fetching account by number: {}", number, e);
            return ResponseEntity.internalServerError()
                    .body(null);
        }

//        return accountQueryService.findByNumber(number, currency)
//                .map(ResponseEntity::ok)
//                .orElse(ResponseEntity.notFound().build());
    }


}
