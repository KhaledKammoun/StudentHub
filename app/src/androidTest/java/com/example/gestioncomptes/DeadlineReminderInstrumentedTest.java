package com.example.gestioncomptes;

import android.content.Context;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.security.GeneralSecurityException;
import java.util.ArrayList;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

@RunWith(AndroidJUnit4.class)
public class DeadlineReminderInstrumentedTest {

    @Test
    public void dueTaskQueryReturnsOnlyUnfinishedTasksForRequestedUser()
            throws GeneralSecurityException {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        String databaseName = "deadline_reminders_" + System.nanoTime() + ".db";
        DatabaseHelper database = new DatabaseHelper(context, databaseName);

        try {
            int userId = insertTestUser(database, "reminder-owner");
            int otherUserId = insertTestUser(database, "reminder-other");
            insertTask(database, userId, "Today task", "2030-06-10", Task.STATUS_TODO);
            Task tomorrowTask = insertTask(
                    database, userId, "Tomorrow task", "2030-06-11", Task.STATUS_TODO);
            assertEquals(
                    DatabaseHelper.TimerStartResult.STARTED,
                    database.startTaskTimer(
                            tomorrowTask.getId(), userId, System.currentTimeMillis())
            );
            insertTask(database, userId, "Completed task", "2030-06-10", Task.STATUS_COMPLETED);
            insertTask(database, userId, "Later task", "2030-06-12", Task.STATUS_TODO);
            insertTask(database, otherUserId, "Another user's task",
                    "2030-06-10", Task.STATUS_TODO);

            ArrayList<Task> dueTasks = database.getUnfinishedTasksDueOnDates(
                    userId, "2030-06-10", "2030-06-11");

            assertEquals(2, dueTasks.size());
            assertEquals("Today task", dueTasks.get(0).getTitle());
            assertEquals("Tomorrow task", dueTasks.get(1).getTitle());
            assertTrue(dueTasks.get(0).getUserId() == userId);
            assertTrue(dueTasks.get(1).getUserId() == userId);
        } finally {
            database.close();
            context.deleteDatabase(databaseName);
        }
    }

    private int insertTestUser(DatabaseHelper database, String prefix)
            throws GeneralSecurityException {
        String email = prefix + "-" + System.nanoTime() + "@example.com";
        assertTrue(database.insererUtilisateurHache(
                "Test", "User", email, PasswordHasher.hash("test-password")));
        int userId = database.getUserIdByEmail(email);
        assertTrue(userId > 0);
        return userId;
    }

    private Task insertTask(
            DatabaseHelper database,
            int userId,
            String title,
            String dueDate,
            String status
    ) {
        Task task = new Task(
                title,
                "",
                dueDate,
                Task.PRIORITY_LOW,
                status,
                -1,
                userId
        );
        assertTrue(database.insererTache(task));
        for (Task savedTask : database.getTachesParUser(userId)) {
            if (title.equals(savedTask.getTitle())) {
                return savedTask;
            }
        }
        throw new AssertionError("Inserted task was not returned by the database.");
    }
}
