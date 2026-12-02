package com.ryszardzmija.taskengine.execution;

import com.ryszardzmija.taskengine.common.Result;

/**
 * A service providing concurrent task execution together with asynchronous retrieval of task results.
 */
public interface TaskExecutor {
    /**
     * Submits a task for execution without blocking. If blocking is necessary for submission, it returns
     * an error signaling that the submission queue is full.
     * @param task submitted task
     * @return if successful handle to submitted task, if failed submission error
     * @param <T> type of the result produced by the task
     * @param <E> type of the failure produced by the task
     * @throws InterruptedException if the current thread is interrupted
     */
    <T, E> Result<TaskExecutionHandle<T, E>, SubmissionError> submit(Task<T, E> task) throws InterruptedException;

    /**
     * Submits a task for execution possibly blocking. If the submission queue is full, it blocks until
     * the task can be submitted.
     * @param task submitted task
     * @return if successful handle to submitted task, if failed submission error
     * @param <T> type of the result produced by the task
     * @param <E> type of the failure produced by the task
     * @throws InterruptedException if the current thread is interrupted
     */
    <T, E> Result<TaskExecutionHandle<T, E>, SubmissionError> submitBlocking(Task<T, E> task) throws InterruptedException;

    /**
     * Starts shutdown where previously submitted tasks will be executed. Any new submissions will be rejected.
     * The method is idempotent.
     */
    void shutdown();

    /**
     * Starts shutdown that cancels tasks that are pending, tasks already executing are subject to
     * best-effort cancellation. Any new submissions will be rejected. The method is idempotent.
     */
    void shutdownNow();
}
