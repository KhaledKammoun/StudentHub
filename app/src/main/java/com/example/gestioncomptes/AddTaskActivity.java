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
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

public class AddTaskActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private EditText etTitre, etDescription, etDate;
    private MaterialAutoCompleteTextView dropdownMatiere, dropdownPriority, dropdownStatus;
    private TextInputLayout fieldTitle, fieldDescription, fieldDate, fieldSubject,
            fieldPriority, fieldStatus;
    private Button btnEnregistrer;
    private ActivityResultLauncher<Intent> addSubjectLauncher;
    private final ArrayList<Integer> subjectIds = new ArrayList<>();
    private int userId;
    private int taskId = -1;
    private int selectedSubjectId = -1;
    private int selectedPriorityPosition = 1;
    private int selectedStatusPosition;
    private String originalStatus = Task.STATUS_TODO;
    private boolean statusSelectionChanged;
    private String dueDate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!SessionManager.requireValidSession(this)) {
            return;
        }
        setContentView(R.layout.activity_add_task);
        WindowInsetsHelper.apply(this);

        userId = SessionManager.getUserId(this);
        taskId = getIntent().getIntExtra("taskId", -1);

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
        fieldDate = findViewById(R.id.fieldDateTache);
        fieldSubject = findViewById(R.id.fieldMatiereTache);
        fieldPriority = findViewById(R.id.fieldPriority);
        fieldStatus = findViewById(R.id.fieldTaskStatus);
        etTitre = fieldTitle.getEditText();
        etDescription = fieldDescription.getEditText();
        etDate = fieldDate.getEditText();
        dropdownMatiere = findViewById(R.id.dropdownMatiereTache);
        dropdownPriority = findViewById(R.id.dropdownPriority);
        dropdownStatus = findViewById(R.id.dropdownTaskStatus);
        configureField(fieldTitle, R.string.form_task_title_required, R.string.hint_titre_tache);
        configureField(fieldDescription, R.string.form_task_description_optional,
                R.string.hint_description_tache);
        configureField(fieldDate, R.string.form_task_due_date_required,
                R.string.hint_date_limite_tache);
        fieldSubject.setHint(R.string.form_task_subject_optional);
        fieldPriority.setHint(R.string.label_priorite_tache);
        fieldStatus.setHint(R.string.label_statut_tache);
        InputStyleHelper.bind(fieldSubject);
        InputStyleHelper.bind(fieldPriority);
        InputStyleHelper.bind(fieldStatus);
        etTitre.setInputType(android.text.InputType.TYPE_CLASS_TEXT
                | android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        etDescription.setInputType(android.text.InputType.TYPE_CLASS_TEXT
                | android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE
                | android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        etDescription.setSingleLine(false);
        etDescription.setGravity(android.view.Gravity.TOP | android.view.Gravity.START);
        etDescription.setMinHeight(getResources().getDimensionPixelSize(R.dimen.input_height_multiline));
        etDate.setInputType(android.text.InputType.TYPE_NULL);
        etDate.setFocusable(false);
        InputStyleHelper.bind(fieldDate);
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
                InputStyleHelper.clearError(fieldTitle);
            }
        });

        TopBarHelper.setup(this, getString(R.string.titre_ajouter_tache));
        if (taskId != -1) {
            TopBarHelper.setTitle(this, getString(R.string.titre_modifier_tache));
            findViewById(R.id.layoutStatusSection).setVisibility(View.VISIBLE);
        }
        etDate.setOnClickListener(v -> choisirDate());
        fieldDate.setEndIconOnClickListener(v -> choisirDate());
        configureDropdowns();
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

    private void configureDropdowns() {
        String[] priorities = getResources().getStringArray(R.array.task_priority_labels);
        ArrayAdapter<String> priorityAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_list_item_1, priorities);
        dropdownPriority.setAdapter(priorityAdapter);
        selectedPriorityPosition = TaskUiUtils.priorityPosition(Task.PRIORITY_MEDIUM);
        dropdownPriority.setText(priorities[selectedPriorityPosition], false);
        dropdownPriority.setOnItemClickListener((parent, view, position, id) ->
                selectedPriorityPosition = position);

        String[] statuses = getResources().getStringArray(R.array.task_editable_status_labels);
        ArrayAdapter<String> statusAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_list_item_1, statuses);
        dropdownStatus.setAdapter(statusAdapter);
        selectedStatusPosition = TaskUiUtils.editableStatusPosition(Task.STATUS_TODO);
        dropdownStatus.setText(statuses[selectedStatusPosition], false);
        dropdownStatus.setOnItemClickListener((parent, view, position, id) -> {
            selectedStatusPosition = position;
            statusSelectionChanged = true;
        });
    }

    private void chargerMatieres(int selectedSubjectId) {
        ArrayList<Subject> subjects = dbHelper.getMatieresParUser(userId);
        ArrayList<String> labels = new ArrayList<>();
        subjectIds.clear();
        labels.add(getString(R.string.task_no_subject_choice));
        subjectIds.add(-1);

        for (Subject subject : subjects) {
            labels.add(getString(
                    R.string.task_subject_google_classroom_code,
                    subject.getName(),
                    subject.getCode()));
            subjectIds.add(subject.getId());
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                labels
        );
        dropdownMatiere.setAdapter(adapter);

        int selectedPosition = 0;
        for (int i = 0; i < subjectIds.size(); i++) {
            if (subjectIds.get(i) == selectedSubjectId) {
                selectedPosition = i;
                break;
            }
        }
        this.selectedSubjectId = subjectIds.get(selectedPosition);
        dropdownMatiere.setText(labels.get(selectedPosition), false);
        dropdownMatiere.setOnItemClickListener((parent, view, position, id) ->
                this.selectedSubjectId = subjectIds.get(position));
    }

    private int getSelectedSubjectId() {
        return selectedSubjectId;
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
        originalStatus = task.getStatus();
        afficherDate(task.getDueDate());
        selectedPriorityPosition = TaskUiUtils.priorityPosition(task.getPriority());
        dropdownPriority.setText(
                getResources().getStringArray(R.array.task_priority_labels)[selectedPriorityPosition],
                false
        );
        if (Task.STATUS_IN_PROGRESS.equals(task.getStatus())) {
            findViewById(R.id.fieldTaskStatus).setVisibility(View.GONE);
        } else {
            selectedStatusPosition = TaskUiUtils.editableStatusPosition(task.getStatus());
            dropdownStatus.setText(
                    getResources().getStringArray(R.array.task_editable_status_labels)
                            [selectedStatusPosition],
                    false
            );
        }
        chargerMatieres(task.getSubjectId());
        return true;
    }

    private void enregistrerTache() {
        String title = etTitre.getText().toString().trim();
        if (!FormValidation.isRequired(title)) {
            InputStyleHelper.showError(fieldTitle, getString(R.string.err_titre_tache));
            etTitre.requestFocus();
            return;
        }
        InputStyleHelper.clearError(fieldTitle);

        int subjectId = getSelectedSubjectId();
        if (!TaskDateUtils.isValidStorageDate(dueDate)) {
            InputStyleHelper.showError(fieldDate, getString(R.string.err_date_limite_tache));
            return;
        }
        InputStyleHelper.clearError(fieldDate);

        String priority = selectedPriorityPosition == 0
                ? Task.PRIORITY_LOW
                : selectedPriorityPosition == 2
                ? Task.PRIORITY_HIGH
                : Task.PRIORITY_MEDIUM;
        String status = taskId == -1
                ? Task.STATUS_TODO
                : Task.STATUS_IN_PROGRESS.equals(originalStatus) && !statusSelectionChanged
                ? Task.STATUS_IN_PROGRESS
                : TaskUiUtils.editableStatusForPosition(selectedStatusPosition);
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

    private void choisirDate() {
        Calendar calendar = TaskDateUtils.toCalendar(dueDate);
        if (calendar == null) {
            calendar = Calendar.getInstance();
        }

        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, year, month, day) -> {
                    dueDate = TaskDateUtils.fromDatePicker(year, month, day);
                    etDate.setText(TaskDateUtils.toDisplayDate(dueDate, Locale.getDefault()));
                    InputStyleHelper.clearError(fieldDate);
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
            etDate.setText("");
        } else {
            etDate.setText(TaskDateUtils.toDisplayDate(dueDate, Locale.getDefault()));
        }
        InputStyleHelper.clearError(fieldDate);
    }

    private void ouvrirAjoutMatiere() {
        Intent intent = new Intent(this, AddSubjectActivity.class);
        addSubjectLauncher.launch(intent);
    }

}
