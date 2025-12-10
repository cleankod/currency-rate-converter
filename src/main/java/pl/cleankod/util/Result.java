package pl.cleankod.util;


import java.util.Objects;
import java.util.function.Function;

public final class Result<T, E> {

    private final T success;
    private final E error;

    private Result(T success, E error) {
        this.success = success;
        this.error = error;
    }

    public static <T, E> Result<T, E> ok(T value) {
        Objects.requireNonNull(value, "Success value cannot be null");
        return new Result<>(value, null);
    }

    public static <T, E> Result<T, E> error(E error) {
        Objects.requireNonNull(error, "Error value cannot be null");
        return new Result<>(null, error);
    }
    public static <T, E> Result<T, E> error(E error, Class<T> successType) {
        Objects.requireNonNull(error, "Error value cannot be null");
        return new Result<>(null, error);
    }

    public boolean isOk() {
        return success != null;
    }

    public boolean isError() {
        return error != null;
    }

    public T get() {
        if (success == null) throw new IllegalStateException("No success value present");
        return success;
    }

    public E getError() {
        if (error == null) throw new IllegalStateException("No error value present");
        return error;
    }

    public <U> Result<U, E> map(Function<T, U> mapper) {
        if (isOk()) {
            return ok(mapper.apply(success));
        }
        return error(error);
    }

    public <U> Result<U, E> flatMap(Function<T, Result<U, E>> mapper) {
        if (isOk()) {
            return mapper.apply(success);
        }
        return Result.error(error);
    }


    @Override
    public String toString() {
        return isOk()
                ? "Result.Ok(" + success + ")"
                : "Result.Error(" + error + ")";
    }
}
