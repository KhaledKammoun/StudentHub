package com.example.gestioncomptes;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.File;
import java.security.GeneralSecurityException;
import java.util.ArrayList;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

@RunWith(AndroidJUnit4.class)
public class DatabaseMigrationInstrumentedTest {

    @Test
    public void emailNormalizationTrimsAndLowercases() {
        assertEquals(
                "student@example.com",
                DatabaseHelper.normalizeEmail("  Student@Example.COM  ")
        );
    }

    @Test
    public void userExistsChecksTheDatabaseRatherThanOnlyTheSessionId() {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        String databaseName = "session_user_" + System.nanoTime() + ".db";
        DatabaseHelper database = new DatabaseHelper(context, databaseName);
        try {
            database.getWritableDatabase();
            String[] seedAccount = context.getResources().getStringArray(R.array.debug_seed_account);
            int existingUserId = database.getUserIdByEmail(seedAccount[2]);

            assertTrue(database.userExists(existingUserId));
            assertFalse(database.userExists(Integer.MAX_VALUE));
            assertFalse(database.userExists(0));
        } finally {
            database.close();
            context.deleteDatabase(databaseName);
        }
    }

    @Test
    public void versionSevenPasswordsAreHashedWithoutLosingUserData() throws Exception {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        String databaseName = "password_migration_" + System.nanoTime() + ".db";
        File databaseFile = context.getDatabasePath(databaseName);
        File databaseDirectory = databaseFile.getParentFile();
        assertNotNull(databaseDirectory);
        assertTrue(databaseDirectory.exists() || databaseDirectory.mkdirs());

        SQLiteDatabase legacyDatabase = null;
        DatabaseHelper upgradedDatabase = null;
        try {
            legacyDatabase = SQLiteDatabase.openOrCreateDatabase(databaseFile, null);
            legacyDatabase.execSQL("CREATE TABLE " + DatabaseHelper.TABLE_USERS + " ("
                    + DatabaseHelper.COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + DatabaseHelper.COL_NOM + " TEXT NOT NULL, "
                    + DatabaseHelper.COL_PRENOM + " TEXT NOT NULL, "
                    + DatabaseHelper.COL_EMAIL + " TEXT NOT NULL UNIQUE, "
                    + DatabaseHelper.COL_PASSWORD + " TEXT NOT NULL"
                    + ")");
            insertLegacyUser(legacyDatabase, "Admin", "Test", "admin@test.com", "admin-pass");
            insertLegacyUser(legacyDatabase, "Student", "Test", "student@test.com", "student-pass");
            legacyDatabase.setVersion(7);
            legacyDatabase.close();
            legacyDatabase = null;

            upgradedDatabase = new DatabaseHelper(context, databaseName);
            SQLiteDatabase migratedDatabase = upgradedDatabase.getReadableDatabase();
            assertEquals(9, migratedDatabase.getVersion());
            assertEquals(2, countRows(migratedDatabase, DatabaseHelper.TABLE_USERS));
            assertEquals(1, upgradedDatabase.getUserIdByEmail("admin@test.com"));
            assertEquals(2, upgradedDatabase.getUserIdByEmail("student@test.com"));
            assertMigratedUser(
                    migratedDatabase, "admin@test.com", "Admin", "Test", "admin-pass");
            assertMigratedUser(
                    migratedDatabase, "student@test.com", "Student", "Test", "student-pass");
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

    @Test
    public void debugSeedAccountIsStoredAsAHash() throws Exception {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        String databaseName = "seed_password_" + System.nanoTime() + ".db";
        DatabaseHelper database = new DatabaseHelper(context, databaseName);
        try {
            database.getWritableDatabase();
            String[] seedAccount = context.getResources().getStringArray(R.array.debug_seed_account);
            User user = database.chercherParEmail(seedAccount[2]);

            assertNotNull(user);
            assertTrue(PasswordHasher.isEncodedHash(user.getPassword()));
            assertTrue(PasswordHasher.verify(seedAccount[3], user.getPassword()));
        } finally {
            database.close();
            context.deleteDatabase(databaseName);
        }
    }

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

    private void insertLegacyUser(
            SQLiteDatabase database,
            String lastName,
            String firstName,
            String email,
            String password
    ) {
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COL_NOM, lastName);
        values.put(DatabaseHelper.COL_PRENOM, firstName);
        values.put(DatabaseHelper.COL_EMAIL, email);
        values.put(DatabaseHelper.COL_PASSWORD, password);
        assertTrue(database.insert(DatabaseHelper.TABLE_USERS, null, values) > 0);
    }

    private int countRows(SQLiteDatabase database, String tableName) {
        android.database.Cursor cursor = database.rawQuery(
                "SELECT COUNT(*) FROM " + tableName, null);
        try {
            assertTrue(cursor.moveToFirst());
            return cursor.getInt(0);
        } finally {
            cursor.close();
        }
    }

    private void assertMigratedUser(
            SQLiteDatabase database,
            String email,
            String expectedLastName,
            String expectedFirstName,
            String expectedPassword
    ) throws GeneralSecurityException {
        android.database.Cursor cursor = database.query(
                DatabaseHelper.TABLE_USERS,
                new String[]{
                        DatabaseHelper.COL_NOM,
                        DatabaseHelper.COL_PRENOM,
                        DatabaseHelper.COL_PASSWORD
                },
                DatabaseHelper.COL_EMAIL + " = ?",
                new String[]{email},
                null,
                null,
                null
        );
        try {
            assertTrue(cursor.moveToFirst());
            assertEquals(expectedLastName, cursor.getString(0));
            assertEquals(expectedFirstName, cursor.getString(1));
            String passwordHash = cursor.getString(2);
            assertTrue(PasswordHasher.isEncodedHash(passwordHash));
            assertTrue(PasswordHasher.verify(expectedPassword, passwordHash));
        } finally {
            cursor.close();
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
