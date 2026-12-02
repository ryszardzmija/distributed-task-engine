package com.ryszardzmija.taskengine.execution.pool;

import com.ryszardzmija.taskengine.common.Result;
import java.util.Objects;

public class Worker implements Runnable {
    private final PendingTaskQueue pendingTaskQueue;

    public Worker(PendingTaskQueue pendingTaskQueue) {
        this.pendingTaskQueue = Objects.requireNonNull(pendingTaskQueue);
    }

    @Override
    public void run() {
        while (true) {
            // Clear interrupted status between tasks such that
            // one task is not affecting the execution of the next task.
            boolean _ = Thread.interrupted();

            TaskSubmission<?, ?> submission;

            try {
                submission = pendingTaskQueue.take();
            } catch (InterruptedException e) {
                // Attempt to retrieve the next task. Whether the thread should terminate
                // is determined by queue's lifecycle state.
                continue;
            }

            if (submission == null) {
                return;
            }

            if (pendingTaskQueue.isStopped()) {
                submission.updater().markCanceled();
                return;
            }

            submission.updater().markExecuting();
            executeAndStore(submission);
        }
    }

    private <T, E> void executeAndStore(TaskSubmission<T, E> submission) {
        Result<T, E> result;

        try {
            result = submission.task().execute();
        } catch (Exception e) {
            submission.updater().markExceptional(e);
            return;
        }

        submission.updater().storeResult(result);
    }
}
