package com.example.gestioncomptes;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

public final class CourseColorPicker {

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
        int size = context.getResources().getDimensionPixelSize(R.dimen.course_color_size);
        int ringWidth = context.getResources().getDimensionPixelSize(
                R.dimen.course_color_ring_width
        );

        for (int i = 0; i < CourseColorUtils.PALETTE_SIZE; i++) {
            final int index = i;
            FrameLayout circle = new FrameLayout(context);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(size, size);
            params.gravity = Gravity.CENTER_VERTICAL;
            if (i > 0) {
                params.leftMargin = spacing;
            }
            circle.setLayoutParams(params);
            circle.setBackground(createBackground(
                    context.getColor(CourseColorUtils.colorResource(i)),
                    i == selectedIndex,
                    ringWidth,
                    context.getColor(R.color.text_primary)
            ));
            if (i == selectedIndex) {
                int innerSize = size - ringWidth * 2;
                View colorFill = new View(context);
                FrameLayout.LayoutParams fillParams = new FrameLayout.LayoutParams(
                        innerSize, innerSize, Gravity.CENTER
                );
                colorFill.setLayoutParams(fillParams);
                colorFill.setBackground(createBackground(
                        context.getColor(CourseColorUtils.colorResource(i)),
                        false,
                        0,
                        Color.TRANSPARENT
                ));
                circle.addView(colorFill);

                TextView check = new TextView(context);
                check.setText("\u2713");
                check.setTextColor(isLight(context.getColor(
                        CourseColorUtils.colorResource(i)
                )) ? context.getColor(R.color.text_primary) : Color.WHITE);
                check.setTextSize(18);
                check.setTypeface(check.getTypeface(), android.graphics.Typeface.BOLD);
                check.setGravity(Gravity.CENTER);
                circle.addView(check, new FrameLayout.LayoutParams(
                        innerSize, innerSize, Gravity.CENTER
                ));
            }
            String description = context.getString(
                    R.string.course_color_accessibility, colorNames[i]
            );
            circle.setContentDescription(i == selectedIndex
                    ? context.getString(R.string.course_color_selected, description)
                    : description);
            circle.setSelected(i == selectedIndex);
            circle.setClickable(true);
            circle.setFocusable(true);
            circle.setOnClickListener(v -> {
                listener.onColorSelected(index);
                populate(context, container, index, listener);
            });
            container.addView(circle);
        }
    }

    private static GradientDrawable createBackground(
            int fillColor,
            boolean selected,
            int ringWidth,
            int ringColor
    ) {
        GradientDrawable background = new GradientDrawable();
        background.setShape(GradientDrawable.OVAL);
        background.setColor(selected ? Color.TRANSPARENT : fillColor);
        if (selected || ringWidth > 0) {
            background.setStroke(selected ? ringWidth : 1, selected ? ringColor : 0xFFE5E7EB);
        }
        return background;
    }

    private static boolean isLight(int color) {
        double luminance = (0.299 * Color.red(color)
                + 0.587 * Color.green(color)
                + 0.114 * Color.blue(color)) / 255.0;
        return luminance > 0.6;
    }

    public interface OnColorSelectedListener {
        void onColorSelected(int index);
    }
}
