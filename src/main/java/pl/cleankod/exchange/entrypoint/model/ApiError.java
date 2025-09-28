package pl.cleankod.exchange.entrypoint.model;

import java.time.Instant;

public record ApiError(String error, String details, String path, Instant timestamp) {

    public static ApiError of(String error, String details, String path) {
        return new ApiError(error, details, path, Instant.now());
    }
}
