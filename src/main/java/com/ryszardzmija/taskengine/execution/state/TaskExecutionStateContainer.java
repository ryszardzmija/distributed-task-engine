package com.ryszardzmija.taskengine.execution.state;

import java.util.Objects;

/**
 * A thread-safe container for a reference to task state.
 */
public class TaskExecutionStateContainer<T, E> {
    // volatile modifier is necessary here because any thread reading the reference
    // must observe the most recent write to that field preceding it in the synchronization order.
    // In other words handles reading the task execution state must not have memory accesses to the
    // field optimized away and must always observe the most recent write.
    private volatile TaskExecutionState<T, E> taskExecutionState;

    public TaskExecutionStateContainer(TaskExecutionState<T, E> taskExecutionState) {
        this.taskExecutionState = Objects.requireNonNull(taskExecutionState);
    }

    public TaskExecutionState<T, E> getTaskExecutionState() {
        return taskExecutionState;
    }

    public void setTaskExecutionState(TaskExecutionState<T, E> taskExecutionState) {
        this.taskExecutionState = Objects.requireNonNull(taskExecutionState);
    }
}
