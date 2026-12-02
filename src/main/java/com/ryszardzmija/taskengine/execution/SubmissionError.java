package com.ryszardzmija.taskengine.execution;

public sealed interface SubmissionError permits SubmissionError.QueueFull,
                                                SubmissionError.PoolShutdown {
    record QueueFull(int capacity) implements SubmissionError {}
    record PoolShutdown() implements SubmissionError {}
}
