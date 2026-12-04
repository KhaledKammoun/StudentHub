package com.example.gestioncomptes;

import java.text.DateFormat;
import java.text.ParsePosition;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.regex.Pattern;

public final class TaskDateUtils {
    private static final String STORAGE_PATTERN = "yyyy-MM-dd";
    private static final Pattern STORAGE_DATE_PATTERN =
            Pattern.compile("\\d{4}-\\d{2}-\\d{2}");

    private TaskDateUtils() {
    }

    public static String fromDatePicker(int year, int month, int day) {
        Calendar calendar = Calendar.getInstance();
        calendar.clear();
        calendar.set(year, month, day, 12, 0, 0);
        return new SimpleDateFormat(STORAGE_PATTERN, Locale.ROOT).format(calendar.getTime());
    }

    public static boolean isValidStorageDate(String value) {
        return toCalendar(value) != null;
    }

    public static boolean isBeforeToday(String value) {
        Calendar dueDate = toCalendar(value);
        if (dueDate == null) {
            return false;
        }

        Calendar today = Calendar.getInstance();
        clearTime(dueDate);
        clearTime(today);
        return dueDate.before(today);
    }

    public static String toDisplayDate(String value, Locale locale) {
        Calendar calendar = toCalendar(value);
        if (calendar == null) {
            return "";
        }
        return DateFormat.getDateInstance(DateFormat.MEDIUM, locale)
                .format(calendar.getTime());
    }

    public static Calendar toCalendar(String value) {
        if (value == null || !STORAGE_DATE_PATTERN.matcher(value).matches()) {
            return null;
        }

        SimpleDateFormat format = new SimpleDateFormat(STORAGE_PATTERN, Locale.ROOT);
        format.setLenient(false);
        ParsePosition position = new ParsePosition(0);
        Date date = format.parse(value, position);
        if (date == null || position.getIndex() != value.length()) {
            return null;
        }

        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        return calendar;
    }

    private static void clearTime(Calendar calendar) {
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
    }
}
