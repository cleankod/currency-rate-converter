package pl.cleankod.account.entrypoint;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.cleankod.AppError;
import pl.cleankod.account.core.domain.Account;
import pl.cleankod.account.usecase.FindAccountService;
import pl.cleankod.exchange.core.domain.error.ExceptionHandlerAdvice;
import pl.cleankod.util.Result;

@RestController
@RequestMapping("/accounts")
public class AccountController {

    private static final Logger log = LoggerFactory.getLogger(AccountController.class);
    private final FindAccountService findAccountService;
    private final ExceptionHandlerAdvice exceptionAdvice;

    public AccountController(FindAccountService findAccountService, ExceptionHandlerAdvice exceptionAdvice) {
        this.findAccountService = findAccountService;
        this.exceptionAdvice = exceptionAdvice;
    }

    @GetMapping(path = "/{id}")
    public ResponseEntity<?> findAccountById(@PathVariable String id, @RequestParam(required = false) String currency) {
        log.info("fetching account by Id {}", id);
        Result<Account, AppError> result = findAccountService.findById(id, currency);
        return result.isOk()
                ? ResponseEntity.ok(result.get())
                : exceptionAdvice.handle(result);
    }

    @GetMapping(path = "/number={number}")
    public ResponseEntity<?> findAccountByNumber(@PathVariable String number, @RequestParam(required = false) String currency) {
        log.info("fetching account by number {}", number);
        Result<Account, AppError> result = findAccountService.findAccountByNumber(number, currency);
        return result.isOk()
                ? ResponseEntity.ok(result.get())
                : exceptionAdvice.handle(result);

    }

}
