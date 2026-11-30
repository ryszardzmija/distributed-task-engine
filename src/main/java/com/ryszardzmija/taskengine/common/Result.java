package com.ryszardzmija.taskengine.common;

import java.util.Objects;

/**
 * A sum type representing the result of an operation that can succeed or fail.
 * @param <T> type representing success
 * @param <E> type representing failure
 */
public sealed interface Result<T, E> permits Result.Success, Result.Failure {
    /**
     * Represents success of the operation.
     * @param val nullable result produced by the operation, where null means absence of result
     * @param <T> type representing success
     * @param <E> type representing failure
     */
    record Success<T, E>(T val) implements Result<T, E> {
        public static <T, E> Success<T, E> of(T val) {
            return new Success<>(val);
        }
    }

    /**
     * Represents failure of the operation.
     * @param err non-null failure produced by the operation
     * @param <T> type representing success
     * @param <E> type representing failure
     */
    record Failure<T, E>(E err) implements Result<T, E> {
        public Failure {
            Objects.requireNonNull(err);
        }

        public static <T, E> Failure<T, E> of(E err) {
            return new Failure<>(err);
        }
    }
}
