package com.example.gestioncomptes;

import android.content.Context;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.ArrayList;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

@RunWith(AndroidJUnit4.class)
public class TaskOwnershipInstrumentedTest {

    @Test
    public void taskReadUpdateStatusAndDeleteAreScopedToTheOwner() {
        Context targetContext = InstrumentationRegistry.getInstrumentation().getTargetContext();
        String databaseName = "task_ownership_" + System.nanoTime() + ".db";
        DatabaseHelper database = new DatabaseHelper(targetContext, databaseName);
        int ownerId = 1_000_000 + (int) (System.nanoTime() % 1_000_000_000);
        int otherUserId = ownerId + 1;
        String title = "Ownership test " + System.nanoTime();
        Task createdTask = new Task(
                title,
                "Temporary instrumented test data",
                "2099-12-31",
                Task.PRIORITY_LOW,
                Task.STATUS_TODO,
                -1,
                ownerId
        );
        boolean inserted = false;

        try {
            assertTrue(database.insererTache(createdTask));
            inserted = true;

            Subject otherUsersSubject = new Subject(
                    "Other user's subject",
                    "OTHER",
                    "",
                    "",
                    otherUserId
            );
            assertTrue(database.insererMatiere(otherUsersSubject));
            otherUsersSubject = database.getMatieresParUser(otherUserId).get(0);

            Task taskWithForeignSubject = new Task(
                    "Cross-owner subject task",
                    "",
                    "2099-12-31",
                    Task.PRIORITY_LOW,
                    Task.STATUS_TODO,
                    otherUsersSubject.getId(),
                    ownerId
            );
            assertFalse(database.insererTache(taskWithForeignSubject));

            Task storedTask = findTask(database.getTachesParUser(ownerId), title);
            assertNotNull(storedTask);
            assertTrue(database.getTachesParUser(otherUserId).isEmpty());
            assertNull(database.getTacheParId(storedTask.getId(), otherUserId));

            Task editWithForeignSubject = new Task(
                    storedTask.getId(),
                    storedTask.getTitle(),
                    storedTask.getDescription(),
                    storedTask.getDueDate(),
                    storedTask.getPriority(),
                    storedTask.getStatus(),
                    otherUsersSubject.getId(),
                    ownerId
            );
            assertFalse(database.modifierTache(editWithForeignSubject));

            Task unauthorizedEdit = new Task(
                    storedTask.getId(),
                    "Unauthorized edit",
                    storedTask.getDescription(),
                    storedTask.getDueDate(),
                    Task.PRIORITY_HIGH,
                    Task.STATUS_COMPLETED,
                    -1,
                    otherUserId
            );
            assertFalse(database.modifierTache(unauthorizedEdit));
            assertFalse(database.modifierStatutTache(
                    storedTask.getId(),
                    otherUserId,
                    Task.STATUS_COMPLETED
            ));
            assertFalse(database.supprimerTache(storedTask.getId(), otherUserId));

            assertTrue(database.modifierStatutTache(
                    storedTask.getId(),
                    ownerId,
                    Task.STATUS_COMPLETED
            ));
            Task completedTask = database.getTacheParId(storedTask.getId(), ownerId);
            assertNotNull(completedTask);
            assertEquals(Task.STATUS_COMPLETED, completedTask.getStatus());

            assertTrue(database.modifierStatutTache(
                    storedTask.getId(),
                    ownerId,
                    Task.STATUS_TODO
            ));
            Task ownerTask = database.getTacheParId(storedTask.getId(), ownerId);
            assertNotNull(ownerTask);
            assertEquals(title, ownerTask.getTitle());
            assertEquals(Task.PRIORITY_LOW, ownerTask.getPriority());
            assertEquals(Task.STATUS_TODO, ownerTask.getStatus());
        } finally {
            try {
                if (inserted) {
                    Task storedTask = findTask(database.getTachesParUser(ownerId), title);
                    if (storedTask == null) {
                        storedTask = findTask(database.getTachesArchiveesParUser(ownerId), title);
                    }
                    if (storedTask != null) {
                        database.supprimerDefinitivementTache(storedTask.getId(), ownerId);
                    }
                }
            } finally {
                database.close();
                targetContext.deleteDatabase(databaseName);
            }
        }
    }

    private Task findTask(ArrayList<Task> tasks, String title) {
        for (Task task : tasks) {
            if (title.equals(task.getTitle())) {
                return task;
            }
        }
        return null;
    }
}
