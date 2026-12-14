package com.example.gestioncomptes;

import java.util.Locale;

public final class TaskTimerCalculator {

    private TaskTimerCalculator() {
    }

    public static long elapsedMillis(long completedMillis, long startedAtMillis, long nowMillis) {
        long elapsed = Math.max(0L, completedMillis);
        if (startedAtMillis >= 0L) {
            elapsed += Math.max(0L, nowMillis - startedAtMillis);
        }
        return elapsed;
    }

    public static String formatDuration(long elapsedMillis) {
        long totalSeconds = Math.max(0L, elapsedMillis) / 1000L;
        long seconds = totalSeconds % 60L;
        long minutes = (totalSeconds / 60L) % 60L;
        long hours = totalSeconds / 3600L;
        if (hours > 0L) {
            return String.format(Locale.ROOT, "%02d:%02d:%02d", hours, minutes, seconds);
        }
        return String.format(Locale.ROOT, "%02d:%02d", totalSeconds / 60L, seconds);
    }
}
