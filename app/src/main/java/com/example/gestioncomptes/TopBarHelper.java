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
            btnBack.setVisibility(View.GONE);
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
