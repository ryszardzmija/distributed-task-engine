package com.ryszardzmija.taskengine.execution;

/**
 * Represents error during submission of a task to a TaskExecutor.
 */
public sealed interface SubmissionError permits SubmissionError.QueueFull,
                                                SubmissionError.PoolShutdown {
    /**
     * Submission queue is full.
     * @param capacity capacity of the submission queue
     */
    record QueueFull(int capacity) implements SubmissionError {}

    /**
     * Thread pool of the executor is shut down.
     */
    record PoolShutdown() implements SubmissionError {}
}
