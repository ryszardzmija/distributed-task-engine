package com.ryszardzmija.taskengine.execution;

/**
 * Thrown to indicate that the task execution was canceled before it completed.
 */
public class CancellationException extends RuntimeException {
    public CancellationException() {
        super();
    }
}
