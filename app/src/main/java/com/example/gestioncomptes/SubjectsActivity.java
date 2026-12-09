package com.example.gestioncomptes;

import androidx.appcompat.app.AppCompatActivity;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class SubjectsActivity extends AppCompatActivity {

    private int userId;
    private DatabaseHelper dbHelper;
    private SubjectAdapter adapter;
    private RecyclerView recyclerSubjects;
    private View emptyState;
    private View addAction;
    private EditText etSubjectSearch;
    private ArrayList<Subject> allSubjects = new ArrayList<>();
    private Map<Integer, Integer> activeTaskCounts = new HashMap<>();
    private ActivityResultLauncher<Intent> addSubjectLauncher;
    private ActivityResultLauncher<Intent> subjectDetailsLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_subjects);
        WindowInsetsHelper.apply(this);

        userId = SessionManager.getUserId(this);
        if (userId <= 0) {
            Toast.makeText(this, R.string.err_session_utilisateur, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        dbHelper = DatabaseHelper.getInstance(this);
        addSubjectLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> FeedbackHelper.showResult(
                        this, result.getResultCode(), result.getData(), dbHelper, userId,
                        this::refreshSubjects
                )
        );
        subjectDetailsLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> FeedbackHelper.showResult(
                        this, result.getResultCode(), result.getData(), dbHelper, userId,
                        this::refreshSubjects
                )
        );
        recyclerSubjects = findViewById(R.id.recyclerSubjects);
        emptyState = findViewById(R.id.emptyStateSubjects);
        addAction = findViewById(R.id.btnListAddAction);
        etSubjectSearch = findViewById(R.id.etSubjectSearch);
        adapter = new SubjectAdapter(subject -> {
            Intent intent = new Intent(this, SubjectDetailsActivity.class);
            intent.putExtra("subjectId", subject.getId());
            subjectDetailsLauncher.launch(intent);
        });
        recyclerSubjects.setLayoutManager(new LinearLayoutManager(this));
        recyclerSubjects.setAdapter(adapter);
        etSubjectSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                applySearch(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        TopBarHelper.setupTopLevel(this, getString(R.string.titre_liste_matieres));
        BottomNavHelper.setup(this, R.id.nav_courses);
        addAction.setOnClickListener(v -> ouvrirAjoutMatiere());
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (dbHelper == null) {
            return;
        }
        refreshSubjects();
    }

    private void refreshSubjects() {
        allSubjects = dbHelper.getMatieresParUser(userId);
        activeTaskCounts = new HashMap<>();
        for (Task task : dbHelper.getTachesParUser(userId)) {
            if (!Task.STATUS_COMPLETED.equals(task.getStatus()) && task.getSubjectId() > 0) {
                int id = task.getSubjectId();
                int count = activeTaskCounts.containsKey(id) ? activeTaskCounts.get(id) : 0;
                activeTaskCounts.put(id, count + 1);
            }
        }
        adapter.setActiveTaskCounts(activeTaskCounts);
        applySearch(etSubjectSearch.getText().toString());
    }

    private void applySearch(String query) {
        String normalized = query.trim().toLowerCase(Locale.ROOT);
        ArrayList<Subject> visible = new ArrayList<>();
        for (Subject subject : allSubjects) {
            if (normalized.isEmpty()
                    || subject.getName().toLowerCase(Locale.ROOT).contains(normalized)
                    || subject.getCode().toLowerCase(Locale.ROOT).contains(normalized)
                    || subject.getTeacher() != null
                    && subject.getTeacher().toLowerCase(Locale.ROOT).contains(normalized)) {
                visible.add(subject);
            }
        }
        adapter.submitList(visible);
        boolean isEmpty = visible.isEmpty();
        emptyState.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        recyclerSubjects.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        addAction.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        if (allSubjects.isEmpty()) {
            EmptyStateHelper.bind(
                    emptyState,
                    R.drawable.ic_course,
                    R.string.aucune_matiere,
                    R.string.dashboard_empty_courses_detail,
                    R.string.add_action_short,
                    this::ouvrirAjoutMatiere
            );
        } else if (isEmpty) {
            EmptyStateHelper.bind(
                    emptyState,
                    R.drawable.ic_course,
                    R.string.subject_search_empty_title,
                    R.string.subject_search_empty_detail,
                    R.string.subject_search_clear,
                    () -> etSubjectSearch.setText("")
            );
        } else {
            EmptyStateHelper.bind(
                    emptyState,
                    R.drawable.ic_course,
                    R.string.aucune_matiere,
                    R.string.subject_search_empty_detail,
                    0,
                    null
            );
        }
    }

    private void ouvrirAjoutMatiere() {
        Intent intent = new Intent(this, AddSubjectActivity.class);
        addSubjectLauncher.launch(intent);
    }
}
