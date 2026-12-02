package com.ryszardzmija.taskengine.execution;

import com.ryszardzmija.taskengine.common.Result;

/**
 * An executable task that produces a result.
 * @param <T> type of the result produced by the task
 * @param <E> type of the failure produced by the task
 */
public interface Task<T, E> {
    /**
     * Executes the task. Any errors encountered during execution should be returned as a value
     * and not thrown as exceptions.
     * @return result of task execution
     */
    Result<T, E> execute();
}
