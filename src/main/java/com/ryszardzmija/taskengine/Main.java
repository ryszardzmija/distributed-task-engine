package com.ryszardzmija.taskengine;

import com.ryszardzmija.taskengine.common.Result;
import com.ryszardzmija.taskengine.execution.SubmissionError;
import com.ryszardzmija.taskengine.execution.TaskExecutionHandle;
import com.ryszardzmija.taskengine.execution.TaskExecutor;
import com.ryszardzmija.taskengine.execution.pool.ThreadPoolExecutor;
import com.ryszardzmija.taskengine.task.GetPrimesTask;
import com.ryszardzmija.taskengine.task.GetPrimesTaskFailure;
import com.ryszardzmija.taskengine.task.GetPrimesTaskResult;

import java.util.ArrayList;
import java.util.List;

public class Main {
    static void main() {
        final int queueCapacity = 5;
        final int threadPoolSize = 5;
        TaskExecutor executor = new ThreadPoolExecutor(queueCapacity, threadPoolSize);

        List<TaskExecutionHandle<GetPrimesTaskResult, GetPrimesTaskFailure>> handles = new ArrayList<>();
        try {
            for (int i = 0; i < 100; i++) {
                GetPrimesTask task = new GetPrimesTask(i * 10);

                try {
                    var handleResult = executor.submitBlocking(task);

                    switch (handleResult) {
                        case Result.Success<TaskExecutionHandle<GetPrimesTaskResult, GetPrimesTaskFailure>,
                                SubmissionError>(TaskExecutionHandle<GetPrimesTaskResult, GetPrimesTaskFailure> handle) ->
                                handles.add(handle);
                        case Result.Failure<TaskExecutionHandle<GetPrimesTaskResult, GetPrimesTaskFailure>, SubmissionError>(SubmissionError err) -> {
                            switch (err) {
                                case SubmissionError.QueueFull(int capacity) -> System.err.println("Queue full! Capacity: " + capacity);
                                case SubmissionError.PoolShutdown() -> System.err.println("Pool shutdown!");
                            }
                        }
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }
        } finally {
            executor.shutdown();
        }

        System.out.println("handles size: " + handles.size());

        for (var handle : handles) {
            try {
                System.out.println(handle.get());
            } catch (InterruptedException e) {
                // Clear interrupt.
            }
        }
    }
}
