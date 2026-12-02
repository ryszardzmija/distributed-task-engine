package com.ryszardzmija.taskengine.execution.state;

import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class TaskCompletionSynchronization {
    private final Lock lock;
    private final Condition taskCompletedCondition;

    public TaskCompletionSynchronization() {
        this.lock = new ReentrantLock();
        this.taskCompletedCondition = lock.newCondition();
    }

    public Lock getLock() {
        return lock;
    }

    public Condition getTaskCompletedCondition() {
        return taskCompletedCondition;
    }
}
