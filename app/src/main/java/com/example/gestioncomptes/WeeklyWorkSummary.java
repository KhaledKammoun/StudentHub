package com.example.gestioncomptes;

import java.util.ArrayList;
import java.util.Calendar;

public final class WeeklyWorkSummary {

    private final long totalWorkedMillis;
    private final int sessionCount;
    private final ArrayList<SubjectWork> subjects;

    public WeeklyWorkSummary(
            long totalWorkedMillis,
            int sessionCount,
            ArrayList<SubjectWork> subjects
    ) {
        this.totalWorkedMillis = totalWorkedMillis;
        this.sessionCount = sessionCount;
        this.subjects = new ArrayList<>(subjects);
    }

    public long getTotalWorkedMillis() {
        return totalWorkedMillis;
    }

    public int getSessionCount() {
        return sessionCount;
    }

    public ArrayList<SubjectWork> getSubjects() {
        return new ArrayList<>(subjects);
    }

    public static long mondayStartMillis(long referenceMillis) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(referenceMillis);
        calendar.setFirstDayOfWeek(Calendar.MONDAY);
        calendar.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar.getTimeInMillis();
    }

    public static final class SubjectWork {
        private final int subjectId;
        private final String subjectName;
        private final int colorIndex;
        private final long workedMillis;
        private final int sessionCount;

        public SubjectWork(
                int subjectId,
                String subjectName,
                int colorIndex,
                long workedMillis,
                int sessionCount
        ) {
            this.subjectId = subjectId;
            this.subjectName = subjectName;
            this.colorIndex = colorIndex;
            this.workedMillis = workedMillis;
            this.sessionCount = sessionCount;
        }

        public int getSubjectId() {
            return subjectId;
        }

        public String getSubjectName() {
            return subjectName;
        }

        public int getColorIndex() {
            return colorIndex;
        }

        public long getWorkedMillis() {
            return workedMillis;
        }

        public int getSessionCount() {
            return sessionCount;
        }
    }
}
