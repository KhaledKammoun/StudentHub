package com.example.gestioncomptes;

import android.app.Activity;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.view.View;

import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;

import com.google.android.material.snackbar.Snackbar;

public final class FeedbackHelper {

    public static final String EXTRA_MESSAGE = "feedbackMessage";
    public static final String EXTRA_UNDO_TYPE = "feedbackUndoType";
    public static final String EXTRA_ITEM_ID = "feedbackItemId";
    public static final String UNDO_TASK_ARCHIVE = "undoTaskArchive";
    public static final String UNDO_SUBJECT_ARCHIVE = "undoSubjectArchive";

    private FeedbackHelper() {
    }

    public static void show(Activity activity, CharSequence message) {
        show(activity, message, null, null);
    }

    public static void showUndo(Activity activity, CharSequence message, View.OnClickListener undoAction) {
        show(activity, message, activity.getString(R.string.btn_undo), undoAction);
    }

    public static void showResult(
            Activity activity,
            int resultCode,
            Intent data,
            DatabaseHelper dbHelper,
            int userId,
            Runnable refresh
    ) {
        if (resultCode != Activity.RESULT_OK || data == null) {
            return;
        }

        if (refresh != null) {
            refresh.run();
        }

        String message = data.getStringExtra(EXTRA_MESSAGE);
        if (message == null) {
            return;
        }

        String undoType = data.getStringExtra(EXTRA_UNDO_TYPE);
        int itemId = data.getIntExtra(EXTRA_ITEM_ID, -1);
        if (UNDO_TASK_ARCHIVE.equals(undoType) && itemId > 0) {
            showUndo(activity, message, view -> {
                if (dbHelper.restaurerTache(itemId, userId)) {
                    if (refresh != null) {
                        refresh.run();
                    }
                } else {
                    show(activity, activity.getString(R.string.err_enregistrement));
                }
            });
        } else if (UNDO_SUBJECT_ARCHIVE.equals(undoType) && itemId > 0) {
            showUndo(activity, message, view -> {
                if (dbHelper.restaurerMatiere(itemId, userId)) {
                    if (refresh != null) {
                        refresh.run();
                    }
                } else {
                    show(activity, activity.getString(R.string.err_enregistrement));
                }
            });
        } else {
            show(activity, message);
        }
    }

    private static void show(
            Activity activity,
            CharSequence message,
            CharSequence actionText,
            View.OnClickListener action
    ) {
        View content = activity.findViewById(android.R.id.content);
        Snackbar snackbar = Snackbar.make(content, message, Snackbar.LENGTH_LONG);

        View anchor = activity.findViewById(R.id.bottomNavigationView);
        if (anchor == null) {
            anchor = activity.findViewById(R.id.formBottomBar);
        }
        if (anchor != null) {
            snackbar.setAnchorView(anchor);
        }

        View snackbarView = snackbar.getView();
        snackbarView.setBackgroundResource(R.drawable.bg_snackbar);
        ViewCompat.setBackgroundTintList(
                snackbarView,
                ColorStateList.valueOf(ContextCompat.getColor(activity, R.color.text_primary))
        );
        snackbar.setTextColor(ContextCompat.getColor(activity, R.color.surface));
        if (actionText != null && action != null) {
            snackbar.setAction(actionText, action);
            snackbar.setActionTextColor(ContextCompat.getColor(activity, R.color.primary_light_bg));
        }
        snackbar.show();
    }
}
