package com.ryszardzmija.taskengine.execution;

// TODO: Document that this class represents an exceptional situation for task execution.
public class ExecutionException extends RuntimeException {
    public ExecutionException(String message, Throwable cause) {
        super(message, cause);
    }
}
