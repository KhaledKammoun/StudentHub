package com.example.gestioncomptes;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;

public final class CourseColorPicker {

    private static final int CIRCLE_SIZE_DP = 36;

    private CourseColorPicker() {
    }

    public static void populate(
            Context context,
            LinearLayout container,
            int selectedIndex,
            OnColorSelectedListener listener
    ) {
        container.removeAllViews();
        String[] colorNames = context.getResources().getStringArray(R.array.course_palette_names);
        int spacing = context.getResources().getDimensionPixelSize(R.dimen.space_8);
        int size = Math.round(CIRCLE_SIZE_DP * context.getResources().getDisplayMetrics().density);

        for (int i = 0; i < CourseColorUtils.PALETTE_SIZE; i++) {
            final int index = i;
            View circle = new View(context);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(size, size);
            params.gravity = Gravity.CENTER_VERTICAL;
            if (i > 0) {
                params.leftMargin = spacing;
            }
            circle.setLayoutParams(params);
            circle.setBackground(createBackground(
                    context.getColor(CourseColorUtils.colorResource(i)),
                    i == selectedIndex
            ));
            circle.setContentDescription(context.getString(
                    R.string.course_color_accessibility, colorNames[i]
            ));
            circle.setClickable(true);
            circle.setFocusable(true);
            circle.setOnClickListener(v -> {
                listener.onColorSelected(index);
                for (int j = 0; j < container.getChildCount(); j++) {
                    View child = container.getChildAt(j);
                    child.setBackground(createBackground(
                            context.getColor(CourseColorUtils.colorResource(j)),
                            j == index
                    ));
                }
            });
            container.addView(circle);
        }
    }

    private static GradientDrawable createBackground(int fillColor, boolean selected) {
        GradientDrawable background = new GradientDrawable();
        background.setShape(GradientDrawable.OVAL);
        background.setColor(fillColor);
        background.setStroke(selected ? 3 : 1, selected ? Color.WHITE : 0xFFE5E7EB);
        return background;
    }

    public interface OnColorSelectedListener {
        void onColorSelected(int index);
    }
}
