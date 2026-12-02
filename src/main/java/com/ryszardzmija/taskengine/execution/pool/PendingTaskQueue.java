package com.ryszardzmija.taskengine.execution.pool;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class PendingTaskQueue {

    private enum State {
        OPEN,
        DRAINING,
        STOPPED,
    }

    public enum InsertionResult {
        ACCEPTED,
        FULL,
        SHUTDOWN,
    }

    private final TaskSubmission<?, ?>[] arr;
    private final int capacity;

    private State state;
    private int size;
    private int head;
    private int tail;

    private final Lock lock;
    private final Condition notEmpty;
    private final Condition notFull;

    public PendingTaskQueue(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("capacity must be positive");
        }

        this.arr = new TaskSubmission<?, ?>[capacity];
        this.capacity = capacity;

        this.state = State.OPEN;
        this.size = 0;
        this.head = 0;
        this.tail = 0;

        this.lock = new ReentrantLock();
        this.notEmpty = lock.newCondition();
        this.notFull = lock.newCondition();
    }

    public boolean isStopped() {
        // Caller on an interrupted thread should still
        // be able to get STOPPED state information.
        lock.lock();

        try {
            return state == State.STOPPED;
        } finally {
            lock.unlock();
        }
    }

    public int getCapacity() {
        return capacity;
    }

    public InsertionResult put(TaskSubmission<?, ?> submission) throws InterruptedException {
        Objects.requireNonNull(submission);

        lock.lockInterruptibly();

        try {
            while (size == capacity && state == State.OPEN) {
                notFull.await();
            }

            if (state != State.OPEN) {
                return InsertionResult.SHUTDOWN;
            }

            enqueue(submission);
            return InsertionResult.ACCEPTED;
        } finally {
            lock.unlock();
        }
    }

    public InsertionResult offer(TaskSubmission<?, ?> submission) throws InterruptedException {
        Objects.requireNonNull(submission);

        lock.lockInterruptibly();

        try {
            if (state != State.OPEN) {
                return InsertionResult.SHUTDOWN;
            }

            if (size == capacity) {
                return InsertionResult.FULL;
            }

            enqueue(submission);
            return InsertionResult.ACCEPTED;
        } finally {
            lock.unlock();
        }
    }

    public TaskSubmission<?, ?> take() throws InterruptedException {
        lock.lockInterruptibly();

        try {
            while (size == 0 && state == State.OPEN) {
                notEmpty.await();
            }

            if (state == State.STOPPED || size == 0) {
                return null;
            }

            return dequeue();
        } finally {
            lock.unlock();
        }
    }

    public void shutdown() {
        lock.lock();

        try {
            if (state == State.OPEN) {
                state = State.DRAINING;

                notFull.signalAll();
                notEmpty.signalAll();
            }
        } finally {
            lock.unlock();
        }
    }

    public Optional<List<TaskSubmission<?, ?>>> shutdownNow() {
        lock.lock();

        try {
            if (state == State.STOPPED) {
                return Optional.empty();
            }

            state = State.STOPPED;
            List<TaskSubmission<?, ?>> submissions = drain();
            notFull.signalAll();
            notEmpty.signalAll();

            return Optional.of(submissions);
        } finally {
            lock.unlock();
        }
    }

    /**
     * Add element to the queue assuming that the caller owns the lock.
     * @param submission submission to add to the queue
     */
    private void enqueue(TaskSubmission<?, ?> submission) {
        arr[tail] = submission;
        tail = (tail + 1) % capacity;
        size++;

        notEmpty.signal();
    }

    /**
     * Remove element from the queue assuming that the caller owns the lock.
     * @return submission taken from the queue
     */
    private TaskSubmission<?, ?> dequeue() {
        TaskSubmission<?, ?> taken = arr[head];
        arr[head] = null;
        head = (head + 1) % capacity;
        size--;

        notFull.signal();

        return taken;
    }

    private List<TaskSubmission<?, ?>> drain() {
        List<TaskSubmission<?, ?>> submissions = new ArrayList<>();

        while (size > 0) {
            TaskSubmission<?, ?> taken = arr[head];
            arr[head] = null;
            head = (head + 1) % capacity;
            size--;

            submissions.add(taken);
        }

        return submissions;
    }
}
