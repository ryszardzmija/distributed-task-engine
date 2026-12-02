package com.ryszardzmija.taskengine.execution.state;

import java.util.Objects;

/**
 * Represents state of a task submitted for execution.
 * @param <T> type of the result produced by the task
 * @param <E> type of the failure produced by the task
 */
public sealed interface TaskExecutionState<T, E> permits TaskExecutionState.Pending,
        TaskExecutionState.Executing, TaskExecutionState.Succeeded,
        TaskExecutionState.Failed, TaskExecutionState.Exceptional,
        TaskExecutionState.Canceled {
    /**
     * Execution is pending.
     */
    record Pending<T, E>() implements TaskExecutionState<T, E> {}

    /**
     * Execution is in progress.
     */
    record Executing<T, E>() implements TaskExecutionState<T, E> {}

    /**
     * Execution terminated normally and produced a successful result.
     */
    record Succeeded<T, E>(T result) implements TaskExecutionState<T, E> {}

    /**
     * Execution terminated normally and produced a failure result.
     */
    record Failed<T, E>(E failure) implements TaskExecutionState<T, E> {
        public Failed {
            Objects.requireNonNull(failure);
        }
    }

    /**
     * Execution terminated abnormally by propagating an exception instead of producing a result.
     */
    record Exceptional<T, E>(Throwable cause) implements TaskExecutionState<T, E> {
        public Exceptional {
            Objects.requireNonNull(cause);
        }
    }

    /**
     * Execution was canceled.
     */
    record Canceled<T, E>() implements TaskExecutionState<T, E> {}
}
