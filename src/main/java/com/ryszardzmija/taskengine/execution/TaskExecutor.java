package com.ryszardzmija.taskengine.execution;

/**
 * A service providing concurrent task execution together with asynchronous retrieval of task results.
 */
public interface TaskExecutor {
    /**
     * Submits a task for execution.
     * @param task task submitted for execution
     * @return handle representing the execution of the task
     * @param <T> type of the result produced by the task
     */
    <T, E> TaskExecutionHandle<T, E> submit(Task<T, E> task);

    /**
     * Signals to the executor to stop processing any new tasks other than the ones
     * that are currently executing. Once all tasks executing at the time of the call
     * complete, cleans up resources managed by the executor.
     */
    void shutdown();

    /**
     * Signals to the executor to immediately terminate all executing tasks and stop
     * processing any new tasks. Cleans up resources managed by the executor.
     */
    void shutdownNow();
}
