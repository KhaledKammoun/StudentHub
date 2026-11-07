package com.example.gestioncomptes;

import android.content.ContentValues;
import android.content.Context;

import android.database.Cursor;

import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "studenthub.db";

    private static final int DATABASE_VERSION = 1;

    public static final String TABLE_USERS = "users";

    public static final String COL_ID = "id";

    public static final String COL_NOM = "nom";

    public static final String COL_PRENOM = "prenom";

    public static final String COL_EMAIL = "email";

    public static final String COL_PASSWORD = "password";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_USERS + " ("

                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "

                + COL_NOM + " TEXT NOT NULL, "

                + COL_PRENOM + " TEXT NOT NULL, "

                + COL_EMAIL + " TEXT NOT NULL UNIQUE, "

                + COL_PASSWORD + " TEXT NOT NULL"
                + ")";

        db.execSQL(createTable);

        ContentValues values = new ContentValues();

        values.put(COL_NOM, "Admin");

        values.put(COL_PRENOM, "Test");

        values.put(COL_EMAIL, "admin@test.com");

        values.put(COL_PASSWORD, "1234");

        db.insert(TABLE_USERS, null, values);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);

        onCreate(db);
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
        // ↑ Par défaut, on suppose qu'on ne trouvera personne.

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
}