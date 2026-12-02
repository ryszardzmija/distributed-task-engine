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

            // TODO: See if it can be refactored into a single instanceof ladder.
            if (isSucceeded()) {
                if (container.getTaskExecutionState() instanceof TaskExecutionState.Succeeded<T, E>(T result)) {
                    return Result.Success.of(result);
                } else {
                    throw new IllegalStateException("Expected execution state to be Succeeded");
                }
            } else if (isFailed()){
                if (container.getTaskExecutionState() instanceof TaskExecutionState.Failed<T, E>(E failure)) {
                    return Result.Failure.of(failure);
                } else {
                    throw new IllegalStateException("Expected execution state to be Failed");
                }
            } else if (isCanceled()) {
                if (container.getTaskExecutionState() instanceof TaskExecutionState.Canceled<T,E>()) {
                    throw new CancellationException();
                } else {
                    throw new IllegalStateException("Expected execution state to be Canceled");
                }
            } else if (isExceptional()) {
                if (container.getTaskExecutionState() instanceof TaskExecutionState.Exceptional<T, E>(Throwable cause)) {
                    throw new ExecutionException("Task execution terminated abnormally by throwing an exception", cause);
                } else {
                    throw new IllegalStateException("Expected execution state to be Exceptional");
                }
            } else {
                throw new IllegalStateException("Unrecognized task execution state");
            }
        } finally {
            synchronization.getLock().unlock();
        }
    }

    private boolean isExceptional() {
        return container.getTaskExecutionState().getClass() == TaskExecutionState.Exceptional.class;
    }
}
