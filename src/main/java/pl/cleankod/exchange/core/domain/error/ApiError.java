package pl.cleankod.exchange.core.domain.error;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiError(int statusCode, String message) {
}


