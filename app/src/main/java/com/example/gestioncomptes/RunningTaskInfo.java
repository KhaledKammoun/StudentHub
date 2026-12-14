package com.example.gestioncomptes;

public final class RunningTaskInfo {

    private final Task task;
    private final TaskTimerState timerState;

    public RunningTaskInfo(Task task, TaskTimerState timerState) {
        this.task = task;
        this.timerState = timerState;
    }

    public Task getTask() {
        return task;
    }

    public TaskTimerState getTimerState() {
        return timerState;
    }
}
