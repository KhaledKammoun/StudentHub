package com.example.gestioncomptes;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.File;
import java.util.ArrayList;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

@RunWith(AndroidJUnit4.class)
public class DatabaseMigrationInstrumentedTest {

    @Test
    public void versionFourTasksKeepTheirDataAndMapCompletionStatus() {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        String databaseName = "task_migration_" + System.nanoTime() + ".db";
        File databaseFile = context.getDatabasePath(databaseName);
        File databaseDirectory = databaseFile.getParentFile();
        assertNotNull(databaseDirectory);
        assertTrue(databaseDirectory.exists() || databaseDirectory.mkdirs());

        int userId = 42;
        SQLiteDatabase legacyDatabase = null;
        DatabaseHelper upgradedDatabase = null;
        try {
            legacyDatabase = SQLiteDatabase.openOrCreateDatabase(databaseFile, null);
            legacyDatabase.execSQL("CREATE TABLE " + DatabaseHelper.TABLE_TASKS + " ("
                    + DatabaseHelper.COL_TASK_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + DatabaseHelper.COL_TASK_TITLE + " TEXT NOT NULL, "
                    + DatabaseHelper.COL_TASK_DESCRIPTION + " TEXT, "
                    + "completed INTEGER NOT NULL DEFAULT 0, "
                    + DatabaseHelper.COL_TASK_SUBJECT_ID + " INTEGER, "
                    + DatabaseHelper.COL_TASK_USER_ID + " INTEGER NOT NULL"
                    + ")");

            ContentValues completedValues = legacyTaskValues(
                    "Legacy completed task",
                    "Keep this description",
                    1,
                    12,
                    userId
            );
            ContentValues pendingValues = legacyTaskValues(
                    "Legacy pending task",
                    "Keep this one too",
                    0,
                    13,
                    userId
            );
            assertTrue(legacyDatabase.insert(DatabaseHelper.TABLE_TASKS, null, completedValues) > 0);
            assertTrue(legacyDatabase.insert(DatabaseHelper.TABLE_TASKS, null, pendingValues) > 0);
            legacyDatabase.setVersion(4);
            legacyDatabase.close();
            legacyDatabase = null;

            upgradedDatabase = new DatabaseHelper(context, databaseName);
            ArrayList<Task> migratedTasks = upgradedDatabase.getTachesParUser(userId);

            assertEquals(2, migratedTasks.size());
            Task completedTask = findTask(migratedTasks, "Legacy completed task");
            Task pendingTask = findTask(migratedTasks, "Legacy pending task");
            assertNotNull(completedTask);
            assertEquals("Keep this description", completedTask.getDescription());
            assertEquals(12, completedTask.getSubjectId());
            assertEquals(userId, completedTask.getUserId());
            assertNull(completedTask.getDueDate());
            assertEquals(Task.PRIORITY_MEDIUM, completedTask.getPriority());
            assertEquals(Task.STATUS_COMPLETED, completedTask.getStatus());

            assertNotNull(pendingTask);
            assertEquals("Keep this one too", pendingTask.getDescription());
            assertEquals(13, pendingTask.getSubjectId());
            assertEquals(userId, pendingTask.getUserId());
            assertNull(pendingTask.getDueDate());
            assertEquals(Task.PRIORITY_MEDIUM, pendingTask.getPriority());
            assertEquals(Task.STATUS_TODO, pendingTask.getStatus());
        } finally {
            if (legacyDatabase != null) {
                legacyDatabase.close();
            }
            if (upgradedDatabase != null) {
                upgradedDatabase.close();
            }
            context.deleteDatabase(databaseName);
        }
    }

    private ContentValues legacyTaskValues(
            String title,
            String description,
            int completed,
            int subjectId,
            int userId
    ) {
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COL_TASK_TITLE, title);
        values.put(DatabaseHelper.COL_TASK_DESCRIPTION, description);
        values.put("completed", completed);
        values.put(DatabaseHelper.COL_TASK_SUBJECT_ID, subjectId);
        values.put(DatabaseHelper.COL_TASK_USER_ID, userId);
        return values;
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
