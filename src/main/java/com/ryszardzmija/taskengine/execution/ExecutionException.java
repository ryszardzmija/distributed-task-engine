package com.ryszardzmija.taskengine.execution;

/**
 * Thrown to indicate that task execution completed abnormally.
 */
public class ExecutionException extends RuntimeException {
    public ExecutionException(String message, Throwable cause) {
        super(message, cause);
    }
}
