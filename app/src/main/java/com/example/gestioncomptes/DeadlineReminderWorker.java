package com.example.gestioncomptes;

import android.content.Context;
import android.database.sqlite.SQLiteException;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class DeadlineReminderWorker extends Worker {
    private static final String TAG = "DeadlineReminderWorker";

    public DeadlineReminderWorker(
            @NonNull Context context,
            @NonNull WorkerParameters workerParams
    ) {
        super(context, workerParams);
    }

    @NonNull
    @Override
    public Result doWork() {
        Context context = getApplicationContext();
        if (!DeadlineReminderSettings.isEnabled(context)
                || !DeadlineReminderNotification.canPost(context)) {
            return Result.success();
        }

        try {
            if (!SessionManager.isSessionValid(context)) {
                return Result.success();
            }
            int userId = SessionManager.getUserId(context);
            Calendar calendar = Calendar.getInstance();
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.ROOT);
            String today = dateFormat.format(calendar.getTime());
            calendar.add(Calendar.DAY_OF_MONTH, 1);
            String tomorrow = dateFormat.format(new Date(calendar.getTimeInMillis()));

            DatabaseHelper database = DatabaseHelper.getInstance(context);
            ArrayList<Task> tasks = database.getUnfinishedTasksDueOnDates(
                    userId, today, tomorrow);
            for (Task task : tasks) {
                boolean dueToday = today.equals(task.getDueDate());
                try {
                    DeadlineReminderNotification.show(context, task, dueToday);
                } catch (SecurityException exception) {
                    Log.w(TAG, "Notification permission is no longer available.", exception);
                    return Result.success();
                }
            }
            return Result.success();
        } catch (SQLiteException exception) {
            Log.e(TAG, "Could not load tasks for deadline reminders.", exception);
            return Result.retry();
        }
    }
}
