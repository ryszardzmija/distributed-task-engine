package com.ryszardzmija.taskengine.execution;

import com.ryszardzmija.taskengine.common.Result;

/**
 * Represents a handle to a task scheduled for execution.
 * @param <T> type of the result produced by the task
 * @param <E> type of the failure produced by the task
 */
public interface TaskExecutionHandle<T, E> {
    /**
     * Checks whether the task is pending for execution.
     * @return whether the task is pending for execution
     */
    boolean isPending();

    /**
     * Checks whether the task is executing.
     * @return whether the task is executing
     */
    boolean isExecuting();

    /**
     * Checks whether the task execution succeeded.
     * @return whether the task execution succeeded
     */
    boolean isSucceeded();

    /**
     * Checks whether the task execution failed.
     * @return whether the task execution failed
     */
    boolean isFailed();

    /**
     * Checks whether the task execution was canceled.
     * @return whether the task execution was canceled
     */
    boolean isCanceled();

    /**
     * Retrieves the result produced by the task. Blocks until
     * execution completes or is terminated.
     * @return result produced by the task
     * @throws InterruptedException if the current thread is interrupted
     * @throws ExecutionException if the task execution threw an exception
     * @throws CancellationException if the task execution was canceled
     */
    Result<T, E> get() throws InterruptedException;
}
