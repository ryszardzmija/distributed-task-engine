package com.ryszardzmija.taskengine.execution.pool;

import com.ryszardzmija.taskengine.common.Result;
import com.ryszardzmija.taskengine.execution.*;
import com.ryszardzmija.taskengine.execution.handle.*;
import com.ryszardzmija.taskengine.execution.state.TaskCompletionSynchronization;
import com.ryszardzmija.taskengine.execution.state.TaskExecutionState;
import com.ryszardzmija.taskengine.execution.state.TaskExecutionStateContainer;
import com.ryszardzmija.taskengine.execution.state.TaskExecutionStateUpdater;

import java.util.List;
import java.util.Optional;

public class ThreadPoolExecutor implements TaskExecutor {
    private final PendingTaskQueue pendingTaskQueue;
    private final ThreadPool threadPool;

    public ThreadPoolExecutor(int queueCapacity, int threadPoolSize) {
        if (queueCapacity <= 0) {
            throw new IllegalArgumentException("Queue capacity must be positive, got " + queueCapacity);
        }
        if (threadPoolSize <= 0) {
            throw new IllegalArgumentException("Thread pool size must be positive, got " + threadPoolSize);
        }

        this.pendingTaskQueue = new PendingTaskQueue(queueCapacity);
        this.threadPool = new FixedSizeThreadPool(threadPoolSize, pendingTaskQueue);

        threadPool.start();
    }

    @Override
    public <T, E> Result<TaskExecutionHandle<T, E>, SubmissionError> submit(Task<T, E> task) throws InterruptedException {
        TaskExecutionStateContainer<T, E> container = new TaskExecutionStateContainer<>(new TaskExecutionState.Pending<>());
        TaskCompletionSynchronization synchronization = new TaskCompletionSynchronization();
        TaskSubmission<T, E> submission = getTaskSubmission(task, container, synchronization);

        PendingTaskQueue.InsertionResult result = pendingTaskQueue.offer(submission);

        if (result == PendingTaskQueue.InsertionResult.SHUTDOWN) {
            return Result.Failure.of(new SubmissionError.PoolShutdown());
        }
        if (result == PendingTaskQueue.InsertionResult.FULL) {
            return Result.Failure.of(new SubmissionError.QueueFull(pendingTaskQueue.getCapacity()));
        }

        TaskExecutionHandle<T, E> handle = getTaskExecutionHandle(container, synchronization);
        return Result.Success.of(handle);
    }

    @Override
    public <T, E> Result<TaskExecutionHandle<T, E>, SubmissionError> submitBlocking(Task<T, E> task) throws InterruptedException {
        TaskExecutionStateContainer<T, E> container = new TaskExecutionStateContainer<>(new TaskExecutionState.Pending<>());
        TaskCompletionSynchronization synchronization = new TaskCompletionSynchronization();
        TaskSubmission<T, E> submission = getTaskSubmission(task, container, synchronization);

        PendingTaskQueue.InsertionResult result = pendingTaskQueue.put(submission);
        if (result == PendingTaskQueue.InsertionResult.SHUTDOWN) {
            return Result.Failure.of(new SubmissionError.PoolShutdown());
        }

        TaskExecutionHandle<T, E> handle = getTaskExecutionHandle(container, synchronization);
        return Result.Success.of(handle);
    }

    @Override
    public void shutdown() {
        pendingTaskQueue.shutdown();
    }

    @Override
    public void shutdownNow() {
        Optional<List<TaskSubmission<?, ?>>> pendingSubmissions = pendingTaskQueue.shutdownNow();

        if (pendingSubmissions.isPresent()) {
            // Interrupt the worker threads after persistent lifecycle
            // transition has been made for the queue.
            threadPool.interrupt();

            // Cancel the tasks which are still marked as pending.
            for (TaskSubmission<?, ?> submission : pendingSubmissions.get()) {
                submission.updater().markCanceled();
            }
        }
    }

    private <T, E> TaskSubmission<T, E> getTaskSubmission(Task<T, E> task, TaskExecutionStateContainer<T, E> container,
                                                          TaskCompletionSynchronization synchronization) {
        TaskExecutionStateUpdater<T, E> updater = new TaskExecutionStateUpdater<>(container, synchronization);
        return new TaskSubmission<>(task, updater);
    }

    private <T, E> TaskExecutionHandle<T, E> getTaskExecutionHandle(TaskExecutionStateContainer<T, E> container,
                                                                    TaskCompletionSynchronization synchronization) {
        return new DefaultTaskExecutionHandle<>(container, synchronization);
    }
}
