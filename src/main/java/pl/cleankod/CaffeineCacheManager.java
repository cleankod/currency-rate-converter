package pl.cleankod;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import java.math.BigDecimal;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

public class CaffeineCacheManager {

    private final Cache<String, BigDecimal> cache = Caffeine.newBuilder()
            .expireAfterWrite(15, TimeUnit.MINUTES)
            .maximumSize(100)
            .build();

    public BigDecimal getOrLoad(String key, Supplier<BigDecimal> loader) {
        return cache.get(key, k -> loader.get());
    }
}
