package com.example.gestioncomptes;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.File;
import java.security.GeneralSecurityException;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

@RunWith(AndroidJUnit4.class)
public class TaskTimerInstrumentedTest {

    @Test
    public void versionEightMigrationCreatesTimerTableAndKeepsTaskData() {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        String databaseName = "timer_migration_" + System.nanoTime() + ".db";
        File databaseFile = context.getDatabasePath(databaseName);
        File directory = databaseFile.getParentFile();
        assertNotNull(directory);
        assertTrue(directory.exists() || directory.mkdirs());
        SQLiteDatabase legacy = null;
        DatabaseHelper upgraded = null;

        try {
            legacy = SQLiteDatabase.openOrCreateDatabase(databaseFile, null);
            legacy.execSQL("CREATE TABLE " + DatabaseHelper.TABLE_TASKS + " ("
                    + DatabaseHelper.COL_TASK_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + DatabaseHelper.COL_TASK_TITLE + " TEXT NOT NULL, "
                    + DatabaseHelper.COL_TASK_DESCRIPTION + " TEXT, "
                    + DatabaseHelper.COL_TASK_DUE_DATE + " TEXT, "
                    + DatabaseHelper.COL_TASK_PRIORITY + " TEXT NOT NULL, "
                    + DatabaseHelper.COL_TASK_STATUS + " TEXT NOT NULL, "
                    + DatabaseHelper.COL_TASK_SUBJECT_ID + " INTEGER, "
                    + DatabaseHelper.COL_TASK_USER_ID + " INTEGER NOT NULL, "
                    + DatabaseHelper.COL_IS_DELETED + " INTEGER NOT NULL DEFAULT 0, "
                    + DatabaseHelper.COL_TASK_ARCHIVED_WITH_SUBJECT
                    + " INTEGER NOT NULL DEFAULT 0)");
            ContentValues values = new ContentValues();
            values.put(DatabaseHelper.COL_TASK_TITLE, "Keep this task");
            values.put(DatabaseHelper.COL_TASK_DESCRIPTION, "Keep this description");
            values.put(DatabaseHelper.COL_TASK_DUE_DATE, "2030-05-06");
            values.put(DatabaseHelper.COL_TASK_PRIORITY, Task.PRIORITY_HIGH);
            values.put(DatabaseHelper.COL_TASK_STATUS, Task.STATUS_IN_PROGRESS);
            values.put(DatabaseHelper.COL_TASK_USER_ID, 73);
            values.put(DatabaseHelper.COL_IS_DELETED, 0);
            long taskId = legacy.insert(DatabaseHelper.TABLE_TASKS, null, values);
            assertTrue(taskId > 0);
            legacy.setVersion(8);
            legacy.close();
            legacy = null;

            upgraded = new DatabaseHelper(context, databaseName);
            SQLiteDatabase database = upgraded.getReadableDatabase();
            assertEquals(9, database.getVersion());
            assertTrue(tableExists(database, DatabaseHelper.TABLE_WORK_SESSIONS));

            Cursor cursor = database.query(
                    DatabaseHelper.TABLE_TASKS,
                    new String[]{
                            DatabaseHelper.COL_TASK_TITLE,
                            DatabaseHelper.COL_TASK_DESCRIPTION,
                            DatabaseHelper.COL_TASK_DUE_DATE,
                            DatabaseHelper.COL_TASK_PRIORITY,
                            DatabaseHelper.COL_TASK_STATUS,
                            DatabaseHelper.COL_TASK_USER_ID
                    },
                    DatabaseHelper.COL_TASK_ID + " = ?",
                    new String[]{String.valueOf(taskId)},
                    null,
                    null,
                    null
            );
            try {
                assertTrue(cursor.moveToFirst());
                assertEquals("Keep this task", cursor.getString(0));
                assertEquals("Keep this description", cursor.getString(1));
                assertEquals("2030-05-06", cursor.getString(2));
                assertEquals(Task.PRIORITY_HIGH, cursor.getString(3));
                assertEquals(Task.STATUS_TODO, cursor.getString(4));
                assertEquals(73, cursor.getInt(5));
            } finally {
                cursor.close();
            }
        } finally {
            if (legacy != null) {
                legacy.close();
            }
            if (upgraded != null) {
                upgraded.close();
            }
            context.deleteDatabase(databaseName);
        }
    }

    @Test
    public void timerStartPauseAndCompletionKeepExpectedStatusAndElapsedTime()
            throws GeneralSecurityException {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        String databaseName = "timer_lifecycle_" + System.nanoTime() + ".db";
        DatabaseHelper database = new DatabaseHelper(context, databaseName);

        try {
            int userId = insertUser(database);
            Task task = new Task(
                    "Timed task",
                    "Timer lifecycle test",
                    "2030-05-06",
                    Task.PRIORITY_MEDIUM,
                    Task.STATUS_TODO,
                    -1,
                    userId
            );
            assertTrue(database.insererTache(task));
            Task saved = database.getTachesParUser(userId).get(0);
            long start = 1_000_000L;

            assertEquals(
                    DatabaseHelper.TimerStartResult.STARTED,
                    database.startTaskTimer(saved.getId(), userId, start)
            );
            assertEquals(Task.STATUS_IN_PROGRESS,
                    database.getTacheParId(saved.getId(), userId).getStatus());
            assertEquals(15_000L, database.getTaskTimerState(
                    saved.getId(), userId, start + 15_000L).getElapsedMillis(start + 15_000L));
            assertNotNull(database.getRunningTaskInfo(userId));

            assertTrue(database.pauseTaskTimer(saved.getId(), userId, start + 25_000L));
            assertEquals(Task.STATUS_IN_PROGRESS,
                    database.getTacheParId(saved.getId(), userId).getStatus());
            TaskTimerState paused = database.getTaskTimerState(
                    saved.getId(), userId, start + 40_000L);
            assertFalse(paused.isRunning());
            assertEquals(25_000L, paused.getElapsedMillis(start + 40_000L));

            assertEquals(
                    DatabaseHelper.TimerStartResult.STARTED,
                    database.startTaskTimer(saved.getId(), userId, start + 50_000L)
            );
            assertTrue(database.setTaskCompleted(
                    saved.getId(), userId, true, start + 65_000L));
            assertEquals(Task.STATUS_COMPLETED,
                    database.getTacheParId(saved.getId(), userId).getStatus());
            assertNull(database.getRunningTaskInfo(userId));
            assertEquals(40_000L, database.getTaskTotalWorkedMillis(
                    saved.getId(), userId, start + 70_000L));

            assertTrue(database.setTaskCompleted(
                    saved.getId(), userId, false, start + 70_000L));
            assertEquals(Task.STATUS_IN_PROGRESS,
                    database.getTacheParId(saved.getId(), userId).getStatus());
        } finally {
            database.close();
            context.deleteDatabase(databaseName);
        }
    }

    @Test
    public void startingAnotherTaskPausesThePreviousTimer() throws GeneralSecurityException {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        String databaseName = "single_timer_" + System.nanoTime() + ".db";
        DatabaseHelper database = new DatabaseHelper(context, databaseName);

        try {
            int userId = insertUser(database);
            Task firstTask = insertTask(database, userId, "First task");
            Task secondTask = insertTask(database, userId, "Second task");
            long now = 2_000_000L;

            assertEquals(
                    DatabaseHelper.TimerStartResult.STARTED,
                    database.startTaskTimer(firstTask.getId(), userId, now)
            );
            assertEquals(
                    DatabaseHelper.TimerStartResult.PAUSED_PREVIOUS,
                    database.startTaskTimer(secondTask.getId(), userId, now + 5_000L)
            );

            assertFalse(database.getTaskTimerState(
                    firstTask.getId(), userId, now + 10_000L).isRunning());
            assertEquals(5_000L, database.getTaskTotalWorkedMillis(
                    firstTask.getId(), userId, now + 10_000L));
            assertEquals(secondTask.getId(), database.getRunningTaskInfo(userId)
                    .getTask().getId());
        } finally {
            database.close();
            context.deleteDatabase(databaseName);
        }
    }

    @Test
    public void uncheckingWithoutRecordedWorkReturnsTaskToTodo() throws GeneralSecurityException {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        String databaseName = "zero_work_" + System.nanoTime() + ".db";
        DatabaseHelper database = new DatabaseHelper(context, databaseName);

        try {
            int userId = insertUser(database);
            Task task = insertTask(database, userId, "No work task");
            long now = 3_000_000L;
            assertEquals(
                    DatabaseHelper.TimerStartResult.STARTED,
                    database.startTaskTimer(task.getId(), userId, now)
            );
            assertTrue(database.setTaskCompleted(task.getId(), userId, false, now));
            assertEquals(Task.STATUS_TODO,
                    database.getTacheParId(task.getId(), userId).getStatus());
            assertNull(database.getRunningTaskInfo(userId));
        } finally {
            database.close();
            context.deleteDatabase(databaseName);
        }
    }

    @Test
    public void openTimerSurvivesDatabaseHelperRecreation() throws GeneralSecurityException {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        String databaseName = "timer_reopen_" + System.nanoTime() + ".db";
        DatabaseHelper database = new DatabaseHelper(context, databaseName);
        int userId = -1;
        Task task = null;
        long start = 4_000_000L;

        try {
            userId = insertUser(database);
            task = insertTask(database, userId, "Persistent timer");
            assertEquals(
                    DatabaseHelper.TimerStartResult.STARTED,
                    database.startTaskTimer(task.getId(), userId, start)
            );
        } finally {
            database.close();
        }

        DatabaseHelper reopened = new DatabaseHelper(context, databaseName);
        try {
            TaskTimerState state = reopened.getTaskTimerState(
                    task.getId(), userId, start + 12_000L);
            assertTrue(state.isRunning());
            assertEquals(12_000L, state.getElapsedMillis(start + 12_000L));
        } finally {
            reopened.close();
            context.deleteDatabase(databaseName);
        }
    }

    @Test
    public void archivingTaskClosesItsOpenSession() throws GeneralSecurityException {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        String databaseName = "timer_archive_" + System.nanoTime() + ".db";
        DatabaseHelper database = new DatabaseHelper(context, databaseName);

        try {
            int userId = insertUser(database);
            Task task = insertTask(database, userId, "Archive timer task");
            long start = 5_000_000L;
            assertEquals(
                    DatabaseHelper.TimerStartResult.STARTED,
                    database.startTaskTimer(task.getId(), userId, start)
            );

            assertTrue(database.archiverTache(task.getId(), userId, start + 8_000L));
            assertNull(database.getRunningTaskInfo(userId));
            assertEquals(8_000L, database.getTaskTotalWorkedMillis(
                    task.getId(), userId, start + 10_000L));
        } finally {
            database.close();
            context.deleteDatabase(databaseName);
        }
    }

    @Test
    public void weeklyWorkSummaryCountsSessionsStartedThisWeekForTheCurrentUser()
            throws GeneralSecurityException {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        String databaseName = "weekly_work_" + System.nanoTime() + ".db";
        DatabaseHelper database = new DatabaseHelper(context, databaseName);

        try {
            int userId = insertUser(database);
            int otherUserId = insertUser(database);
            Subject subject = new Subject(
                    "Weekly course", "WEEK", "", "", userId
            );
            assertTrue(database.insererMatiere(subject));
            Subject savedSubject = database.getMatieresParUser(userId).get(0);
            Task task = insertTask(
                    database, userId, "Weekly task", savedSubject.getId());
            Task otherUsersTask = insertTask(database, otherUserId, "Other user's task");

            long mondayStart = WeeklyWorkSummary.mondayStartMillis(System.currentTimeMillis());
            long now = mondayStart + 60_000L;
            WeeklyWorkSummary emptySummary = database.getWeeklyWorkSummary(userId, now);
            assertEquals(0, emptySummary.getSessionCount());
            assertEquals(0L, emptySummary.getTotalWorkedMillis());

            assertEquals(DatabaseHelper.TimerStartResult.STARTED,
                    database.startTaskTimer(task.getId(), userId, mondayStart - 10_000L));
            assertTrue(database.pauseTaskTimer(task.getId(), userId, mondayStart + 5_000L));
            assertEquals(DatabaseHelper.TimerStartResult.STARTED,
                    database.startTaskTimer(task.getId(), userId, mondayStart + 10_000L));
            assertTrue(database.pauseTaskTimer(task.getId(), userId, mondayStart + 15_000L));

            assertEquals(DatabaseHelper.TimerStartResult.STARTED,
                    database.startTaskTimer(otherUsersTask.getId(), otherUserId, mondayStart + 20_000L));
            assertTrue(database.pauseTaskTimer(
                    otherUsersTask.getId(), otherUserId, mondayStart + 32_000L));

            WeeklyWorkSummary summary = database.getWeeklyWorkSummary(userId, now);
            assertEquals(5_000L, summary.getTotalWorkedMillis());
            assertEquals(1, summary.getSessionCount());
            assertEquals(1, summary.getSubjects().size());
            WeeklyWorkSummary.SubjectWork courseWork = summary.getSubjects().get(0);
            assertEquals(savedSubject.getId(), courseWork.getSubjectId());
            assertEquals(savedSubject.getName(), courseWork.getSubjectName());
            assertEquals(savedSubject.getColorIndex(), courseWork.getColorIndex());
            assertEquals(5_000L, courseWork.getWorkedMillis());
        } finally {
            database.close();
            context.deleteDatabase(databaseName);
        }
    }

    private int insertUser(DatabaseHelper database) throws GeneralSecurityException {
        String email = "timer-" + System.nanoTime() + "@example.com";
        assertTrue(database.insererUtilisateurHache(
                "Test", "Timer", email, PasswordHasher.hash("test-password")));
        int userId = database.getUserIdByEmail(email);
        assertTrue(userId > 0);
        return userId;
    }

    private Task insertTask(DatabaseHelper database, int userId, String title) {
        return insertTask(database, userId, title, -1);
    }

    private Task insertTask(DatabaseHelper database, int userId, String title, int subjectId) {
        Task task = new Task(
                title,
                "",
                "2030-05-06",
                Task.PRIORITY_LOW,
                Task.STATUS_TODO,
                subjectId,
                userId
        );
        assertTrue(database.insererTache(task));
        for (Task saved : database.getTachesParUser(userId)) {
            if (title.equals(saved.getTitle())) {
                return saved;
            }
        }
        throw new AssertionError("Inserted task was not returned by the database.");
    }

    private boolean tableExists(SQLiteDatabase database, String tableName) {
        Cursor cursor = database.rawQuery(
                "SELECT 1 FROM sqlite_master WHERE type = 'table' AND name = ?",
                new String[]{tableName}
        );
        try {
            return cursor.moveToFirst();
        } finally {
            cursor.close();
        }
    }
}
