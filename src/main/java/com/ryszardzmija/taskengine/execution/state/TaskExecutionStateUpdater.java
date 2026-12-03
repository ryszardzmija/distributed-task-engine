package com.ryszardzmija.taskengine.execution.state;

import com.ryszardzmija.taskengine.common.Result;

import java.util.Objects;

/**
 * Stores the state of the task in a shared container. Its methods attempt to store
 * the specified state in the shared container even if the current thread is interrupted.
 * @param <T> type of the result produced by the task
 * @param <E> type of the failure produced by the task
 */
public class TaskExecutionStateUpdater<T, E> {
    private final TaskExecutionStateContainer<T, E> container;
    private final TaskCompletionSynchronization synchronization;

    public TaskExecutionStateUpdater(TaskExecutionStateContainer<T, E> container,
                                         TaskCompletionSynchronization synchronization) {
        this.container = Objects.requireNonNull(container);
        this.synchronization = Objects.requireNonNull(synchronization);
    }

    /**
     * Marks the status of the task as executing.
     */
    public void markExecuting() {
        container.setTaskExecutionState(new TaskExecutionState.Executing<>());
    }

    /**
     * Stores the result of the task in a shared container and signals to any threads waiting for task completion.
     * @param result result of the completed task
     */
    public void storeResult(Result<T, E> result) {
        Objects.requireNonNull(result);

        synchronization.getLock().lock();

        try {
            switch (result) {
                case Result.Success<T, E>(T success) -> container.setTaskExecutionState(new TaskExecutionState.Succeeded<>(success));
                case Result.Failure<T, E>(E failure) -> container.setTaskExecutionState(new TaskExecutionState.Failed<>(failure));
            }

            synchronization.getTaskCompletedCondition().signalAll();
        } finally {
            synchronization.getLock().unlock();
        }
    }

    /**
     * Marks the status of the task as exceptional storing the cause and signals to any threads
     * waiting for task completion.
     * @param cause Throwable that caused abnormal termination of the task
     */
    public void markExceptional(Throwable cause) {
        Objects.requireNonNull(cause);

        synchronization.getLock().lock();

        try {
            container.setTaskExecutionState(new TaskExecutionState.Exceptional<>(cause));

            synchronization.getTaskCompletedCondition().signalAll();
        } finally {
            synchronization.getLock().unlock();
        }
    }

    /**
     * Marks the status of the task as canceled and signals to any threads waiting
     * for task completion.
     */
    public void markCanceled() {
        synchronization.getLock().lock();

        try {
            container.setTaskExecutionState(new TaskExecutionState.Canceled<>());

            synchronization.getTaskCompletedCondition().signalAll();
        } finally {
            synchronization.getLock().unlock();
        }
    }
}
