package com.example.gestioncomptes;

import java.util.Comparator;

public final class TaskSortUtils {

    private TaskSortUtils() {
    }

    public static Comparator<Task> byDueDate() {
        return completedLast()
                .thenComparing(TaskSortUtils::compareDueDates)
                .thenComparing(Comparator.comparingInt(Task::getId).reversed());
    }

    public static Comparator<Task> byPriority() {
        return completedLast()
                .thenComparing(Comparator.comparingInt(TaskSortUtils::priorityRank).reversed())
                .thenComparing(TaskSortUtils::compareDueDates)
                .thenComparing(Comparator.comparingInt(Task::getId).reversed());
    }

    private static Comparator<Task> completedLast() {
        return Comparator.comparingInt(task ->
                Task.STATUS_COMPLETED.equals(task.getStatus()) ? 1 : 0);
    }

    private static int compareDueDates(Task left, Task right) {
        boolean leftHasDate = TaskDateUtils.isValidStorageDate(left.getDueDate());
        boolean rightHasDate = TaskDateUtils.isValidStorageDate(right.getDueDate());
        if (!leftHasDate || !rightHasDate) {
            return leftHasDate == rightHasDate ? 0 : leftHasDate ? -1 : 1;
        }
        return left.getDueDate().compareTo(right.getDueDate());
    }

    private static int priorityRank(Task task) {
        if (Task.PRIORITY_HIGH.equals(task.getPriority())) {
            return 3;
        }
        if (Task.PRIORITY_MEDIUM.equals(task.getPriority())) {
            return 2;
        }
        if (Task.PRIORITY_LOW.equals(task.getPriority())) {
            return 1;
        }
        return 0;
    }
}
