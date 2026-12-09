package com.example.gestioncomptes;

import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputLayout;

public final class InputStyleHelper {

    private InputStyleHelper() {
    }

    public static void bind(MaterialCardView card, View input) {
        bind(card, input, null);
    }

    public static void bind(MaterialCardView card, View input, View errorMessage) {
        card.setCardBackgroundColor(ContextCompat.getColor(card.getContext(), R.color.surface_subtle));
        card.setStrokeWidth(0);
        if (input instanceof EditText) {
            input.setBackgroundResource(R.drawable.bg_input_filled);
        }
        input.setOnFocusChangeListener((view, hasFocus) -> {
            if (hasFocus) {
                card.setStrokeWidth(card.getResources().getDimensionPixelSize(R.dimen.input_focus_stroke_width));
                int color = errorMessage != null && errorMessage.getVisibility() == View.VISIBLE
                        ? R.color.danger
                        : R.color.primary;
                card.setStrokeColor(ContextCompat.getColor(card.getContext(), color));
            } else if (errorMessage == null || errorMessage.getVisibility() != View.VISIBLE) {
                card.setStrokeWidth(0);
            }
        });
    }

    public static void bind(TextInputLayout inputLayout) {
        inputLayout.setErrorEnabled(true);
        inputLayout.setErrorIconDrawable(null);
    }

    public static void showError(TextInputLayout inputLayout, CharSequence message) {
        inputLayout.setError(message);
    }

    public static void clearError(TextInputLayout inputLayout) {
        inputLayout.setError(null);
    }

    public static void showError(
            MaterialCardView card,
            TextView errorMessage,
            CharSequence message
    ) {
        errorMessage.setText(message);
        errorMessage.setVisibility(View.VISIBLE);
        card.setStrokeWidth(card.getResources().getDimensionPixelSize(
                R.dimen.input_focus_stroke_width
        ));
        card.setStrokeColor(ContextCompat.getColor(card.getContext(), R.color.danger));
    }

    public static void clearError(
            MaterialCardView card,
            View input,
            View errorMessage
    ) {
        errorMessage.setVisibility(View.GONE);
        card.setCardBackgroundColor(ContextCompat.getColor(
                card.getContext(), R.color.surface_subtle));
        if (input.hasFocus()) {
            card.setStrokeWidth(card.getResources().getDimensionPixelSize(
                    R.dimen.input_focus_stroke_width
            ));
            card.setStrokeColor(ContextCompat.getColor(card.getContext(), R.color.primary));
        } else {
            card.setStrokeWidth(0);
        }
    }
}
