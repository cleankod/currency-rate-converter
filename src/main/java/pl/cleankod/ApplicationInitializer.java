package pl.cleankod;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.ApplicationContext;

@SpringBootApplication(scanBasePackages = "pl.cleankod")
@EnableCaching
public class ApplicationInitializer {
    public static ApplicationContext CONTEXT;

    public static void main(String[] args) {
        CONTEXT = SpringApplication.run(ApplicationInitializer.class, args);
    }
}
