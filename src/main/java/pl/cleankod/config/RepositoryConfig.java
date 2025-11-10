package pl.cleankod.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import pl.cleankod.exchange.core.gateway.AccountRepository;
import pl.cleankod.exchange.provider.AccountInMemoryRepository;

@Configuration
public class RepositoryConfig {
    @Bean
    AccountRepository accountRepository() {
        return new AccountInMemoryRepository();
    }
}
