package com.example.gestioncomptes;

import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

public final class EmptyStateHelper {

    private EmptyStateHelper() {
    }

    public static void bind(
            View state,
            int icon,
            int title,
            int subtitle,
            int actionLabel,
            Runnable action
    ) {
        ((ImageView) state.findViewById(R.id.ivEmptyStateIcon)).setImageResource(icon);
        ((TextView) state.findViewById(R.id.tvEmptyTitle)).setText(title);
        ((TextView) state.findViewById(R.id.tvEmptyDetail)).setText(subtitle);

        Button actionButton = state.findViewById(R.id.btnEmptyAction);
        if (actionLabel == 0 || action == null) {
            actionButton.setVisibility(View.GONE);
        } else {
            actionButton.setText(actionLabel);
            actionButton.setOnClickListener(view -> action.run());
            actionButton.setVisibility(View.VISIBLE);
        }
    }
}
