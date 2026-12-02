package com.ryszardzmija.taskengine.execution.pool;

public interface ThreadPool {
    /**
     * Starts execution of all worker threads.
     */
    void start();

    /**
     * Interrupts all worker threads.
     */
    void interrupt();
}
