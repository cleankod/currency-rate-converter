package pl.cleankod;

import feign.Feign;
import feign.httpclient.ApacheHttpClient;
import feign.jackson.JacksonDecoder;
import feign.jackson.JacksonEncoder;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.core.env.Environment;
import pl.cleankod.account.core.gateway.AccountRepository;
import pl.cleankod.account.usecase.FindAccountService;
import pl.cleankod.exchange.core.gateway.CurrencyConversionService;
import pl.cleankod.account.usecase.FindAccountAndConvertCurrencyUseCase;
import pl.cleankod.account.usecase.FindAccountUseCase;
import pl.cleankod.account.entrypoint.AccountController;
import pl.cleankod.exchange.usecase.ConvertCurrencyUseCase;
import pl.cleankod.exchange.core.domain.error.ExceptionHandlerAdvice;
import pl.cleankod.account.provider.AccountInMemoryRepository;
import pl.cleankod.exchange.provider.CurrencyConversionNbpService;
import pl.cleankod.exchange.core.gateway.ExchangeRatesNbpClient;

import java.util.Currency;

@SpringBootConfiguration
@EnableAutoConfiguration
public class ApplicationInitializer {
    public static void main(String[] args) {
        SpringApplication.run(ApplicationInitializer.class, args);
    }

    @Bean
    AccountRepository accountRepository() {
        return new AccountInMemoryRepository();
    }

    @Bean
    ExchangeRatesNbpClient exchangeRatesNbpClient(Environment environment) {
        String nbpApiBaseUrl = environment.getRequiredProperty("provider.nbp-api.base-url");
        return Feign.builder()
                .client(new ApacheHttpClient())
                .encoder(new JacksonEncoder())
                .decoder(new JacksonDecoder())
                .target(ExchangeRatesNbpClient.class, nbpApiBaseUrl);
    }

    @Bean
    CurrencyConversionService currencyConversionService(ExchangeRatesNbpClient exchangeRatesNbpClient, ConvertCurrencyUseCase convertCurrencyUseCase, CaffeineCacheManager cacheManager) {
        return new CurrencyConversionNbpService(exchangeRatesNbpClient, convertCurrencyUseCase, cacheManager);
    }

    @Bean
    FindAccountUseCase findAccountUseCase(AccountRepository accountRepository) {
        return new FindAccountUseCase(accountRepository);
    }

    @Bean
    FindAccountAndConvertCurrencyUseCase findAccountAndConvertCurrencyUseCase(
            AccountRepository accountRepository,
            CurrencyConversionService currencyConversionService,
            Environment environment
    ) {
        Currency baseCurrency = Currency.getInstance(environment.getRequiredProperty("app.base-currency"));
        return new FindAccountAndConvertCurrencyUseCase(accountRepository, currencyConversionService, baseCurrency);
    }

    @Bean
    AccountController accountController(FindAccountService findAccountService, ExceptionHandlerAdvice handlerAdvice) {
        return new AccountController( findAccountService, handlerAdvice);
    }

    @Bean
    FindAccountService findAccountService(FindAccountAndConvertCurrencyUseCase findAccountAndConvertCurrencyUseCase,
                                          FindAccountUseCase findAccountUseCase) {
        return new FindAccountService( findAccountAndConvertCurrencyUseCase, findAccountUseCase);
    }

    @Bean
    ExceptionHandlerAdvice exceptionHandlerAdvice() {
        return new ExceptionHandlerAdvice();
    }

    @Bean
    ConvertCurrencyUseCase convertCurrencyUseCase() {
        return new ConvertCurrencyUseCase();
    }

    @Bean
    public CaffeineCacheManager caffeineCacheManager() {
        return new CaffeineCacheManager();
    }


}
