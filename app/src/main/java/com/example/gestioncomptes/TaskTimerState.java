package com.example.gestioncomptes;

public final class TaskTimerState {

    private final long completedMillis;
    private final long startedAtMillis;

    public TaskTimerState(long completedMillis, long startedAtMillis) {
        this.completedMillis = completedMillis;
        this.startedAtMillis = startedAtMillis;
    }

    public long getElapsedMillis(long nowMillis) {
        return TaskTimerCalculator.elapsedMillis(
                completedMillis,
                startedAtMillis,
                nowMillis
        );
    }

    public boolean isRunning() {
        return startedAtMillis >= 0L;
    }

    public long getStartedAtMillis() {
        return startedAtMillis;
    }

    public long getCompletedMillis() {
        return completedMillis;
    }
}
