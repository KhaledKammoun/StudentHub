package com.example.gestioncomptes;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "studenthub.db";
    private static final int DATABASE_VERSION = 5;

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

    public static final String TABLE_TASKS = "tasks";
    public static final String COL_TASK_ID = "id";
    public static final String COL_TASK_TITLE = "title";
    public static final String COL_TASK_DESCRIPTION = "description";
    public static final String COL_TASK_DUE_DATE = "due_date";
    public static final String COL_TASK_PRIORITY = "priority";
    public static final String COL_TASK_STATUS = "status";
    public static final String COL_TASK_SUBJECT_ID = "subject_id";
    public static final String COL_TASK_USER_ID = "user_id";

    public DatabaseHelper(Context context) {
        this(context, DATABASE_NAME);
    }

    DatabaseHelper(Context context, String databaseName) {
        super(context, databaseName, null, DATABASE_VERSION);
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

        ContentValues values = new ContentValues();
        values.put(COL_NOM, "Admin");
        values.put(COL_PRENOM, "Test");
        values.put(COL_EMAIL, "admin@test.com");
        values.put(COL_PASSWORD, "1234");
        db.insert(TABLE_USERS, null, values);

        String createSubjects = "CREATE TABLE " + TABLE_SUBJECTS + " ("
                + COL_SUBJECT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "

                + COL_SUBJECT_NAME + " TEXT NOT NULL, "

                + COL_SUBJECT_CODE + " TEXT NOT NULL, "

                + COL_SUBJECT_TEACHER + " TEXT, "

                + COL_SUBJECT_DESC + " TEXT, "

                + COL_SUBJECT_USER_ID + " INTEGER NOT NULL"

                + ")";
        db.execSQL(createSubjects);
        createTasksTable(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

        if (oldVersion < 2) {

            String createSubjects = "CREATE TABLE " + TABLE_SUBJECTS + " ("
                    + COL_SUBJECT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + COL_SUBJECT_NAME + " TEXT NOT NULL, "
                    + COL_SUBJECT_CODE + " TEXT NOT NULL, "
                    + COL_SUBJECT_TEACHER + " TEXT, "
                    + COL_SUBJECT_DESC + " TEXT, "
                    + COL_SUBJECT_USER_ID + " INTEGER NOT NULL"
                    + ")";
            db.execSQL(createSubjects);
        }

        if (oldVersion < 3) {
            createTasksTable(db);
        } else if (oldVersion < 5) {
            addTaskPlanningFields(db);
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
                + COL_TASK_USER_ID + " INTEGER NOT NULL"
                + ")";
        db.execSQL(createTasks);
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

    public boolean insererUtilisateur(String nom, String prenom, String email, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_NOM, nom);
        values.put(COL_PRENOM, prenom);
        values.put(COL_EMAIL, email);
        values.put(COL_PASSWORD, password);
        long resultat = db.insert(TABLE_USERS, null, values);
        db.close();
        return resultat != -1;
    }

    public User chercherParEmail(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        String requete = "SELECT * FROM " + TABLE_USERS + " WHERE " + COL_EMAIL + " = ?";
        String[] parametres = new String[]{email.trim()};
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
        db.close();
        return user;
    }

    public int getUserIdByEmail(String email) {

        SQLiteDatabase db = this.getReadableDatabase();

        String requete = "SELECT " + COL_ID + " FROM " + TABLE_USERS + " WHERE " + COL_EMAIL + " = ?";

        String[] parametres = new String[]{email.trim()};
        Cursor cursor = db.rawQuery(requete, parametres);

        int userId = -1;

        if (cursor.moveToFirst()) {
            userId = cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID));
        }

        cursor.close();
        db.close();
        return userId;
    }

    public boolean insererMatiere(Subject subject) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put(COL_SUBJECT_NAME, subject.getName());

        values.put(COL_SUBJECT_CODE, subject.getCode());

        values.put(COL_SUBJECT_TEACHER, subject.getTeacher());

        values.put(COL_SUBJECT_DESC, subject.getDescription());

        values.put(COL_SUBJECT_USER_ID, subject.getUserId());

        long resultat = db.insert(TABLE_SUBJECTS, null, values);

        db.close();
        return resultat != -1;
    }

    public ArrayList<Subject> getMatieresParUser(int userId) {

        ArrayList<Subject> liste = new ArrayList<>();

        SQLiteDatabase db = this.getReadableDatabase();

        String requete = "SELECT * FROM " + TABLE_SUBJECTS
                + " WHERE " + COL_SUBJECT_USER_ID + " = ?"
                + " ORDER BY " + COL_SUBJECT_NAME + " COLLATE NOCASE ASC";

        String[] parametres = new String[]{String.valueOf(userId)};

        Cursor cursor = db.rawQuery(requete, parametres);

        while (cursor.moveToNext()) {

            int id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_SUBJECT_ID));
            String name = cursor.getString(cursor.getColumnIndexOrThrow(COL_SUBJECT_NAME));
            String code = cursor.getString(cursor.getColumnIndexOrThrow(COL_SUBJECT_CODE));
            String teacher = cursor.getString(cursor.getColumnIndexOrThrow(COL_SUBJECT_TEACHER));
            String desc = cursor.getString(cursor.getColumnIndexOrThrow(COL_SUBJECT_DESC));
            int uid = cursor.getInt(cursor.getColumnIndexOrThrow(COL_SUBJECT_USER_ID));

            Subject s = new Subject(id, name, code, teacher, desc, uid);

            liste.add(s);
        }

        cursor.close();
        db.close();
        return liste;
    }

    public Subject getMatiereParId(int id, int userId) {

        SQLiteDatabase db = this.getReadableDatabase();

        String requete = "SELECT * FROM " + TABLE_SUBJECTS
                + " WHERE " + COL_SUBJECT_ID + " = ? AND " + COL_SUBJECT_USER_ID + " = ?";

        String[] parametres = new String[]{String.valueOf(id), String.valueOf(userId)};
        Cursor cursor = db.rawQuery(requete, parametres);

        Subject subject = null;

        if (cursor.moveToFirst()) {

            int sid = cursor.getInt(cursor.getColumnIndexOrThrow(COL_SUBJECT_ID));
            String name = cursor.getString(cursor.getColumnIndexOrThrow(COL_SUBJECT_NAME));
            String code = cursor.getString(cursor.getColumnIndexOrThrow(COL_SUBJECT_CODE));
            String teacher = cursor.getString(cursor.getColumnIndexOrThrow(COL_SUBJECT_TEACHER));
            String desc = cursor.getString(cursor.getColumnIndexOrThrow(COL_SUBJECT_DESC));
            int uid = cursor.getInt(cursor.getColumnIndexOrThrow(COL_SUBJECT_USER_ID));

            subject = new Subject(sid, name, code, teacher, desc, uid);
        }

        cursor.close();
        db.close();
        return subject;
    }

    public boolean modifierMatiere(Subject subject) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COL_SUBJECT_NAME, subject.getName());
        values.put(COL_SUBJECT_CODE, subject.getCode());
        values.put(COL_SUBJECT_TEACHER, subject.getTeacher());
        values.put(COL_SUBJECT_DESC, subject.getDescription());

        int lignes = db.update(
                TABLE_SUBJECTS,
                values,
                COL_SUBJECT_ID + " = ? AND " + COL_SUBJECT_USER_ID + " = ?",
                new String[]{String.valueOf(subject.getId()), String.valueOf(subject.getUserId())}
        );

        db.close();
        return lignes > 0;
    }

    public boolean supprimerMatiere(int id, int userId) {

        SQLiteDatabase db = this.getWritableDatabase();
        int lignes = db.delete(TABLE_SUBJECTS,
                COL_SUBJECT_ID + " = ? AND " + COL_SUBJECT_USER_ID + " = ?",
                new String[]{String.valueOf(id), String.valueOf(userId)});

        db.close();
        return lignes > 0;
    }

    public boolean insererTache(Task task) {
        SQLiteDatabase db = this.getWritableDatabase();
        if (!hasValidTaskSubject(db, task)) {
            db.close();
            return false;
        }
        ContentValues values = taskToContentValues(task);
        long resultat = db.insert(TABLE_TASKS, null, values);
        db.close();
        return resultat != -1;
    }

    public ArrayList<Task> getTachesParUser(int userId) {
        ArrayList<Task> tasks = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_TASKS
                + " WHERE " + COL_TASK_USER_ID + " = ?"
                + " ORDER BY CASE WHEN " + COL_TASK_STATUS + " = '"
                + Task.STATUS_COMPLETED + "' THEN 1 ELSE 0 END, "
                + "CASE WHEN " + COL_TASK_DUE_DATE + " IS NULL THEN 1 ELSE 0 END, "
                + COL_TASK_DUE_DATE + " ASC, " + COL_TASK_ID + " DESC";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(userId)});

        while (cursor.moveToNext()) {
            tasks.add(taskFromCursor(cursor));
        }

        cursor.close();
        db.close();
        return tasks;
    }

    public Task getTacheParId(int taskId, int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_TASKS
                + " WHERE " + COL_TASK_ID + " = ? AND " + COL_TASK_USER_ID + " = ?";
        Cursor cursor = db.rawQuery(query, new String[]{
                String.valueOf(taskId),
                String.valueOf(userId)
        });

        Task task = cursor.moveToFirst() ? taskFromCursor(cursor) : null;
        cursor.close();
        db.close();
        return task;
    }

    public boolean modifierTache(Task task) {
        SQLiteDatabase db = this.getWritableDatabase();
        if (!hasValidTaskSubject(db, task)) {
            db.close();
            return false;
        }
        ContentValues values = taskToContentValues(task);
        int lignes = db.update(
                TABLE_TASKS,
                values,
                COL_TASK_ID + " = ? AND " + COL_TASK_USER_ID + " = ?",
                new String[]{String.valueOf(task.getId()), String.valueOf(task.getUserId())}
        );
        db.close();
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
        db.close();
        return lignes > 0;
    }

    public boolean supprimerTache(int taskId, int userId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int lignes = db.delete(
                TABLE_TASKS,
                COL_TASK_ID + " = ? AND " + COL_TASK_USER_ID + " = ?",
                new String[]{String.valueOf(taskId), String.valueOf(userId)}
        );
        db.close();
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
        return values;
    }

    private Task taskFromCursor(Cursor cursor) {
        int subjectColumn = cursor.getColumnIndexOrThrow(COL_TASK_SUBJECT_ID);
        int subjectId = cursor.isNull(subjectColumn) ? -1 : cursor.getInt(subjectColumn);
        return new Task(
                cursor.getInt(cursor.getColumnIndexOrThrow(COL_TASK_ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_TASK_TITLE)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_TASK_DESCRIPTION)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_TASK_DUE_DATE)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_TASK_PRIORITY)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_TASK_STATUS)),
                subjectId,
                cursor.getInt(cursor.getColumnIndexOrThrow(COL_TASK_USER_ID))
        );
    }
}