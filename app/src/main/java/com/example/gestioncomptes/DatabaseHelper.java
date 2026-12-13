package com.example.gestioncomptes;

import android.content.ContentValues;
import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.security.GeneralSecurityException;
import java.util.ArrayList;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "studenthub.db";
    private static final int DATABASE_VERSION = 8;
    private static volatile DatabaseHelper instance;
    private final Context appContext;

    public static final String TABLE_USERS = "users";
    public static final String COL_ID = "id";
    public static final String COL_NOM = "nom";
    public static final String COL_PRENOM = "prenom";
    public static final String COL_EMAIL = "email";
    public static final String COL_PASSWORD = "password";

    public static final String TABLE_SUBJECTS = "subjects";
    public static final String COL_SUBJECT_ID = "id";
    public static final String COL_SUBJECT_NAME = "name";
    public static final String COL_SUBJECT_CODE = "code";
    public static final String COL_SUBJECT_TEACHER = "teacher";
    public static final String COL_SUBJECT_DESC = "description";
    public static final String COL_SUBJECT_USER_ID = "user_id";
    public static final String COL_SUBJECT_COLOR_INDEX = "color_index";

    public static final String TABLE_TASKS = "tasks";
    public static final String COL_TASK_ID = "id";
    public static final String COL_TASK_TITLE = "title";
    public static final String COL_TASK_DESCRIPTION = "description";
    public static final String COL_TASK_DUE_DATE = "due_date";
    public static final String COL_TASK_PRIORITY = "priority";
    public static final String COL_TASK_STATUS = "status";
    public static final String COL_TASK_SUBJECT_ID = "subject_id";
    public static final String COL_TASK_USER_ID = "user_id";

    public static final String COL_IS_DELETED = "is_deleted";
    public static final String COL_TASK_ARCHIVED_WITH_SUBJECT = "archived_with_subject";

    private DatabaseHelper(Context context) {
        this(context, DATABASE_NAME);
    }

    public static DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            synchronized (DatabaseHelper.class) {
                if (instance == null) {
                    instance = new DatabaseHelper(context.getApplicationContext(), DATABASE_NAME);
                }
            }
        }
        return instance;
    }

    DatabaseHelper(Context context, String databaseName) {
        super(context, databaseName, null, DATABASE_VERSION);
        appContext = context.getApplicationContext();
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createUsers = "CREATE TABLE " + TABLE_USERS + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_NOM + " TEXT NOT NULL, "
                + COL_PRENOM + " TEXT NOT NULL, "
                + COL_EMAIL + " TEXT NOT NULL UNIQUE, "
                + COL_PASSWORD + " TEXT NOT NULL"
                + ")";
        db.execSQL(createUsers);

        boolean debugBuild = (appContext.getApplicationInfo().flags
                & ApplicationInfo.FLAG_DEBUGGABLE) != 0;
        if (debugBuild) {
            int seedResource = appContext.getResources().getIdentifier(
                    "debug_seed_account", "array", appContext.getPackageName()
            );
            if (seedResource == 0) {
                throw new IllegalStateException("Debug seed account resource is missing.");
            }
            String[] seedAccount = appContext.getResources().getStringArray(seedResource);
            if (seedAccount.length != 4) {
                throw new IllegalStateException("Debug seed account resource is invalid.");
            }
            ContentValues values = new ContentValues();
            values.put(COL_NOM, seedAccount[0]);
            values.put(COL_PRENOM, seedAccount[1]);
            values.put(COL_EMAIL, seedAccount[2]);
            values.put(COL_PASSWORD, hashPasswordOrThrow(seedAccount[3]));
            db.insert(TABLE_USERS, null, values);
        }

        String createSubjects = "CREATE TABLE " + TABLE_SUBJECTS + " ("
                + COL_SUBJECT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_SUBJECT_NAME + " TEXT NOT NULL, "
                + COL_SUBJECT_CODE + " TEXT NOT NULL, "
                + COL_SUBJECT_TEACHER + " TEXT, "
                + COL_SUBJECT_DESC + " TEXT, "
                + COL_SUBJECT_USER_ID + " INTEGER NOT NULL, "
                + COL_IS_DELETED + " INTEGER NOT NULL DEFAULT 0, "
                + COL_SUBJECT_COLOR_INDEX + " INTEGER NOT NULL DEFAULT 0"
                + ")";
        db.execSQL(createSubjects);
        createTasksTable(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (!tableExists(db, TABLE_SUBJECTS)) {
            createSubjectsTable(db);
        }

        if (oldVersion < 3) {
            createTasksTable(db);
        } else if (oldVersion < 5) {
            addTaskPlanningFields(db);
        }

        if (oldVersion < 6) {
            addIsDeletedFields(db);
        }
        if (oldVersion < 7) {
            addCourseAndTaskArchiveFields(db);
        }
        if (oldVersion < 8) {
            migrateUserPasswords(db);
        }
    }

    private void migrateUserPasswords(SQLiteDatabase db) {
        if (!tableExists(db, TABLE_USERS)) {
            return;
        }

        ArrayList<StoredPassword> passwords = new ArrayList<>();
        Cursor cursor = db.query(
                TABLE_USERS,
                new String[]{COL_ID, COL_PASSWORD},
                null,
                null,
                null,
                null,
                null
        );
        try {
            while (cursor.moveToNext()) {
                passwords.add(new StoredPassword(
                        cursor.getInt(0),
                        cursor.getString(1)
                ));
            }
        } finally {
            cursor.close();
        }

        for (StoredPassword storedPassword : passwords) {
            if (PasswordHasher.isEncodedHash(storedPassword.password)) {
                continue;
            }

            ContentValues values = new ContentValues();
            values.put(COL_PASSWORD, hashPasswordOrThrow(storedPassword.password));
            int updatedRows = db.update(
                    TABLE_USERS,
                    values,
                    COL_ID + " = ?",
                    new String[]{String.valueOf(storedPassword.userId)}
            );
            if (updatedRows != 1) {
                throw new IllegalStateException(
                        "Could not migrate password for user " + storedPassword.userId);
            }
        }
    }

    private String hashPasswordOrThrow(String password) {
        try {
            return PasswordHasher.hash(password);
        } catch (GeneralSecurityException exception) {
            throw new IllegalStateException("Password hashing is unavailable.", exception);
        }
    }

    private static final class StoredPassword {
        private final int userId;
        private final String password;

        private StoredPassword(int userId, String password) {
            this.userId = userId;
            this.password = password;
        }
    }

    private void createTasksTable(SQLiteDatabase db) {
        String createTasks = "CREATE TABLE " + TABLE_TASKS + " ("
                + COL_TASK_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_TASK_TITLE + " TEXT NOT NULL, "
                + COL_TASK_DESCRIPTION + " TEXT, "
                + COL_TASK_DUE_DATE + " TEXT, "
                + COL_TASK_PRIORITY + " TEXT NOT NULL DEFAULT '" + Task.PRIORITY_MEDIUM + "', "
                + COL_TASK_STATUS + " TEXT NOT NULL DEFAULT '" + Task.STATUS_TODO + "', "
                + COL_TASK_SUBJECT_ID + " INTEGER, "
                + COL_TASK_USER_ID + " INTEGER NOT NULL, "
                + COL_IS_DELETED + " INTEGER NOT NULL DEFAULT 0, "
                + COL_TASK_ARCHIVED_WITH_SUBJECT + " INTEGER NOT NULL DEFAULT 0"
                + ")";
        db.execSQL(createTasks);
    }

    private void createSubjectsTable(SQLiteDatabase db) {
        String createSubjects = "CREATE TABLE " + TABLE_SUBJECTS + " ("
                + COL_SUBJECT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_SUBJECT_NAME + " TEXT NOT NULL, "
                + COL_SUBJECT_CODE + " TEXT NOT NULL, "
                + COL_SUBJECT_TEACHER + " TEXT, "
                + COL_SUBJECT_DESC + " TEXT, "
                + COL_SUBJECT_USER_ID + " INTEGER NOT NULL, "
                + COL_IS_DELETED + " INTEGER NOT NULL DEFAULT 0, "
                + COL_SUBJECT_COLOR_INDEX + " INTEGER NOT NULL DEFAULT 0"
                + ")";
        db.execSQL(createSubjects);
    }

    private void addCourseAndTaskArchiveFields(SQLiteDatabase db) {
        if (!hasColumn(db, TABLE_SUBJECTS, COL_SUBJECT_COLOR_INDEX)) {
            db.execSQL("ALTER TABLE " + TABLE_SUBJECTS + " ADD COLUMN "
                    + COL_SUBJECT_COLOR_INDEX + " INTEGER NOT NULL DEFAULT 0");
        }
        if (!hasColumn(db, TABLE_TASKS, COL_TASK_ARCHIVED_WITH_SUBJECT)) {
            db.execSQL("ALTER TABLE " + TABLE_TASKS + " ADD COLUMN "
                    + COL_TASK_ARCHIVED_WITH_SUBJECT + " INTEGER NOT NULL DEFAULT 0");
        }
    }

    private void addTaskPlanningFields(SQLiteDatabase db) {
        boolean hasCompleted = hasColumn(db, TABLE_TASKS, "completed");
        if (!hasColumn(db, TABLE_TASKS, COL_TASK_DUE_DATE)) {
            db.execSQL("ALTER TABLE " + TABLE_TASKS + " ADD COLUMN "
                    + COL_TASK_DUE_DATE + " TEXT");
        }
        if (!hasColumn(db, TABLE_TASKS, COL_TASK_PRIORITY)) {
            db.execSQL("ALTER TABLE " + TABLE_TASKS + " ADD COLUMN "
                    + COL_TASK_PRIORITY + " TEXT NOT NULL DEFAULT '"
                    + Task.PRIORITY_MEDIUM + "'");
        }
        if (!hasColumn(db, TABLE_TASKS, COL_TASK_STATUS)) {
            db.execSQL("ALTER TABLE " + TABLE_TASKS + " ADD COLUMN "
                    + COL_TASK_STATUS + " TEXT NOT NULL DEFAULT '" + Task.STATUS_TODO + "'");
            if (hasCompleted) {
                db.execSQL("UPDATE " + TABLE_TASKS + " SET " + COL_TASK_STATUS
                        + " = CASE WHEN completed = 1 THEN '" + Task.STATUS_COMPLETED
                        + "' ELSE '" + Task.STATUS_TODO + "' END");
            }
        }
    }

    private void addIsDeletedFields(SQLiteDatabase db) {
        if (!hasColumn(db, TABLE_SUBJECTS, COL_IS_DELETED)) {
            db.execSQL("ALTER TABLE " + TABLE_SUBJECTS + " ADD COLUMN "
                    + COL_IS_DELETED + " INTEGER NOT NULL DEFAULT 0");
        }
        if (!hasColumn(db, TABLE_TASKS, COL_IS_DELETED)) {
            db.execSQL("ALTER TABLE " + TABLE_TASKS + " ADD COLUMN "
                    + COL_IS_DELETED + " INTEGER NOT NULL DEFAULT 0");
        }
    }

    private boolean hasColumn(SQLiteDatabase db, String tableName, String columnName) {
        Cursor cursor = db.rawQuery("PRAGMA table_info(" + tableName + ")", null);
        try {
            int nameIndex = cursor.getColumnIndexOrThrow("name");
            while (cursor.moveToNext()) {
                if (columnName.equals(cursor.getString(nameIndex))) {
                    return true;
                }
            }
            return false;
        } finally {
            cursor.close();
        }
    }

    private boolean tableExists(SQLiteDatabase db, String tableName) {
        Cursor cursor = db.rawQuery(
                "SELECT 1 FROM sqlite_master WHERE type = 'table' AND name = ?",
                new String[]{tableName}
        );
        try {
            return cursor.moveToFirst();
        } finally {
            cursor.close();
        }
    }

    public boolean insererUtilisateurHache(
            String nom,
            String prenom,
            String email,
            String passwordHash
    ) {
        if (!PasswordHasher.isEncodedHash(passwordHash)) {
            throw new IllegalArgumentException("Expected an encoded password hash.");
        }

        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_NOM, nom);
        values.put(COL_PRENOM, prenom);
        values.put(COL_EMAIL, normalizeEmail(email));
        values.put(COL_PASSWORD, passwordHash);
        long resultat = db.insert(TABLE_USERS, null, values);
        return resultat != -1;
    }

    public boolean modifierUtilisateur(int userId, String nom, String prenom, String email) {
        if (userId <= 0) {
            return false;
        }

        ContentValues values = new ContentValues();
        values.put(COL_NOM, nom);
        values.put(COL_PRENOM, prenom);
        values.put(COL_EMAIL, normalizeEmail(email));
        int lignes = getWritableDatabase().update(
                TABLE_USERS,
                values,
                COL_ID + " = ?",
                new String[]{String.valueOf(userId)}
        );
        return lignes > 0;
    }

    public boolean supprimerUtilisateur(int userId) {
        if (userId <= 0) {
            return false;
        }

        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            db.delete(
                    TABLE_TASKS,
                    COL_TASK_USER_ID + " = ?",
                    new String[]{String.valueOf(userId)}
            );
            db.delete(
                    TABLE_SUBJECTS,
                    COL_SUBJECT_USER_ID + " = ?",
                    new String[]{String.valueOf(userId)}
            );
            int lignes = db.delete(
                    TABLE_USERS,
                    COL_ID + " = ?",
                    new String[]{String.valueOf(userId)}
            );
            if (lignes > 0) {
                db.setTransactionSuccessful();
            }
            return lignes > 0;
        } finally {
            db.endTransaction();
        }
    }

    public User chercherParEmail(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        String requete = "SELECT * FROM " + TABLE_USERS + " WHERE LOWER("
                + COL_EMAIL + ") = ?";
        String[] parametres = new String[]{normalizeEmail(email)};
        Cursor cursor = db.rawQuery(requete, parametres);
        User user = null;
        if (cursor.moveToFirst()) {
            String nom = cursor.getString(cursor.getColumnIndexOrThrow(COL_NOM));
            String prenom = cursor.getString(cursor.getColumnIndexOrThrow(COL_PRENOM));
            String emailTrouve = cursor.getString(cursor.getColumnIndexOrThrow(COL_EMAIL));
            String password = cursor.getString(cursor.getColumnIndexOrThrow(COL_PASSWORD));
            user = new User(nom, prenom, emailTrouve, password);
        }
        cursor.close();
        return user;
    }

    public int getUserIdByEmail(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        String requete = "SELECT " + COL_ID + " FROM " + TABLE_USERS + " WHERE LOWER("
                + COL_EMAIL + ") = ?";
        String[] parametres = new String[]{normalizeEmail(email)};
        Cursor cursor = db.rawQuery(requete, parametres);
        int userId = -1;
        if (cursor.moveToFirst()) {
            userId = cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID));
        }
        cursor.close();
        return userId;
    }

    public boolean userExists(int userId) {
        if (userId <= 0) {
            return false;
        }

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(
                TABLE_USERS,
                new String[]{COL_ID},
                COL_ID + " = ?",
                new String[]{String.valueOf(userId)},
                null,
                null,
                null
        );
        try {
            return cursor.moveToFirst();
        } finally {
            cursor.close();
        }
    }

    public static String normalizeEmail(String email) {
        return email.trim().toLowerCase(java.util.Locale.ROOT);
    }

    public boolean insererMatiere(Subject subject) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_SUBJECT_NAME, subject.getName());
        values.put(COL_SUBJECT_CODE, subject.getCode());
        values.put(COL_SUBJECT_TEACHER, subject.getTeacher());
        values.put(COL_SUBJECT_DESC, subject.getDescription());
        values.put(COL_SUBJECT_USER_ID, subject.getUserId());
        values.put(COL_IS_DELETED, subject.getIsDeleted());
        int colorIndex = subject.getColorIndex() >= 0
                ? subject.getColorIndex()
                : nextCourseColorIndex(db, subject.getUserId());
        values.put(COL_SUBJECT_COLOR_INDEX, colorIndex);
        long resultat = db.insert(TABLE_SUBJECTS, null, values);
        return resultat != -1;
    }

    private int nextCourseColorIndex(SQLiteDatabase db, int userId) {
        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM " + TABLE_SUBJECTS
                        + " WHERE " + COL_SUBJECT_USER_ID + " = ? AND "
                        + COL_IS_DELETED + " = 0",
                new String[]{String.valueOf(userId)}
        );
        try {
            return cursor.moveToFirst() ? cursor.getInt(0) % CourseColorUtils.PALETTE_SIZE : 0;
        } finally {
            cursor.close();
        }
    }

    public ArrayList<Subject> getMatieresParUser(int userId) {
        ArrayList<Subject> liste = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String requete = "SELECT * FROM " + TABLE_SUBJECTS
                + " WHERE " + COL_SUBJECT_USER_ID + " = ? AND " + COL_IS_DELETED + " = 0"
                + " ORDER BY " + COL_SUBJECT_NAME + " COLLATE NOCASE ASC";
        Cursor cursor = db.rawQuery(requete, new String[]{String.valueOf(userId)});

        while (cursor.moveToNext()) {
            liste.add(subjectFromCursor(cursor));
        }

        cursor.close();
        return liste;
    }

    public ArrayList<Subject> getMatieresArchiveesParUser(int userId) {
        ArrayList<Subject> liste = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String requete = "SELECT * FROM " + TABLE_SUBJECTS
                + " WHERE " + COL_SUBJECT_USER_ID + " = ? AND " + COL_IS_DELETED + " = 1"
                + " ORDER BY " + COL_SUBJECT_NAME + " COLLATE NOCASE ASC";
        Cursor cursor = db.rawQuery(requete, new String[]{String.valueOf(userId)});

        while (cursor.moveToNext()) {
            liste.add(subjectFromCursor(cursor));
        }

        cursor.close();
        return liste;
    }

    public Subject getMatiereParId(int id, int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        String requete = "SELECT * FROM " + TABLE_SUBJECTS
                + " WHERE " + COL_SUBJECT_ID + " = ? AND " + COL_SUBJECT_USER_ID + " = ? AND "
                + COL_IS_DELETED + " = 0";
        Cursor cursor = db.rawQuery(requete, new String[]{String.valueOf(id), String.valueOf(userId)});
        Subject subject = null;
        if (cursor.moveToFirst()) {
            subject = subjectFromCursor(cursor);
        }
        cursor.close();
        return subject;
    }

    public boolean modifierMatiere(Subject subject) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_SUBJECT_NAME, subject.getName());
        values.put(COL_SUBJECT_CODE, subject.getCode());
        values.put(COL_SUBJECT_TEACHER, subject.getTeacher());
        values.put(COL_SUBJECT_DESC, subject.getDescription());
        values.put(COL_SUBJECT_COLOR_INDEX, subject.getColorIndex());

        int lignes = db.update(
                TABLE_SUBJECTS,
                values,
                COL_SUBJECT_ID + " = ? AND " + COL_SUBJECT_USER_ID + " = ?",
                new String[]{String.valueOf(subject.getId()), String.valueOf(subject.getUserId())}
        );

        return lignes > 0;
    }

    public boolean archiverMatiere(int id, int userId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.beginTransaction();
        ContentValues values = new ContentValues();
        values.put(COL_IS_DELETED, 1);
        int lignesSubject;
        try {
            lignesSubject = db.update(
                    TABLE_SUBJECTS,
                    values,
                    COL_SUBJECT_ID + " = ? AND " + COL_SUBJECT_USER_ID + " = ? AND "
                            + COL_IS_DELETED + " = 0",
                    new String[]{String.valueOf(id), String.valueOf(userId)}
            );

            if (lignesSubject > 0) {
                ContentValues taskValues = new ContentValues();
                taskValues.put(COL_IS_DELETED, 1);
                taskValues.put(COL_TASK_ARCHIVED_WITH_SUBJECT, 1);
                db.update(
                        TABLE_TASKS,
                        taskValues,
                        COL_TASK_SUBJECT_ID + " = ? AND " + COL_TASK_USER_ID + " = ? AND "
                                + COL_IS_DELETED + " = 0",
                        new String[]{String.valueOf(id), String.valueOf(userId)}
                );
                db.setTransactionSuccessful();
            }
        } finally {
            db.endTransaction();
        }
        return lignesSubject > 0;
    }

    public boolean supprimerMatiere(int id, int userId) {
        return archiverMatiere(id, userId);
    }

    public boolean restaurerMatiere(int id, int userId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues subjectValues = new ContentValues();
        subjectValues.put(COL_IS_DELETED, 0);
        int lignesSubject = db.update(
                TABLE_SUBJECTS,
                subjectValues,
                COL_SUBJECT_ID + " = ? AND " + COL_SUBJECT_USER_ID + " = ?",
                new String[]{String.valueOf(id), String.valueOf(userId)}
        );

        if (lignesSubject > 0) {
            ContentValues taskValues = new ContentValues();
            taskValues.put(COL_IS_DELETED, 0);
            taskValues.put(COL_TASK_ARCHIVED_WITH_SUBJECT, 0);
            db.update(
                    TABLE_TASKS,
                    taskValues,
                    COL_TASK_SUBJECT_ID + " = ? AND " + COL_TASK_USER_ID + " = ? AND "
                            + COL_TASK_ARCHIVED_WITH_SUBJECT + " = 1",
                    new String[]{String.valueOf(id), String.valueOf(userId)}
            );
        }
        return lignesSubject > 0;
    }

    public boolean supprimerDefinitivementMatiere(int id, int userId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(
                TABLE_TASKS,
                COL_TASK_SUBJECT_ID + " = ? AND " + COL_TASK_USER_ID + " = ?",
                new String[]{String.valueOf(id), String.valueOf(userId)}
        );
        int lignes = db.delete(
                TABLE_SUBJECTS,
                COL_SUBJECT_ID + " = ? AND " + COL_SUBJECT_USER_ID + " = ?",
                new String[]{String.valueOf(id), String.valueOf(userId)}
        );
        return lignes > 0;
    }

    public boolean insererTache(Task task) {
        SQLiteDatabase db = this.getWritableDatabase();
        if (!hasValidTaskSubject(db, task)) {
            return false;
        }
        ContentValues values = taskToContentValues(task);
        long resultat = db.insert(TABLE_TASKS, null, values);
        return resultat != -1;
    }

    public ArrayList<Task> getTachesParUser(int userId) {
        ArrayList<Task> tasks = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_TASKS
                + " WHERE " + COL_TASK_USER_ID + " = ? AND " + COL_IS_DELETED + " = 0"
                + " ORDER BY CASE WHEN " + COL_TASK_STATUS + " = '"
                + Task.STATUS_COMPLETED + "' THEN 1 ELSE 0 END, "
                + "CASE WHEN " + COL_TASK_DUE_DATE + " IS NULL THEN 1 ELSE 0 END, "
                + COL_TASK_DUE_DATE + " ASC, " + COL_TASK_ID + " DESC";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(userId)});

        while (cursor.moveToNext()) {
            tasks.add(taskFromCursor(cursor));
        }

        cursor.close();
        return tasks;
    }

    public ArrayList<Task> getTachesArchiveesParUser(int userId) {
        ArrayList<Task> tasks = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_TASKS
                + " WHERE " + COL_TASK_USER_ID + " = ? AND " + COL_IS_DELETED + " = 1"
                + " ORDER BY " + COL_TASK_ID + " DESC";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(userId)});

        while (cursor.moveToNext()) {
            tasks.add(taskFromCursor(cursor));
        }

        cursor.close();
        return tasks;
    }

    public Task getTacheParId(int taskId, int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_TASKS
                + " WHERE " + COL_TASK_ID + " = ? AND " + COL_TASK_USER_ID + " = ? AND "
                + COL_IS_DELETED + " = 0";
        Cursor cursor = db.rawQuery(query, new String[]{
                String.valueOf(taskId),
                String.valueOf(userId)
        });

        Task task = cursor.moveToFirst() ? taskFromCursor(cursor) : null;
        cursor.close();
        return task;
    }

    public boolean modifierTache(Task task) {
        SQLiteDatabase db = this.getWritableDatabase();
        if (!hasValidTaskSubject(db, task)) {
            return false;
        }
        ContentValues values = taskToContentValues(task);
        int lignes = db.update(
                TABLE_TASKS,
                values,
                COL_TASK_ID + " = ? AND " + COL_TASK_USER_ID + " = ?",
                new String[]{String.valueOf(task.getId()), String.valueOf(task.getUserId())}
        );
        return lignes > 0;
    }

    private boolean hasValidTaskSubject(SQLiteDatabase db, Task task) {
        int subjectId = task.getSubjectId();
        if (subjectId == -1) {
            return true;
        }
        if (subjectId <= 0) {
            return false;
        }

        Cursor cursor = db.query(
                TABLE_SUBJECTS,
                new String[]{COL_SUBJECT_ID},
                COL_SUBJECT_ID + " = ? AND " + COL_SUBJECT_USER_ID + " = ?",
                new String[]{String.valueOf(subjectId), String.valueOf(task.getUserId())},
                null,
                null,
                null
        );
        try {
            return cursor.moveToFirst();
        } finally {
            cursor.close();
        }
    }

    public boolean modifierStatutTache(int taskId, int userId, String status) {
        if (!Task.STATUS_TODO.equals(status)
                && !Task.STATUS_IN_PROGRESS.equals(status)
                && !Task.STATUS_COMPLETED.equals(status)) {
            return false;
        }

        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_TASK_STATUS, status);
        int lignes = db.update(
                TABLE_TASKS,
                values,
                COL_TASK_ID + " = ? AND " + COL_TASK_USER_ID + " = ?",
                new String[]{String.valueOf(taskId), String.valueOf(userId)}
        );
        return lignes > 0;
    }

    public boolean archiverTache(int taskId, int userId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_IS_DELETED, 1);
        values.put(COL_TASK_ARCHIVED_WITH_SUBJECT, 0);
        int lignes = db.update(
                TABLE_TASKS,
                values,
                COL_TASK_ID + " = ? AND " + COL_TASK_USER_ID + " = ?",
                new String[]{String.valueOf(taskId), String.valueOf(userId)}
        );
        return lignes > 0;
    }

    public boolean supprimerTache(int taskId, int userId) {
        return archiverTache(taskId, userId);
    }

    public boolean restaurerTache(int taskId, int userId) {
        SQLiteDatabase db = this.getWritableDatabase();

        Cursor cursor = db.rawQuery("SELECT " + COL_TASK_SUBJECT_ID + " FROM " + TABLE_TASKS
                + " WHERE " + COL_TASK_ID + " = ? AND " + COL_TASK_USER_ID + " = ?",
                new String[]{String.valueOf(taskId), String.valueOf(userId)});

        int subjectId = -1;
        if (cursor.moveToFirst()) {
            int colIdx = cursor.getColumnIndex(COL_TASK_SUBJECT_ID);
            if (!cursor.isNull(colIdx)) {
                subjectId = cursor.getInt(colIdx);
            }
        }
        cursor.close();

        ContentValues values = new ContentValues();
        values.put(COL_IS_DELETED, 0);
        values.put(COL_TASK_ARCHIVED_WITH_SUBJECT, 0);
        int lignes = db.update(
                TABLE_TASKS,
                values,
                COL_TASK_ID + " = ? AND " + COL_TASK_USER_ID + " = ?",
                new String[]{String.valueOf(taskId), String.valueOf(userId)}
        );

        if (lignes > 0 && subjectId > 0) {
            ContentValues subValues = new ContentValues();
            subValues.put(COL_IS_DELETED, 0);
            db.update(
                    TABLE_SUBJECTS,
                    subValues,
                    COL_SUBJECT_ID + " = ? AND " + COL_SUBJECT_USER_ID + " = ?",
                    new String[]{String.valueOf(subjectId), String.valueOf(userId)}
            );
        }

        return lignes > 0;
    }

    public boolean supprimerDefinitivementTache(int taskId, int userId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int lignes = db.delete(
                TABLE_TASKS,
                COL_TASK_ID + " = ? AND " + COL_TASK_USER_ID + " = ?",
                new String[]{String.valueOf(taskId), String.valueOf(userId)}
        );
        return lignes > 0;
    }

    private ContentValues taskToContentValues(Task task) {
        ContentValues values = new ContentValues();
        values.put(COL_TASK_TITLE, task.getTitle());
        values.put(COL_TASK_DESCRIPTION, task.getDescription());
        values.put(COL_TASK_DUE_DATE, task.getDueDate());
        values.put(COL_TASK_PRIORITY, task.getPriority() == null
                ? Task.PRIORITY_MEDIUM
                : task.getPriority());
        values.put(COL_TASK_STATUS, task.getStatus() == null
                ? Task.STATUS_TODO
                : task.getStatus());
        if (task.getSubjectId() == -1) {
            values.putNull(COL_TASK_SUBJECT_ID);
        } else {
            values.put(COL_TASK_SUBJECT_ID, task.getSubjectId());
        }
        values.put(COL_TASK_USER_ID, task.getUserId());
        values.put(COL_IS_DELETED, task.getIsDeleted());
        values.put(COL_TASK_ARCHIVED_WITH_SUBJECT, 0);
        return values;
    }

    private Subject subjectFromCursor(Cursor cursor) {
        int isDeletedIndex = cursor.getColumnIndex(COL_IS_DELETED);
        int isDeleted = isDeletedIndex != -1 ? cursor.getInt(isDeletedIndex) : 0;
        return new Subject(
                cursor.getInt(cursor.getColumnIndexOrThrow(COL_SUBJECT_ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_SUBJECT_NAME)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_SUBJECT_CODE)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_SUBJECT_TEACHER)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_SUBJECT_DESC)),
                cursor.getInt(cursor.getColumnIndexOrThrow(COL_SUBJECT_USER_ID)),
                isDeleted,
                cursor.getInt(cursor.getColumnIndexOrThrow(COL_SUBJECT_COLOR_INDEX))
        );
    }

    private Task taskFromCursor(Cursor cursor) {
        int subjectColumn = cursor.getColumnIndexOrThrow(COL_TASK_SUBJECT_ID);
        int subjectId = cursor.isNull(subjectColumn) ? -1 : cursor.getInt(subjectColumn);
        int isDeletedIndex = cursor.getColumnIndex(COL_IS_DELETED);
        int isDeleted = isDeletedIndex != -1 ? cursor.getInt(isDeletedIndex) : 0;
        return new Task(
                cursor.getInt(cursor.getColumnIndexOrThrow(COL_TASK_ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_TASK_TITLE)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_TASK_DESCRIPTION)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_TASK_DUE_DATE)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_TASK_PRIORITY)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_TASK_STATUS)),
                subjectId,
                cursor.getInt(cursor.getColumnIndexOrThrow(COL_TASK_USER_ID)),
                isDeleted
        );
    }
}
