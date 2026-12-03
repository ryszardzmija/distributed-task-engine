package com.ryszardzmija.taskengine.execution.handle;

import com.ryszardzmija.taskengine.common.Result;
import com.ryszardzmija.taskengine.execution.CancellationException;
import com.ryszardzmija.taskengine.execution.ExecutionException;
import com.ryszardzmija.taskengine.execution.TaskExecutionHandle;
import com.ryszardzmija.taskengine.execution.state.TaskCompletionSynchronization;
import com.ryszardzmija.taskengine.execution.state.TaskExecutionState;
import com.ryszardzmija.taskengine.execution.state.TaskExecutionStateContainer;

import java.util.Objects;

public class DefaultTaskExecutionHandle<T, E> implements TaskExecutionHandle<T, E> {
    private final TaskExecutionStateContainer<T, E> container;
    private final TaskCompletionSynchronization synchronization;

    public DefaultTaskExecutionHandle(TaskExecutionStateContainer<T, E> container,
                                      TaskCompletionSynchronization synchronization) {
        this.container = Objects.requireNonNull(container);
        this.synchronization = Objects.requireNonNull(synchronization);
    }

    @Override
    public boolean isPending() {
        return container.getTaskExecutionState().getClass() == TaskExecutionState.Pending.class;
    }

    @Override
    public boolean isExecuting() {
        return container.getTaskExecutionState().getClass() == TaskExecutionState.Executing.class;
    }

    @Override
    public boolean isSucceeded() {
        return container.getTaskExecutionState().getClass() == TaskExecutionState.Succeeded.class;
    }

    @Override
    public boolean isFailed() {
        return container.getTaskExecutionState().getClass() == TaskExecutionState.Failed.class;
    }

    @Override
    public boolean isCanceled() {
        return container.getTaskExecutionState().getClass() == TaskExecutionState.Canceled.class;
    }

    @Override
    public Result<T, E> get() throws InterruptedException {
        synchronization.getLock().lockInterruptibly();

        try {
            while (isPending() || isExecuting()) {
                synchronization.getTaskCompletedCondition().await();
            }

            return switch (container.getTaskExecutionState()) {
                case TaskExecutionState.Succeeded<T, E>(T result) -> Result.Success.of(result);
                case TaskExecutionState.Failed<T, E>(E failure) -> Result.Failure.of(failure);
                case TaskExecutionState.Canceled<T, E>() -> throw new CancellationException();
                case TaskExecutionState.Exceptional<T, E>(Throwable cause) ->
                        throw new ExecutionException("Task execution terminated abnormally by throwing an exception.", cause);
                case null, default -> throw new IllegalStateException("Unrecognized task execution state.");
            };
        } finally {
            synchronization.getLock().unlock();
        }
    }
}
