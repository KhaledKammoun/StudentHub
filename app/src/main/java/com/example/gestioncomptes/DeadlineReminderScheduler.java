package com.example.gestioncomptes;

import android.content.Context;

import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import java.util.concurrent.TimeUnit;

public final class DeadlineReminderScheduler {
    private static final String UNIQUE_WORK_NAME = "daily_deadline_reminders";

    private DeadlineReminderScheduler() {
    }

    public static void enable(Context context) {
        Context appContext = context.getApplicationContext();
        DeadlineReminderSettings.setEnabled(appContext, true);
        DeadlineReminderNotification.createChannel(appContext);
        enqueueDailyWork(appContext);
    }

    public static void disable(Context context) {
        Context appContext = context.getApplicationContext();
        DeadlineReminderSettings.setEnabled(appContext, false);
        WorkManager.getInstance(appContext).cancelUniqueWork(UNIQUE_WORK_NAME);
    }

    public static void ensureScheduled(Context context) {
        Context appContext = context.getApplicationContext();
        if (DeadlineReminderSettings.isEnabled(appContext)) {
            DeadlineReminderNotification.createChannel(appContext);
            enqueueDailyWork(appContext);
        }
    }

    private static void enqueueDailyWork(Context context) {
        PeriodicWorkRequest request = new PeriodicWorkRequest.Builder(
                DeadlineReminderWorker.class,
                1,
                TimeUnit.DAYS
        ).build();
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                UNIQUE_WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
        );
    }
}
