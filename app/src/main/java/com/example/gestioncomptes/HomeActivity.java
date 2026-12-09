package com.example.gestioncomptes;

import androidx.appcompat.app.AppCompatActivity;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.google.android.material.card.MaterialCardView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;

public class HomeActivity extends AppCompatActivity {

    private static final long MILLIS_PER_DAY = 24 * 60 * 60 * 1000L;

    private TextView tvGreeting;
    private TextView tvTodayDate;
    private TextView btnProfileMenu;
    private TextView tvWeeklyTasks;
    private TextView tvWeeklyProgress;
    private TextView tvWeeklyOverdue;
    private TextView tvWeeklyEmpty;
    private ProgressBar progressWeekly;
    private LinearLayout layoutUpcomingTasks;
    private LinearLayout layoutCoursesCarousel;
    private FrameLayout emptyUpcomingContainer;
    private FrameLayout emptyCoursesContainer;
    private DatabaseHelper dbHelper;
    private String emailUtilisateur;
    private String prenomUtilisateur;
    private String nomUtilisateur;
    private int currentUserId = -1;
    private ActivityResultLauncher<Intent> addSubjectLauncher;
    private ActivityResultLauncher<Intent> addTaskLauncher;
    private ActivityResultLauncher<Intent> subjectDetailsLauncher;
    private ActivityResultLauncher<Intent> taskDetailsLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);
        WindowInsetsHelper.apply(this);

        dbHelper = DatabaseHelper.getInstance(this);
        tvGreeting = findViewById(R.id.tvGreeting);
        tvTodayDate = findViewById(R.id.tvTodayDate);
        btnProfileMenu = findViewById(R.id.btnProfileMenu);
        tvWeeklyTasks = findViewById(R.id.tvWeeklyTasks);
        tvWeeklyProgress = findViewById(R.id.tvWeeklyProgress);
        tvWeeklyOverdue = findViewById(R.id.tvWeeklyOverdue);
        tvWeeklyEmpty = findViewById(R.id.tvWeeklyEmpty);
        progressWeekly = findViewById(R.id.progressWeekly);
        layoutUpcomingTasks = findViewById(R.id.layoutUpcomingTasks);
        layoutCoursesCarousel = findViewById(R.id.layoutCoursesCarousel);
        emptyUpcomingContainer = findViewById(R.id.emptyUpcomingContainer);
        emptyCoursesContainer = findViewById(R.id.emptyCoursesContainer);

        currentUserId = SessionManager.getUserId(this);
        prenomUtilisateur = SessionManager.getPrenom(this);
        nomUtilisateur = SessionManager.getNom(this);
        emailUtilisateur = SessionManager.getEmail(this);

        if (currentUserId <= 0) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        SessionManager.saveSession(
                this, currentUserId, emailUtilisateur, prenomUtilisateur, nomUtilisateur
        );
        TopBarHelper.setupTopLevel(this, getString(R.string.titre_accueil));
        registerActivityResults();
        configureHeader();
        btnProfileMenu.setOnClickListener(v -> showProfileMenu());

        findViewById(R.id.btnCoursesAdd).setOnClickListener(v -> ouvrirAjoutMatiere());
        findViewById(R.id.btnCoursesSeeAll).setOnClickListener(v -> {
            Intent intent = new Intent(this, SubjectsActivity.class);
            startActivity(intent);
        });
        findViewById(R.id.btnTasksAdd).setOnClickListener(v -> ouvrirAjoutTache());
        findViewById(R.id.btnTasksSeeAll).setOnClickListener(v -> {
            Intent intent = new Intent(this, TaskActivity.class);
            startActivity(intent);
        });
    }

    private void configureHeader() {
        if (isBlank(prenomUtilisateur)) {
            tvGreeting.setText(R.string.bienvenue);
        } else {
            tvGreeting.setText(getString(R.string.dashboard_greeting, prenomUtilisateur.trim()));
        }

        String date = new SimpleDateFormat("EEEE d MMMM yyyy", Locale.FRENCH)
                .format(Calendar.getInstance().getTime());
        tvTodayDate.setText(getString(R.string.dashboard_today_prefix, date));
        btnProfileMenu.setText(createInitials(prenomUtilisateur, nomUtilisateur));
        btnProfileMenu.setContentDescription(getString(R.string.profile_menu_accessibility));
    }

    private void registerActivityResults() {
        addSubjectLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> FeedbackHelper.showResult(
                        this, result.getResultCode(), result.getData(), dbHelper, currentUserId,
                        this::chargerContenuAccueil
                )
        );
        addTaskLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> FeedbackHelper.showResult(
                        this, result.getResultCode(), result.getData(), dbHelper, currentUserId,
                        this::chargerContenuAccueil
                )
        );
        subjectDetailsLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> FeedbackHelper.showResult(
                        this, result.getResultCode(), result.getData(), dbHelper, currentUserId,
                        this::chargerContenuAccueil
                )
        );
        taskDetailsLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> FeedbackHelper.showResult(
                        this, result.getResultCode(), result.getData(), dbHelper, currentUserId,
                        this::chargerContenuAccueil
                )
        );
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (currentUserId > 0) {
            BottomNavHelper.setup(this, R.id.nav_home);
            chargerContenuAccueil();
        }
    }

    private void showProfileMenu() {
        PopupMenu popup = new PopupMenu(this, btnProfileMenu);
        popup.getMenuInflater().inflate(R.menu.profile_menu, popup.getMenu());
        popup.getMenu().findItem(R.id.menu_profile_email)
                .setTitle(emailUtilisateur == null ? "" : emailUtilisateur);
        popup.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.menu_logout) {
                SessionManager.clearSession(this);
                startActivity(new Intent(this, LoginActivity.class));
                finish();
                return true;
            }
            return false;
        });
        popup.show();
    }

    private void ouvrirAjoutMatiere() {
        Intent intent = new Intent(this, AddSubjectActivity.class);
        addSubjectLauncher.launch(intent);
    }

    private void ouvrirAjoutTache() {
        Intent intent = new Intent(this, AddTaskActivity.class);
        addTaskLauncher.launch(intent);
    }

    private void chargerContenuAccueil() {
        ArrayList<Subject> subjects = dbHelper.getMatieresParUser(currentUserId);
        ArrayList<Task> tasks = dbHelper.getTachesParUser(currentUserId);
        Map<Integer, Subject> subjectsById = new HashMap<>();
        Map<Integer, Integer> pendingTasksBySubject = new HashMap<>();
        for (Subject subject : subjects) {
            subjectsById.put(subject.getId(), subject);
        }
        for (Task task : tasks) {
            if (!isCompleted(task) && task.getSubjectId() > 0) {
                int subjectId = task.getSubjectId();
                int count = pendingTasksBySubject.containsKey(subjectId)
                        ? pendingTasksBySubject.get(subjectId)
                        : 0;
                pendingTasksBySubject.put(subjectId, count + 1);
            }
        }

        updateWeeklyProgress(tasks);
        Map<Integer, Integer> subjectColorIndexes =
                renderCourses(subjects, pendingTasksBySubject);
        renderUpcomingTasks(tasks, subjectsById, subjectColorIndexes);
    }

    private void updateWeeklyProgress(ArrayList<Task> tasks) {
        Calendar start = Calendar.getInstance(Locale.FRENCH);
        start.setFirstDayOfWeek(Calendar.MONDAY);
        start.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
        clearTime(start);
        Calendar end = (Calendar) start.clone();
        end.add(Calendar.DAY_OF_MONTH, 6);

        String weekStart = formatStorageDate(start);
        String weekEnd = formatStorageDate(end);
        String today = formatStorageDate(Calendar.getInstance());
        int total = 0;
        int completed = 0;
        int overdue = 0;

        for (Task task : tasks) {
            String dueDate = task.getDueDate();
            if (!TaskDateUtils.isValidStorageDate(dueDate)) {
                continue;
            }
            boolean isDone = isCompleted(task);
            if (dueDate.compareTo(weekStart) >= 0 && dueDate.compareTo(weekEnd) <= 0) {
                total++;
                if (isDone) {
                    completed++;
                }
            }
            if (!isDone && dueDate.compareTo(today) < 0) {
                overdue++;
            }
        }

        int toDo = total - completed;
        tvWeeklyTasks.setText(getResources().getQuantityString(
                R.plurals.dashboard_weekly_tasks, toDo, toDo
        ));
        tvWeeklyProgress.setText(getResources().getQuantityString(
                R.plurals.dashboard_progress, total, completed, total
        ));
        progressWeekly.setProgress(total == 0 ? 0 : Math.round(completed * 100f / total));
        tvWeeklyEmpty.setVisibility(total == 0 ? View.VISIBLE : View.GONE);
        if (overdue > 0) {
            tvWeeklyOverdue.setText(getString(R.string.dashboard_overdue, overdue));
            tvWeeklyOverdue.setVisibility(View.VISIBLE);
        } else {
            tvWeeklyOverdue.setVisibility(View.GONE);
        }
    }

    private Map<Integer, Integer> renderCourses(
            ArrayList<Subject> subjects,
            Map<Integer, Integer> pendingTasksBySubject
    ) {
        layoutCoursesCarousel.removeAllViews();
        emptyCoursesContainer.removeAllViews();
        Map<Integer, Integer> subjectColorIndexes = new HashMap<>();

        if (subjects.isEmpty()) {
            layoutCoursesCarousel.setVisibility(View.GONE);
            emptyCoursesContainer.setVisibility(View.VISIBLE);
            addEmptyState(
                    emptyCoursesContainer,
                    R.drawable.ic_course,
                    R.string.dashboard_no_courses,
                    R.string.dashboard_empty_courses_detail,
                    R.string.dashboard_add_course,
                    this::ouvrirAjoutMatiere
            );
            return subjectColorIndexes;
        }

        layoutCoursesCarousel.setVisibility(View.VISIBLE);
        emptyCoursesContainer.setVisibility(View.GONE);
        LayoutInflater inflater = LayoutInflater.from(this);
        for (int i = 0; i < subjects.size(); i++) {
            Subject subject = subjects.get(i);
            int colorIndex = subject.getColorIndex();
            subjectColorIndexes.put(subject.getId(), colorIndex);
            int color = getColor(CourseColorUtils.colorResource(colorIndex));
            int surfaceColor = getColor(CourseColorUtils.surfaceResource(colorIndex));

            View cardView = inflater.inflate(
                    R.layout.item_dashboard_course, layoutCoursesCarousel, false
            );
            MaterialCardView card = (MaterialCardView) cardView;
            card.setCardBackgroundColor(surfaceColor);
            TextView code = card.findViewById(R.id.tvDashboardCourseCode);
            code.setText(subject.getCode());
            code.setTextColor(color);
            code.setBackgroundTintList(ColorStateList.valueOf(getColor(R.color.surface)));
            ((TextView) card.findViewById(R.id.tvDashboardCourseName)).setText(subject.getName());

            int pendingCount = pendingTasksBySubject.containsKey(subject.getId())
                    ? pendingTasksBySubject.get(subject.getId())
                    : 0;
            TextView pending = card.findViewById(R.id.tvDashboardCoursePending);
            pending.setText(getResources().getQuantityString(
                    R.plurals.dashboard_pending_tasks, pendingCount, pendingCount
            ));

            card.setOnClickListener(v -> {
                Intent intent = new Intent(this, SubjectDetailsActivity.class);
                intent.putExtra("subjectId", subject.getId());
                subjectDetailsLauncher.launch(intent);
            });
            layoutCoursesCarousel.addView(card);
        }
        return subjectColorIndexes;
    }

    private void renderUpcomingTasks(
            ArrayList<Task> tasks,
            Map<Integer, Subject> subjectsById,
            Map<Integer, Integer> subjectColorIndexes
    ) {
        layoutUpcomingTasks.removeAllViews();
        emptyUpcomingContainer.removeAllViews();
        ArrayList<Task> datedTasks = new ArrayList<>();
        for (Task task : tasks) {
            if (!isCompleted(task) && TaskDateUtils.isValidStorageDate(task.getDueDate())) {
                datedTasks.add(task);
            }
        }
        datedTasks.sort((first, second) -> first.getDueDate().compareTo(second.getDueDate()));

        if (datedTasks.isEmpty()) {
            layoutUpcomingTasks.setVisibility(View.GONE);
            emptyUpcomingContainer.setVisibility(View.VISIBLE);
            addEmptyState(
                    emptyUpcomingContainer,
                    R.drawable.ic_task,
                    R.string.dashboard_empty_deadlines_title,
                    R.string.dashboard_empty_deadlines_detail,
                    R.string.dashboard_add_task,
                    this::ouvrirAjoutTache
            );
            return;
        }

        layoutUpcomingTasks.setVisibility(View.VISIBLE);
        emptyUpcomingContainer.setVisibility(View.GONE);
        LayoutInflater inflater = LayoutInflater.from(this);
        int count = Math.min(3, datedTasks.size());
        for (int i = 0; i < count; i++) {
            Task task = datedTasks.get(i);
            View cardView = inflater.inflate(
                    R.layout.item_dashboard_deadline, layoutUpcomingTasks, false
            );
            TextView date = cardView.findViewById(R.id.tvDeadlineDate);
            long daysUntil = daysUntil(task.getDueDate());
            setDeadlineLabel(date, daysUntil);
            ((TextView) cardView.findViewById(R.id.tvDeadlineTitle)).setText(task.getTitle());

            Subject subject = subjectsById.get(task.getSubjectId());
            TextView course = cardView.findViewById(R.id.tvDeadlineCourse);
            course.setText(subject == null
                    ? getString(R.string.task_course_missing)
                    : subject.getName());
            View dot = cardView.findViewById(R.id.viewDeadlineCourseDot);
            int subjectColorIndex = subjectColorIndexes.containsKey(task.getSubjectId())
                    ? subjectColorIndexes.get(task.getSubjectId())
                    : 0;
            dot.setBackgroundTintList(ColorStateList.valueOf(
                    getColor(CourseColorUtils.colorResource(subjectColorIndex))
            ));
            setPriorityBadge(cardView.findViewById(R.id.tvDeadlinePriority), task.getPriority());

            cardView.setOnClickListener(v -> {
                Intent intent = new Intent(this, TaskDetailsActivity.class);
                intent.putExtra("taskId", task.getId());
                taskDetailsLauncher.launch(intent);
            });
            layoutUpcomingTasks.addView(cardView);
        }
    }

    private void setDeadlineLabel(TextView view, long daysUntil) {
        int color;
        int background;
        if (daysUntil < 0) {
            view.setText(R.string.dashboard_deadline_overdue);
            color = R.color.danger;
            background = R.color.danger_surface;
        } else if (daysUntil == 0) {
            view.setText(R.string.dashboard_deadline_today);
            color = R.color.warning;
            background = R.color.warning_surface;
        } else if (daysUntil == 1) {
            view.setText(R.string.dashboard_deadline_tomorrow);
            color = R.color.primary;
            background = R.color.primary_container;
        } else {
            view.setText(getString(R.string.dashboard_deadline_in_days, daysUntil));
            color = R.color.text_secondary;
            background = R.color.surface_subtle;
        }
        view.setTextColor(getColor(color));
        view.setBackgroundTintList(ColorStateList.valueOf(getColor(background)));
    }

    private void setPriorityBadge(TextView view, String priority) {
        int label;
        int foreground;
        int background;
        if (Task.PRIORITY_HIGH.equals(priority)) {
            label = R.string.priority_high_label;
            foreground = R.color.danger;
            background = R.color.danger_surface;
        } else if (Task.PRIORITY_LOW.equals(priority)) {
            label = R.string.priority_low_label;
            foreground = R.color.success;
            background = R.color.success_surface;
        } else {
            label = R.string.priority_medium_label;
            foreground = R.color.warning;
            background = R.color.warning_surface;
        }
        view.setText(label);
        view.setTextColor(getColor(foreground));
        view.setBackgroundTintList(ColorStateList.valueOf(getColor(background)));
    }

    private void addEmptyState(
            FrameLayout container,
            int icon,
            int title,
            int detail,
            int actionTitle,
            Runnable action
    ) {
        View empty = LayoutInflater.from(this).inflate(R.layout.view_empty_state, container, false);
        EmptyStateHelper.bind(empty, icon, title, detail, actionTitle, action);
        container.addView(empty);
    }

    private long daysUntil(String dueDate) {
        Calendar due = TaskDateUtils.toCalendar(dueDate);
        Calendar today = Calendar.getInstance();
        return dayNumber(due) - dayNumber(today);
    }

    private long dayNumber(Calendar calendar) {
        GregorianCalendar utcDate = new GregorianCalendar(TimeZone.getTimeZone("UTC"), Locale.ROOT);
        utcDate.clear();
        utcDate.set(
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );
        return utcDate.getTimeInMillis() / MILLIS_PER_DAY;
    }

    private String formatStorageDate(Calendar calendar) {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).format(calendar.getTime());
    }

    private void clearTime(Calendar calendar) {
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
    }

    private boolean isCompleted(Task task) {
        return Task.STATUS_COMPLETED.equals(task.getStatus());
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private String createInitials(String firstName, String lastName) {
        String first = isBlank(firstName) ? "" : firstName.trim();
        String last = isBlank(lastName) ? "" : lastName.trim();
        if (first.isEmpty()) {
            return "—";
        }

        StringBuilder initials = new StringBuilder(first.substring(0, 1));
        if (!last.isEmpty()) {
            initials.append(last.substring(0, 1));
        } else if (first.length() > 1) {
            initials.append(first.substring(1, 2));
        }
        return initials.toString().toUpperCase(Locale.FRENCH);
    }
}
