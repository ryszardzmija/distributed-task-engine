package com.ryszardzmija.taskengine.execution.pool;

import com.ryszardzmija.taskengine.execution.Task;
import com.ryszardzmija.taskengine.execution.state.TaskExecutionStateUpdater;

import java.util.Objects;

public record TaskSubmission<T, E>(Task<T, E> task, TaskExecutionStateUpdater<T, E> updater) {
    public TaskSubmission {
        Objects.requireNonNull(task);
        Objects.requireNonNull(updater);
    }
}
