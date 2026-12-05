package com.example.gestioncomptes;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Locale;

public class HomeActivity extends AppCompatActivity {

    private static final int MAX_HOME_ITEMS = 3;

    private TextView tvGreeting;
    private View btnProfileMenu;
    private LinearLayout layoutCoursesContainer;
    private LinearLayout layoutTasksContainer;
    private DatabaseHelper dbHelper;
    private String emailUtilisateur;
    private String prenomUtilisateur;
    private int currentUserId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);
        WindowInsetsHelper.apply(this);

        dbHelper = new DatabaseHelper(this);
        tvGreeting = findViewById(R.id.tvGreeting);
        btnProfileMenu = findViewById(R.id.btnProfileMenu);
        layoutCoursesContainer = findViewById(R.id.layoutCoursesContainer);
        layoutTasksContainer = findViewById(R.id.layoutTasksContainer);

        prenomUtilisateur = getIntent().getStringExtra("prenom");
        emailUtilisateur = getIntent().getStringExtra("email");
        currentUserId = getIntent().getIntExtra("userId", -1);

        if (currentUserId <= 0) {
            currentUserId = SessionManager.getUserId(this);
            emailUtilisateur = SessionManager.getEmail(this);
            prenomUtilisateur = SessionManager.getPrenom(this);
        }

        if (currentUserId <= 0) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        SessionManager.saveSession(this, currentUserId, emailUtilisateur, prenomUtilisateur, "");

        tvGreeting.setText(prenomUtilisateur == null || prenomUtilisateur.trim().isEmpty()
                ? getString(R.string.bienvenue)
                : getString(R.string.bienvenue_avec_prenom, prenomUtilisateur));

        btnProfileMenu.setOnClickListener(v -> showProfileMenu());

        findViewById(R.id.btnCoursesAdd).setOnClickListener(v -> {
            Intent intent = new Intent(this, AddSubjectActivity.class);
            intent.putExtra("userId", currentUserId);
            startActivity(intent);
        });
        findViewById(R.id.btnCoursesSeeAll).setOnClickListener(v -> {
            Intent intent = new Intent(this, SubjectsActivity.class);
            intent.putExtra("userId", currentUserId);
            startActivity(intent);
        });

        findViewById(R.id.btnTasksAdd).setOnClickListener(v -> {
            Intent intent = new Intent(this, AddTaskActivity.class);
            intent.putExtra("userId", currentUserId);
            startActivity(intent);
        });
        findViewById(R.id.btnTasksSeeAll).setOnClickListener(v -> {
            Intent intent = new Intent(this, TaskActivity.class);
            intent.putExtra("userId", currentUserId);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (currentUserId > 0) {
            BottomNavHelper.setup(this, R.id.nav_home, currentUserId);
            chargerContenuAccueil();
        }
    }

    private void showProfileMenu() {
        PopupMenu popup = new PopupMenu(this, btnProfileMenu);
        popup.getMenuInflater().inflate(R.menu.profile_menu, popup.getMenu());
        popup.getMenu().findItem(R.id.menu_profile_email).setTitle(emailUtilisateur != null ? emailUtilisateur : "");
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

    private void chargerContenuAccueil() {
        // Courses
        layoutCoursesContainer.removeAllViews();
        ArrayList<Subject> subjects = dbHelper.getMatieresParUser(currentUserId);
        if (subjects.isEmpty()) {
            View empty = LayoutInflater.from(this).inflate(R.layout.view_empty_state, layoutCoursesContainer, false);
            ((TextView) empty.findViewById(R.id.tvEmptyTitle)).setText(R.string.aucune_matiere);
            ((TextView) empty.findViewById(R.id.tvEmptyDetail)).setText(R.string.sous_titre_liste_matieres);
            layoutCoursesContainer.addView(empty);
        } else {
            int count = Math.min(subjects.size(), MAX_HOME_ITEMS);
            for (int i = 0; i < count; i++) {
                Subject s = subjects.get(i);
                View row = LayoutInflater.from(this).inflate(R.layout.item_subject, layoutCoursesContainer, false);
                ((TextView) row.findViewById(R.id.tvSubjectName)).setText(s.getName());
                ((TextView) row.findViewById(R.id.tvSubjectCode)).setText(s.getCode());
                String teacher = s.getTeacher();
                ((TextView) row.findViewById(R.id.tvSubjectTeacher)).setText(teacher == null || teacher.trim().isEmpty() ? getString(R.string.teacher_not_set) : teacher);
                row.setOnClickListener(v -> {
                    Intent intent = new Intent(this, SubjectDetailsActivity.class);
                    intent.putExtra("userId", currentUserId);
                    intent.putExtra("subjectId", s.getId());
                    startActivity(intent);
                });
                layoutCoursesContainer.addView(row);
            }
        }

        // Tasks
        layoutTasksContainer.removeAllViews();
        ArrayList<Task> tasks = dbHelper.getTachesParUser(currentUserId);
        if (tasks.isEmpty()) {
            View empty = LayoutInflater.from(this).inflate(R.layout.view_empty_state, layoutTasksContainer, false);
            ((TextView) empty.findViewById(R.id.tvEmptyTitle)).setText(R.string.aucune_tache);
            ((TextView) empty.findViewById(R.id.tvEmptyDetail)).setText(R.string.aucune_tache_detail);
            layoutTasksContainer.addView(empty);
        } else {
            int count = Math.min(tasks.size(), MAX_HOME_ITEMS);
            for (int i = 0; i < count; i++) {
                Task t = tasks.get(i);
                View row = LayoutInflater.from(this).inflate(R.layout.item_task, layoutTasksContainer, false);
                ((TextView) row.findViewById(R.id.tvTaskTitle)).setText(t.getTitle());
                View desc = row.findViewById(R.id.tvTaskDescription);
                if (desc != null) desc.setVisibility(View.GONE);
                View prio = row.findViewById(R.id.tvTaskPriority);
                if (prio != null) prio.setVisibility(View.GONE);
                View stat = row.findViewById(R.id.tvTaskStatus);
                if (stat != null) stat.setVisibility(View.GONE);
                ((TextView) row.findViewById(R.id.tvTaskDueDate)).setText(TaskDateUtils.toDisplayDate(t.getDueDate(), Locale.getDefault()));
                Subject sub = t.getSubjectId() > 0 ? dbHelper.getMatiereParId(t.getSubjectId(), currentUserId) : null;
                ((TextView) row.findViewById(R.id.tvTaskCourse)).setText(sub != null ? sub.getName() : getString(R.string.task_course_missing));
                row.setOnClickListener(v -> {
                    Intent intent = new Intent(this, TaskDetailsActivity.class);
                    intent.putExtra("userId", currentUserId);
                    intent.putExtra("taskId", t.getId());
                    startActivity(intent);
                });
                layoutTasksContainer.addView(row);
            }
        }
    }
}
