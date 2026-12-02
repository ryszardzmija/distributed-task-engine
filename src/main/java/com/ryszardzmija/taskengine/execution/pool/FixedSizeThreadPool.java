package com.ryszardzmija.taskengine.execution.pool;

import java.util.Objects;

public class FixedSizeThreadPool implements ThreadPool {
    private static final String workerNameTemplate = "worker-%d";

    private final Thread[] threads;

    public FixedSizeThreadPool(int size, PendingTaskQueue pendingTaskQueue) {
        if (size <= 0) {
            throw new IllegalArgumentException("thread pool size must be positive, got " + size);
        }
        Objects.requireNonNull(pendingTaskQueue);

        this.threads = new Thread[size];
        Worker worker = new Worker(pendingTaskQueue);
        for (int i = 0; i < threads.length; i++) {
            threads[i] = new Thread(worker, String.format(workerNameTemplate, i));
        }
    }

    @Override
    public void start() {
        for (Thread thread : threads) {
            thread.start();
        }
    }

    @Override
    public void interrupt() {
        for (Thread thread : threads) {
            thread.interrupt();
        }
    }
}
