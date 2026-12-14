package com.example.gestioncomptes;

import android.content.Context;
import android.content.SharedPreferences;

public final class DeadlineReminderSettings {
    private static final String PREFERENCES_NAME = "StudentHubReminderSettings";
    private static final String KEY_ENABLED = "deadline_reminders_enabled";

    private DeadlineReminderSettings() {
    }

    public static boolean isEnabled(Context context) {
        return preferences(context).getBoolean(KEY_ENABLED, false);
    }

    public static void setEnabled(Context context, boolean enabled) {
        preferences(context).edit().putBoolean(KEY_ENABLED, enabled).apply();
    }

    private static SharedPreferences preferences(Context context) {
        return context.getApplicationContext().getSharedPreferences(
                PREFERENCES_NAME, Context.MODE_PRIVATE);
    }
}
