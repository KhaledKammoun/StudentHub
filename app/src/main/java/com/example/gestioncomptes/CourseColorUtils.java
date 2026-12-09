package com.example.gestioncomptes;

import android.content.Context;

public final class CourseColorUtils {

    public static final int PALETTE_SIZE = 8;

    private static final int[] COLOR_RESOURCES = {
            R.color.course_color_1,
            R.color.course_color_2,
            R.color.course_color_3,
            R.color.course_color_4,
            R.color.course_color_5,
            R.color.course_color_6,
            R.color.course_color_7,
            R.color.course_color_8
    };

    private static final int[] SURFACE_RESOURCES = {
            R.color.course_surface_1,
            R.color.course_surface_2,
            R.color.course_surface_3,
            R.color.course_surface_4,
            R.color.course_surface_5,
            R.color.course_surface_6,
            R.color.course_surface_7,
            R.color.course_surface_8
    };

    private CourseColorUtils() {
    }

    public static int colorResource(int index) {
        return COLOR_RESOURCES[normalize(index)];
    }

    public static int surfaceResource(int index) {
        return SURFACE_RESOURCES[normalize(index)];
    }

    public static int color(Context context, int index) {
        return context.getColor(colorResource(index));
    }

    private static int normalize(int index) {
        return Math.floorMod(index, PALETTE_SIZE);
    }
}
