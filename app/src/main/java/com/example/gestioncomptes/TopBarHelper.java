package com.example.gestioncomptes;

import android.app.Activity;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;

public class TopBarHelper {

    public static void setup(Activity activity, String title) {
        setup(activity, title, v -> activity.finish());
    }

    public static void setupTopLevel(Activity activity, String title) {
        View topBar = activity.findViewById(R.id.topBarContainer);
        if (topBar == null) {
            return;
        }

        ImageButton btnBack = topBar.findViewById(R.id.btnTopBarBack);
        TextView tvTitle = topBar.findViewById(R.id.tvTopBarTitle);

        if (tvTitle != null) {
            tvTitle.setText(title);
        }

        if (btnBack != null) {
            btnBack.setVisibility(View.INVISIBLE);
        }
    }

    public static void setupDetail(
            Activity activity,
            String title,
            View.OnClickListener onEditClick,
            View.OnClickListener onArchiveClick
    ) {
        setup(activity, title);
        ImageButton edit = activity.findViewById(R.id.btnTopBarEdit);
        ImageButton archive = activity.findViewById(R.id.btnTopBarArchive);
        if (edit != null && onEditClick != null) {
            edit.setVisibility(View.VISIBLE);
            edit.setOnClickListener(onEditClick);
        }
        if (archive != null && onArchiveClick != null) {
            archive.setVisibility(View.VISIBLE);
            archive.setOnClickListener(onArchiveClick);
        }
    }

    public static void setup(Activity activity, String title, View.OnClickListener onBackClickListener) {
        View topBar = activity.findViewById(R.id.topBarContainer);
        if (topBar == null) {
            return;
        }

        ImageButton btnBack = topBar.findViewById(R.id.btnTopBarBack);
        TextView tvTitle = topBar.findViewById(R.id.tvTopBarTitle);

        if (tvTitle != null) {
            tvTitle.setText(title);
        }

        if (btnBack != null) {
            btnBack.setVisibility(View.VISIBLE);
            btnBack.setOnClickListener(onBackClickListener);
        }
    }

    public static void setTitle(Activity activity, String title) {
        View topBar = activity.findViewById(R.id.topBarContainer);
        if (topBar != null) {
            TextView tvTitle = topBar.findViewById(R.id.tvTopBarTitle);
            if (tvTitle != null) {
                tvTitle.setText(title);
            }
        }
    }
}
