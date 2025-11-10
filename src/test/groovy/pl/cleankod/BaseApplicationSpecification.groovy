package pl.cleankod

import com.fasterxml.jackson.databind.ObjectMapper
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry
import org.apache.http.HttpResponse
import org.apache.http.client.methods.HttpGet
import org.apache.http.client.methods.HttpUriRequest
import org.apache.http.impl.client.HttpClientBuilder
import org.apache.http.util.EntityUtils
import org.springframework.cache.CacheManager
import pl.cleankod.exchange.entrypoint.model.ApiError
import spock.lang.Specification

abstract class BaseApplicationSpecification extends Specification {
    private static init = true
    private static final baseUrl = "http://localhost:8080"
    private static final ObjectMapper objectMapper = new ObjectMapper()

    static {
        System.setProperty("provider.nbp-api.base-url", "http://localhost:8081")
    }

    @SuppressWarnings('unused')
    def setupSpec() {
        if (init) {
            ApplicationInitializer.main(new String[0])
            init = false
        }
    }

    def cleanupSpec() {
        try {
            def ctx = ApplicationInitializer.CONTEXT
            if (ctx != null) {
                def registry = ctx.getBean(CircuitBreakerRegistry)
                registry.allCircuitBreakers.each { cb ->
                    cb.reset()
                    println("Reset breaker: ${cb.name}")
                }

                def cacheManager = ctx.getBean(CacheManager)
                cacheManager.cacheNames.each { cacheName ->
                    def cache = cacheManager.getCache(cacheName)
                    if (cache != null) {
                        cache.clear()
                        println("Cleared cache: ${cacheName}")
                    }
                }
            } else {
                println("ApplicationInitializer.CONTEXT is null")
            }
        } catch (Exception e) {
            println("Failed to reset breaker: ${e.message}")
        }
    }

    static <T> T get(String path, Class<T> responseType) {
        HttpResponse response = getResponse(path)
        return transform(response, responseType)
    }

    static HttpResponse getResponse(String path) {
        HttpGet httpGet = new HttpGet(baseUrl + path)
        return execute(httpGet)
    }

    static <T> T transform(HttpResponse httpResponse, Class<T> classOfT) {
        def response = EntityUtils.toString(httpResponse.getEntity())
        return objectMapper.readValue(response, classOfT)
    }

    static ApiError transformError(HttpResponse httpResponse) {
        return transform(httpResponse, ApiError)
    }

    private static HttpResponse execute(HttpUriRequest request) {
        return HttpClientBuilder.create().build().execute(request)
    }
}
