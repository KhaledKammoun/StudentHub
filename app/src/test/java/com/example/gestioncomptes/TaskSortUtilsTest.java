package com.example.gestioncomptes;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;

public class TaskSortUtilsTest {

    @Test
    public void sortsIncompleteTasksByDeadlineAndKeepsCompletedTasksLast() {
        List<Task> tasks = new ArrayList<>(Arrays.asList(
                task(1, "2025-01-03", Task.PRIORITY_LOW, Task.STATUS_TODO),
                task(2, "2025-01-01", Task.PRIORITY_HIGH, Task.STATUS_TODO),
                task(3, null, Task.PRIORITY_MEDIUM, Task.STATUS_TODO),
                task(4, "2024-12-01", Task.PRIORITY_HIGH, Task.STATUS_COMPLETED)
        ));

        tasks.sort(TaskSortUtils.byDueDate());

        assertEquals(Arrays.asList(2, 1, 3, 4), taskIds(tasks));
    }

    @Test
    public void sortsByPriorityThenDeadlineAndKeepsCompletedTasksLast() {
        List<Task> tasks = new ArrayList<>(Arrays.asList(
                task(1, "2025-01-01", Task.PRIORITY_LOW, Task.STATUS_TODO),
                task(2, "2025-01-03", Task.PRIORITY_HIGH, Task.STATUS_TODO),
                task(3, "2025-01-01", Task.PRIORITY_HIGH, Task.STATUS_TODO),
                task(4, "2025-01-01", Task.PRIORITY_MEDIUM, Task.STATUS_TODO),
                task(5, "2024-12-01", Task.PRIORITY_HIGH, Task.STATUS_COMPLETED)
        ));

        tasks.sort(TaskSortUtils.byPriority());

        assertEquals(Arrays.asList(3, 2, 4, 1, 5), taskIds(tasks));
    }

    private Task task(int id, String dueDate, String priority, String status) {
        return new Task(id, "Task " + id, null, dueDate, priority, status, 1, 1);
    }

    private List<Integer> taskIds(List<Task> tasks) {
        List<Integer> ids = new ArrayList<>();
        for (Task task : tasks) {
            ids.add(task.getId());
        }
        return ids;
    }
}
