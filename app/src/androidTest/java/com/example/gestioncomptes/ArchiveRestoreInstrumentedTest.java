package com.example.gestioncomptes;

import android.content.Context;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.ArrayList;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

@RunWith(AndroidJUnit4.class)
public class ArchiveRestoreInstrumentedTest {

    @Test
    public void testArchiveAndRestoreSubjectAndTasks() {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        String databaseName = "archive_test_" + System.nanoTime() + ".db";
        DatabaseHelper db = new DatabaseHelper(context, databaseName);
        int userId = 101;

        try {
            Subject subject = new Subject("Archive Subject", "ARC-101", "Teacher Test", "Desc", userId);
            assertTrue(db.insererMatiere(subject));
            ArrayList<Subject> activeSubjects = db.getMatieresParUser(userId);
            assertEquals(1, activeSubjects.size());
            Subject savedSubject = activeSubjects.get(0);

            Task task = new Task("Archive Task", "Desc task", "2099-12-31", Task.PRIORITY_MEDIUM, Task.STATUS_TODO, savedSubject.getId(), userId);
            assertTrue(db.insererTache(task));
            ArrayList<Task> activeTasks = db.getTachesParUser(userId);
            assertEquals(1, activeTasks.size());
            Task savedTask = activeTasks.get(0);

            // Archiving subject soft-deletes subject and its tasks
            assertTrue(db.archiverMatiere(savedSubject.getId(), userId));
            assertTrue(db.getMatieresParUser(userId).isEmpty());
            assertTrue(db.getTachesParUser(userId).isEmpty());

            ArrayList<Subject> archivedSubjects = db.getMatieresArchiveesParUser(userId);
            assertEquals(1, archivedSubjects.size());
            assertEquals("Archive Subject", archivedSubjects.get(0).getName());

            ArrayList<Task> archivedTasks = db.getTachesArchiveesParUser(userId);
            assertEquals(1, archivedTasks.size());
            assertEquals("Archive Task", archivedTasks.get(0).getTitle());

            // Restore subject restores subject and its tasks
            assertTrue(db.restaurerMatiere(savedSubject.getId(), userId));
            assertEquals(1, db.getMatieresParUser(userId).size());
            assertEquals(1, db.getTachesParUser(userId).size());
            assertTrue(db.getMatieresArchiveesParUser(userId).isEmpty());
            assertTrue(db.getTachesArchiveesParUser(userId).isEmpty());

            // Soft-delete task individually
            assertTrue(db.archiverTache(savedTask.getId(), userId));
            assertEquals(1, db.getMatieresParUser(userId).size());
            assertTrue(db.getTachesParUser(userId).isEmpty());
            assertEquals(1, db.getTachesArchiveesParUser(userId).size());

            // Restore task individually
            assertTrue(db.restaurerTache(savedTask.getId(), userId));
            assertEquals(1, db.getTachesParUser(userId).size());
            assertTrue(db.getTachesArchiveesParUser(userId).isEmpty());

            // A task restored and then manually archived must not be revived by its course.
            assertTrue(db.archiverMatiere(savedSubject.getId(), userId));
            assertTrue(db.restaurerTache(savedTask.getId(), userId));
            assertTrue(db.archiverTache(savedTask.getId(), userId));
            assertTrue(db.archiverMatiere(savedSubject.getId(), userId));
            assertTrue(db.restaurerMatiere(savedSubject.getId(), userId));
            assertTrue(db.getTachesParUser(userId).isEmpty());
            assertEquals(1, db.getTachesArchiveesParUser(userId).size());
            assertTrue(db.restaurerTache(savedTask.getId(), userId));

            // Permanent delete task
            assertTrue(db.archiverTache(savedTask.getId(), userId));
            assertTrue(db.supprimerDefinitivementTache(savedTask.getId(), userId));
            assertTrue(db.getTachesArchiveesParUser(userId).isEmpty());

            // Permanent delete subject
            assertTrue(db.archiverMatiere(savedSubject.getId(), userId));
            assertTrue(db.supprimerDefinitivementMatiere(savedSubject.getId(), userId));
            assertTrue(db.getMatieresArchiveesParUser(userId).isEmpty());

        } finally {
            db.close();
            context.deleteDatabase(databaseName);
        }
    }

    @Test
    public void taskWithoutSubjectCanBeCreatedAndEdited() {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        String databaseName = "unassigned_task_test_" + System.nanoTime() + ".db";
        DatabaseHelper db = new DatabaseHelper(context, databaseName);
        int userId = 102;

        try {
            Task task = new Task(
                    "Unassigned task",
                    "",
                    "2099-12-31",
                    Task.PRIORITY_MEDIUM,
                    Task.STATUS_TODO,
                    -1,
                    userId
            );
            assertTrue(db.insererTache(task));

            ArrayList<Task> tasks = db.getTachesParUser(userId);
            assertEquals(1, tasks.size());
            assertEquals(-1, tasks.get(0).getSubjectId());

            Task savedTask = tasks.get(0);
            savedTask.setTitle("Edited unassigned task");
            assertTrue(db.modifierTache(savedTask));
            Task editedTask = db.getTacheParId(savedTask.getId(), userId);
            assertNotNull(editedTask);
            assertEquals("Edited unassigned task", editedTask.getTitle());
            assertEquals(-1, editedTask.getSubjectId());
        } finally {
            db.close();
            context.deleteDatabase(databaseName);
        }
    }
}
