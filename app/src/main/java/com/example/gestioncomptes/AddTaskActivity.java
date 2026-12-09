package com.example.gestioncomptes;

import androidx.appcompat.app.AppCompatActivity;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.card.MaterialCardView;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

public class AddTaskActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private EditText etTitre, etDescription;
    private Spinner spinnerMatiere;
    private MaterialButtonToggleGroup groupPriority, groupTaskStatus;
    private TextView tvDateTache, tvErrDateTache, tvErrMatiereTache;
    private TextInputLayout fieldTitle, fieldDescription;
    private MaterialCardView cardDateTache, cardMatiereTache;
    private View cardAucuneMatiereTache;
    private Button btnEnregistrer;
    private ActivityResultLauncher<Intent> addSubjectLauncher;
    private final ArrayList<Integer> subjectIds = new ArrayList<>();
    private int userId;
    private int taskId = -1;
    private String dueDate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_task);
        WindowInsetsHelper.apply(this);

        userId = SessionManager.getUserId(this);
        taskId = getIntent().getIntExtra("taskId", -1);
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
                        () -> chargerMatieres(getSelectedSubjectId())
                )
        );
        fieldTitle = findViewById(R.id.fieldTitreTache);
        fieldDescription = findViewById(R.id.fieldDescriptionTache);
        etTitre = fieldTitle.getEditText();
        etDescription = fieldDescription.getEditText();
        spinnerMatiere = findViewById(R.id.spinnerMatiereTache);
        groupPriority = findViewById(R.id.groupPriority);
        groupTaskStatus = findViewById(R.id.groupTaskStatus);
        tvDateTache = findViewById(R.id.tvDateTache);
        tvErrDateTache = findViewById(R.id.tvErrDateTache);
        tvErrMatiereTache = findViewById(R.id.tvErrMatiereTache);
        cardDateTache = findViewById(R.id.cardDateTache);
        cardMatiereTache = findViewById(R.id.cardMatiereTache);
        cardAucuneMatiereTache = findViewById(R.id.cardAucuneMatiereTache);
        configureField(fieldTitle, R.string.label_titre_tache, R.string.hint_titre_tache);
        configureField(fieldDescription, R.string.label_description_tache, R.string.hint_description_tache);
        etTitre.setInputType(android.text.InputType.TYPE_CLASS_TEXT
                | android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        etDescription.setInputType(android.text.InputType.TYPE_CLASS_TEXT
                | android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE
                | android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        etDescription.setSingleLine(false);
        etDescription.setGravity(android.view.Gravity.TOP | android.view.Gravity.START);
        etDescription.setMinHeight(getResources().getDimensionPixelSize(R.dimen.input_height_multiline));
        InputStyleHelper.bind(cardDateTache, cardDateTache, tvErrDateTache);
        InputStyleHelper.bind(cardMatiereTache, spinnerMatiere, tvErrMatiereTache);
        btnEnregistrer = findViewById(R.id.btnEnregistrerTache);

        etTitre.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (s.length() > 0) {
                    InputStyleHelper.clearError(fieldTitle);
                }
            }
        });

        TopBarHelper.setup(this, getString(R.string.titre_ajouter_tache));
        if (taskId != -1) {
            TopBarHelper.setTitle(this, getString(R.string.titre_modifier_tache));
        }
        EmptyStateHelper.bind(
                cardAucuneMatiereTache,
                R.drawable.ic_course,
                R.string.aucune_matiere,
                R.string.aucune_matiere_pour_tache,
                R.string.btn_ajouter_matiere_tache,
                this::ouvrirAjoutMatiere
        );
        cardDateTache.setOnClickListener(v -> choisirDate());
        groupPriority.check(R.id.btnPriorityMedium);
        groupTaskStatus.check(R.id.btnStatusTodo);
        spinnerMatiere.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                tvErrMatiereTache.setVisibility(View.GONE);
                cardMatiereTache.setStrokeWidth(0);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
        chargerMatieres(-1);
        if (taskId != -1 && !chargerTacheExistante()) {
            return;
        }

        btnEnregistrer.setOnClickListener(v -> enregistrerTache());
        findViewById(R.id.tvAnnulerTache).setOnClickListener(v -> finish());
    }

    private void configureField(TextInputLayout field, int label, int hint) {
        field.setHint(label);
        field.setPlaceholderText(getString(hint));
        field.getEditText().setHint(null);
        InputStyleHelper.bind(field);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (dbHelper != null) {
            chargerMatieres(getSelectedSubjectId());
        }
    }

    private void chargerMatieres(int selectedSubjectId) {
        ArrayList<Subject> subjects = dbHelper.getMatieresParUser(userId);
        ArrayList<String> labels = new ArrayList<>();
        subjectIds.clear();

        for (Subject subject : subjects) {
            labels.add(subject.getName() + " (" + subject.getCode() + ")");
            subjectIds.add(subject.getId());
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                labels
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerMatiere.setAdapter(adapter);

        boolean hasSubjects = !subjects.isEmpty();
        cardMatiereTache.setVisibility(hasSubjects ? View.VISIBLE : View.GONE);
        cardAucuneMatiereTache.setVisibility(hasSubjects ? View.GONE : View.VISIBLE);
        btnEnregistrer.setEnabled(hasSubjects);
        if (!hasSubjects) {
            tvErrMatiereTache.setVisibility(View.GONE);
            cardMatiereTache.setStrokeWidth(0);
        }

        for (int i = 0; i < subjectIds.size(); i++) {
            if (subjectIds.get(i) == selectedSubjectId) {
                spinnerMatiere.setSelection(i);
                break;
            }
        }
    }

    private int getSelectedSubjectId() {
        int position = spinnerMatiere.getSelectedItemPosition();
        return position >= 0 && position < subjectIds.size() ? subjectIds.get(position) : -1;
    }

    private boolean chargerTacheExistante() {
        Task task = dbHelper.getTacheParId(taskId, userId);
        if (task == null) {
            Toast.makeText(this, R.string.err_tache_introuvable, Toast.LENGTH_SHORT).show();
            finish();
            return false;
        }

        etTitre.setText(task.getTitle());
        etDescription.setText(task.getDescription());
        afficherDate(task.getDueDate());
        groupPriority.check(idPriorite(task.getPriority()));
        groupTaskStatus.check(idStatut(task.getStatus()));
        chargerMatieres(task.getSubjectId());
        return true;
    }

    private void enregistrerTache() {
        String title = etTitre.getText().toString().trim();
        if (title.isEmpty()) {
            InputStyleHelper.showError(fieldTitle, getString(R.string.err_titre_tache));
            etTitre.requestFocus();
            return;
        }
        InputStyleHelper.clearError(fieldTitle);

        int subjectId = getSelectedSubjectId();
        if (subjectId <= 0) {
            tvErrMatiereTache.setText(R.string.err_matiere_tache);
            tvErrMatiereTache.setVisibility(View.VISIBLE);
            cardMatiereTache.setStrokeWidth(getResources().getDimensionPixelSize(R.dimen.input_focus_stroke_width));
            cardMatiereTache.setStrokeColor(getColor(R.color.danger));
            spinnerMatiere.requestFocus();
            return;
        }
        if (!TaskDateUtils.isValidStorageDate(dueDate)) {
            tvErrDateTache.setText(R.string.err_date_limite_tache);
            tvErrDateTache.setVisibility(View.VISIBLE);
            cardDateTache.setStrokeWidth(getResources().getDimensionPixelSize(R.dimen.input_focus_stroke_width));
            cardDateTache.setStrokeColor(getColor(R.color.danger));
            return;
        }

        int selectedPriority = groupPriority.getCheckedButtonId();
        String priority = selectedPriority == R.id.btnPriorityLow
                ? Task.PRIORITY_LOW
                : selectedPriority == R.id.btnPriorityHigh
                ? Task.PRIORITY_HIGH
                : Task.PRIORITY_MEDIUM;
        int selectedStatus = groupTaskStatus.getCheckedButtonId();
        String status = selectedStatus == R.id.btnStatusInProgress
                ? Task.STATUS_IN_PROGRESS
                : selectedStatus == R.id.btnStatusCompleted
                ? Task.STATUS_COMPLETED
                : Task.STATUS_TODO;
        Task task = new Task(
                taskId,
                title,
                etDescription.getText().toString().trim(),
                dueDate,
                priority,
                status,
                subjectId,
                userId
        );

        boolean success = taskId == -1
                ? dbHelper.insererTache(task)
                : dbHelper.modifierTache(task);
        if (!success) {
            FeedbackHelper.show(this, getString(R.string.err_tache_enregistrement));
            return;
        }

        Intent result = new Intent().putExtra(
                FeedbackHelper.EXTRA_MESSAGE,
                getString(taskId == -1 ? R.string.msg_tache_ajoutee : R.string.msg_tache_modifiee)
        );
        setResult(RESULT_OK, result);
        finish();
    }

    private int idPriorite(String priority) {
        switch (TaskUiUtils.priorityPosition(priority)) {
            case 0:
                return R.id.btnPriorityLow;
            case 2:
                return R.id.btnPriorityHigh;
            default:
                return R.id.btnPriorityMedium;
        }
    }

    private int idStatut(String status) {
        switch (TaskUiUtils.statusPosition(status)) {
            case 1:
                return R.id.btnStatusInProgress;
            case 2:
                return R.id.btnStatusCompleted;
            default:
                return R.id.btnStatusTodo;
        }
    }

    private void choisirDate() {
        Calendar calendar = TaskDateUtils.toCalendar(dueDate);
        if (calendar == null) {
            calendar = Calendar.getInstance();
        }

        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, year, month, day) -> {
                    dueDate = TaskDateUtils.fromDatePicker(year, month, day);
                    tvDateTache.setText(TaskDateUtils.toDisplayDate(dueDate, Locale.getDefault()));
                    tvDateTache.setTextColor(getColor(R.color.text_primary));
                    tvErrDateTache.setVisibility(View.GONE);
                    cardDateTache.setStrokeWidth(0);
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );
        dialog.setTitle(R.string.title_date_picker_tache);
        dialog.show();
    }

    private void afficherDate(String value) {
        dueDate = TaskDateUtils.isValidStorageDate(value) ? value : null;
        if (dueDate == null) {
            tvDateTache.setText(R.string.hint_date_limite_tache);
            tvDateTache.setTextColor(getColor(R.color.text_secondary));
        } else {
            tvDateTache.setText(TaskDateUtils.toDisplayDate(dueDate, Locale.getDefault()));
            tvDateTache.setTextColor(getColor(R.color.text_primary));
        }
        tvErrDateTache.setVisibility(View.GONE);
        cardDateTache.setStrokeWidth(0);
    }

    private void ouvrirAjoutMatiere() {
        Intent intent = new Intent(this, AddSubjectActivity.class);
        addSubjectLauncher.launch(intent);
    }

}
