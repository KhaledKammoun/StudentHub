package com.example.gestioncomptes;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.sqlite.SQLiteException;
import android.util.Log;
import android.widget.Toast;

public class SessionManager {
    private static final String PREF_NAME = "StudentHubSession";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_EMAIL = "email";
    private static final String KEY_PRENOM = "prenom";
    private static final String KEY_NOM = "nom";

    public static void saveSession(Context context, int userId, String email, String prenom, String nom) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        prefs.edit()
                .putInt(KEY_USER_ID, userId)
                .putString(KEY_EMAIL, DatabaseHelper.normalizeEmail(email))
                .putString(KEY_PRENOM, prenom)
                .putString(KEY_NOM, nom)
                .apply();
    }

    public static int getUserId(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return prefs.getInt(KEY_USER_ID, -1);
    }

    public static boolean isSessionValid(Context context) {
        int userId = getUserId(context);
        return userId > 0
                && DatabaseHelper.getInstance(context.getApplicationContext()).userExists(userId);
    }

    public static boolean requireValidSession(Activity activity) {
        try {
            if (isSessionValid(activity)) {
                return true;
            }
        } catch (SQLiteException exception) {
            Log.e("SessionManager", "Could not validate the current session", exception);
            Toast.makeText(
                    activity,
                    R.string.err_auth_indisponible,
                    Toast.LENGTH_SHORT
            ).show();
            redirectToLogin(activity);
            return false;
        }

        Toast.makeText(
                activity,
                R.string.err_session_utilisateur,
                Toast.LENGTH_SHORT
        ).show();
        redirectToLogin(activity);
        return false;
    }

    public static void logout(Activity activity) {
        redirectToLogin(activity);
    }

    private static void redirectToLogin(Activity activity) {
        clearSession(activity);
        Intent intent = new Intent(activity, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        activity.startActivity(intent);
        activity.finish();
    }

    public static String getEmail(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return prefs.getString(KEY_EMAIL, null);
    }

    public static String getPrenom(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return prefs.getString(KEY_PRENOM, null);
    }

    public static String getNom(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return prefs.getString(KEY_NOM, null);
    }

    public static void clearSession(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        prefs.edit().clear().apply();
    }
}
