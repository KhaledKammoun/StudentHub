package com.example.gestioncomptes;

public final class TaskUiUtils {

    private TaskUiUtils() {
    }

    public static int priorityPosition(String priority) {
        if (Task.PRIORITY_LOW.equals(priority)) {
            return 0;
        }
        if (Task.PRIORITY_HIGH.equals(priority)) {
            return 2;
        }
        return 1;
    }

    public static int statusPosition(String status) {
        if (Task.STATUS_IN_PROGRESS.equals(status)) {
            return 1;
        }
        if (Task.STATUS_COMPLETED.equals(status)) {
            return 2;
        }
        return 0;
    }

    public static String statusForPosition(int position) {
        if (position == 1) {
            return Task.STATUS_IN_PROGRESS;
        }
        if (position == 2) {
            return Task.STATUS_COMPLETED;
        }
        return Task.STATUS_TODO;
    }

    public static int editableStatusPosition(String status) {
        return Task.STATUS_COMPLETED.equals(status) ? 1 : 0;
    }

    public static String editableStatusForPosition(int position) {
        return position == 1 ? Task.STATUS_COMPLETED : Task.STATUS_TODO;
    }

    public static String priorityForPosition(int position) {
        if (position == 0) {
            return Task.PRIORITY_LOW;
        }
        if (position == 2) {
            return Task.PRIORITY_HIGH;
        }
        return Task.PRIORITY_MEDIUM;
    }
}
