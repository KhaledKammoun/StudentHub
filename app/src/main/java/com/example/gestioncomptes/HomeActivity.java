package com.example.gestioncomptes;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;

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
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class HomeActivity extends AppCompatActivity {

    private TextView tvGreeting;
    private TextView tvTodayDate;
    private TextView btnProfileMenu;
    private TextView tvWeeklyProgress;
    private LinearLayout layoutUpcomingTasks;
    private LinearLayout layoutCoursesCarousel;
    private FrameLayout emptyUpcomingContainer;
    private FrameLayout emptyCoursesContainer;
    private View cardWeeklyProgress;
    private View coursesScroll;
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
        tvWeeklyProgress = findViewById(R.id.tvWeeklyProgress);
        cardWeeklyProgress = findViewById(R.id.cardWeeklyProgress);
        layoutUpcomingTasks = findViewById(R.id.layoutUpcomingTasks);
        layoutCoursesCarousel = findViewById(R.id.layoutCoursesCarousel);
        emptyUpcomingContainer = findViewById(R.id.emptyUpcomingContainer);
        emptyCoursesContainer = findViewById(R.id.emptyCoursesContainer);
        coursesScroll = findViewById(R.id.coursesScroll);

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

        findViewById(R.id.btnCoursesSeeAll).setOnClickListener(v -> {
            Intent intent = new Intent(this, SubjectsActivity.class);
            startActivity(intent);
        });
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
            if (item.getItemId() == R.id.menu_language) {
                afficherChoixLangue();
                return true;
            }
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

    private void afficherChoixLangue() {
        String[] languages = new String[]{
                getString(R.string.lang_french),
                getString(R.string.lang_english)
        };
        LocaleListCompat currentLocales =
                AppCompatDelegate.getApplicationLocales();
        int currentSelection = 0;
        if (!currentLocales.isEmpty() && currentLocales.get(0) != null
                && "en".equalsIgnoreCase(currentLocales.get(0).getLanguage())) {
            currentSelection = 1;
        }

        new AlertDialog.Builder(this)
                .setTitle(R.string.title_choose_language)
                .setSingleChoiceItems(languages, currentSelection, (dialog, which) -> {
                    String languageTag = (which == 1) ? "en" : "fr";
                    AppCompatDelegate.setApplicationLocales(
                            LocaleListCompat.forLanguageTags(languageTag)
                    );
                    dialog.dismiss();
                })
                .setNegativeButton(R.string.btn_annuler, null)
                .show();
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
        for (Subject subject : subjects) {
            subjectsById.put(subject.getId(), subject);
        }

        updateProgress(tasks);
        renderCourses(subjects);
        renderUpcomingTasks(tasks, subjectsById);
    }

    private void updateProgress(ArrayList<Task> tasks) {
        int completed = 0;
        for (Task task : tasks) {
            if (isCompleted(task)) {
                completed++;
            }
        }
        int total = tasks.size();
        cardWeeklyProgress.setVisibility(total == 0 ? View.GONE : View.VISIBLE);
        if (total > 0) {
            tvWeeklyProgress.setText(getString(R.string.dashboard_progress_total, completed, total));
            ProgressBar progress = findViewById(R.id.progressWeekly);
            progress.setProgress(Math.round(completed * 100f / total));
        }
    }

    private void renderCourses(ArrayList<Subject> subjects) {
        layoutCoursesCarousel.removeAllViews();
        emptyCoursesContainer.removeAllViews();
        findViewById(R.id.btnCoursesSeeAll).setVisibility(
                subjects.isEmpty() ? View.GONE : View.VISIBLE
        );

        if (subjects.isEmpty()) {
            coursesScroll.setVisibility(View.GONE);
            emptyCoursesContainer.setVisibility(View.VISIBLE);
            addEmptyState(
                    emptyCoursesContainer,
                    R.drawable.ic_course,
                    R.string.dashboard_no_courses,
                    R.string.dashboard_empty_courses_detail,
                    R.string.dashboard_add_course,
                    this::ouvrirAjoutMatiere
            );
            return;
        }

        coursesScroll.setVisibility(View.VISIBLE);
        emptyCoursesContainer.setVisibility(View.GONE);
        LayoutInflater inflater = LayoutInflater.from(this);
        for (Subject subject : subjects) {
            int colorIndex = subject.getColorIndex();
            int color = getColor(CourseColorUtils.colorResource(colorIndex));

            View cardView = inflater.inflate(
                    R.layout.item_dashboard_course, layoutCoursesCarousel, false
            );
            MaterialCardView card = (MaterialCardView) cardView;
            TextView code = card.findViewById(R.id.tvDashboardCourseCode);
            code.setText(getString(R.string.google_classroom_code_compact, subject.getCode()));
            code.setTextColor(color);
            ((TextView) card.findViewById(R.id.tvDashboardCourseName)).setText(subject.getName());

            card.setOnClickListener(v -> {
                Intent intent = new Intent(this, SubjectDetailsActivity.class);
                intent.putExtra("subjectId", subject.getId());
                subjectDetailsLauncher.launch(intent);
            });
            layoutCoursesCarousel.addView(card);
        }
    }

    private void renderUpcomingTasks(
            ArrayList<Task> tasks,
            Map<Integer, Subject> subjectsById
    ) {
        layoutUpcomingTasks.removeAllViews();
        emptyUpcomingContainer.removeAllViews();
        ArrayList<Task> unfinishedTasks = new ArrayList<>();
        for (Task task : tasks) {
            if (!isCompleted(task)) {
                unfinishedTasks.add(task);
            }
        }
        unfinishedTasks.sort((first, second) -> {
            boolean firstHasDate = TaskDateUtils.isValidStorageDate(first.getDueDate());
            boolean secondHasDate = TaskDateUtils.isValidStorageDate(second.getDueDate());
            if (firstHasDate != secondHasDate) {
                return firstHasDate ? -1 : 1;
            }
            if (firstHasDate) {
                return first.getDueDate().compareTo(second.getDueDate());
            }
            return first.getTitle().compareToIgnoreCase(second.getTitle());
        });
        findViewById(R.id.btnTasksSeeAll).setVisibility(
                unfinishedTasks.isEmpty() ? View.GONE : View.VISIBLE
        );

        if (unfinishedTasks.isEmpty()) {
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

        emptyUpcomingContainer.setVisibility(View.GONE);
        LayoutInflater inflater = LayoutInflater.from(this);
        int count = Math.min(3, unfinishedTasks.size());
        for (int i = 0; i < count; i++) {
            Task task = unfinishedTasks.get(i);
            View cardView = inflater.inflate(
                    R.layout.item_dashboard_task, layoutUpcomingTasks, false
            );
            ((TextView) cardView.findViewById(R.id.tvDashboardTaskTitle)).setText(task.getTitle());

            Subject subject = subjectsById.get(task.getSubjectId());
            TextView course = cardView.findViewById(R.id.tvDashboardTaskCourse);
            View dot = cardView.findViewById(R.id.viewDashboardTaskDot);
            if (subject == null) {
                course.setVisibility(View.GONE);
                dot.setVisibility(View.GONE);
            } else {
                course.setText(subject.getName());
                dot.setBackgroundTintList(ColorStateList.valueOf(
                        getColor(CourseColorUtils.colorResource(subject.getColorIndex()))
                ));
            }
            TextView date = cardView.findViewById(R.id.tvDashboardTaskDate);
            if (TaskDateUtils.isValidStorageDate(task.getDueDate())) {
                long daysUntil = TaskDateUtils.daysUntil(task.getDueDate());
                date.setText(relativeDate(daysUntil));
                date.setTextColor(getColor(
                        daysUntil < 0 ? R.color.danger : R.color.text_secondary
                ));
            } else {
                date.setText(R.string.task_due_date_missing);
            }

            cardView.setOnClickListener(v -> {
                Intent intent = new Intent(this, TaskDetailsActivity.class);
                intent.putExtra("taskId", task.getId());
                taskDetailsLauncher.launch(intent);
            });
            layoutUpcomingTasks.addView(cardView);
        }
    }

    private String relativeDate(long daysUntil) {
        if (daysUntil < 0) {
            return getString(R.string.dashboard_deadline_overdue);
        }
        if (daysUntil == 0) {
            return getString(R.string.dashboard_deadline_today);
        }
        if (daysUntil == 1) {
            return getString(R.string.dashboard_deadline_tomorrow);
        }
        return getString(R.string.dashboard_deadline_in_days, daysUntil);
    }

    private void addEmptyState(
            FrameLayout container,
            int icon,
            int title,
            int detail,
            int actionTitle,
            Runnable action
    ) {
        View empty = LayoutInflater.from(this).inflate(
                R.layout.view_dashboard_empty_state, container, false
        );
        EmptyStateHelper.bind(empty, icon, title, detail, actionTitle, action);
        container.addView(empty);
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
