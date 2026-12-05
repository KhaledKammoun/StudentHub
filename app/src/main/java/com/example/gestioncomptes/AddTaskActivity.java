package com.example.gestioncomptes;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

public class AddTaskActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private EditText etTitre, etDescription;
    private Spinner spinnerMatiere, spinnerPriorite, spinnerStatut;
    private TextView tvDateTache;
    private MaterialCardView cardDateTache, cardMatiereTache;
    private View cardAucuneMatiereTache;
    private Button btnEnregistrer;
    private Button btnSupprimer;
    private final ArrayList<Integer> subjectIds = new ArrayList<>();
    private int userId;
    private int taskId = -1;
    private String dueDate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_task);
        WindowInsetsHelper.apply(this);

        userId = getIntent().getIntExtra("userId", -1);
        taskId = getIntent().getIntExtra("taskId", -1);
        if (userId <= 0) {
            Toast.makeText(this, R.string.err_session_utilisateur, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        dbHelper = new DatabaseHelper(this);
        etTitre = findViewById(R.id.etTitreTache);
        etDescription = findViewById(R.id.etDescriptionTache);
        spinnerMatiere = findViewById(R.id.spinnerMatiereTache);
        spinnerPriorite = findViewById(R.id.spinnerPrioriteTache);
        spinnerStatut = findViewById(R.id.spinnerStatutTache);
        tvDateTache = findViewById(R.id.tvDateTache);
        cardDateTache = findViewById(R.id.cardDateTache);
        cardMatiereTache = findViewById(R.id.cardMatiereTache);
        cardAucuneMatiereTache = findViewById(R.id.cardAucuneMatiereTache);
        btnSupprimer = findViewById(R.id.btnSupprimerTache);
        btnEnregistrer = findViewById(R.id.btnEnregistrerTache);

        TopBarHelper.setup(this, getString(R.string.titre_ajouter_tache));
        if (taskId != -1) {
            TopBarHelper.setTitle(this, getString(R.string.titre_modifier_tache));
        }
        findViewById(R.id.btnAjouterMatiereTache).setOnClickListener(v -> ouvrirAjoutMatiere());
        cardDateTache.setOnClickListener(v -> choisirDate());
        configurerSpinner(spinnerPriorite, R.array.task_priority_labels);
        configurerSpinner(spinnerStatut, R.array.task_status_labels);
        spinnerPriorite.setSelection(1);
        spinnerStatut.setSelection(0);
        chargerMatieres(-1);
        if (taskId != -1 && !chargerTacheExistante()) {
            return;
        }

        btnEnregistrer.setOnClickListener(v -> enregistrerTache());
        btnSupprimer.setOnClickListener(v -> confirmerSuppression());
        findViewById(R.id.tvAnnulerTache).setOnClickListener(v -> finish());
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
        btnEnregistrer.setAlpha(hasSubjects ? 1f : 0.5f);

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

    private void configurerSpinner(Spinner spinner, int optionsResource) {
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this,
                optionsResource,
                android.R.layout.simple_spinner_item
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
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
        spinnerPriorite.setSelection(positionPriorite(task.getPriority()));
        spinnerStatut.setSelection(positionStatut(task.getStatus()));
        chargerMatieres(task.getSubjectId());
        btnSupprimer.setVisibility(View.VISIBLE);
        return true;
    }

    private void enregistrerTache() {
        String title = etTitre.getText().toString().trim();
        if (title.isEmpty()) {
            etTitre.setError(getString(R.string.err_titre_tache));
            etTitre.requestFocus();
            return;
        }

        int subjectId = getSelectedSubjectId();
        if (subjectId <= 0) {
            Toast.makeText(this, R.string.err_matiere_tache, Toast.LENGTH_SHORT).show();
            return;
        }
        if (!TaskDateUtils.isValidStorageDate(dueDate)) {
            cardDateTache.setStrokeColor(getColor(R.color.danger));
            Toast.makeText(this, R.string.err_date_limite_tache, Toast.LENGTH_SHORT).show();
            return;
        }

        String priority = spinnerPriorite.getSelectedItemPosition() == 0
                ? Task.PRIORITY_LOW
                : spinnerPriorite.getSelectedItemPosition() == 2
                ? Task.PRIORITY_HIGH
                : Task.PRIORITY_MEDIUM;
        String status = spinnerStatut.getSelectedItemPosition() == 1
                ? Task.STATUS_IN_PROGRESS
                : spinnerStatut.getSelectedItemPosition() == 2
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
            Toast.makeText(this, R.string.err_tache_enregistrement, Toast.LENGTH_SHORT).show();
            return;
        }

        Toast.makeText(
                this,
                taskId == -1 ? R.string.msg_tache_ajoutee : R.string.msg_tache_modifiee,
                Toast.LENGTH_SHORT
        ).show();
        finish();
    }

    private int positionPriorite(String priority) {
        if (Task.PRIORITY_LOW.equals(priority)) {
            return 0;
        }
        if (Task.PRIORITY_HIGH.equals(priority)) {
            return 2;
        }
        return 1;
    }

    private int positionStatut(String status) {
        if (Task.STATUS_IN_PROGRESS.equals(status)) {
            return 1;
        }
        if (Task.STATUS_COMPLETED.equals(status)) {
            return 2;
        }
        return 0;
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
                    cardDateTache.setStrokeColor(getColor(R.color.outline));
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
        cardDateTache.setStrokeColor(getColor(R.color.outline));
    }

    private void ouvrirAjoutMatiere() {
        android.content.Intent intent = new android.content.Intent(this, AddSubjectActivity.class);
        intent.putExtra("userId", userId);
        startActivity(intent);
    }

    private void confirmerSuppression() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.confirm_supprimer_tache_titre)
                .setMessage(R.string.confirm_supprimer_tache_msg)
                .setNegativeButton(R.string.btn_annuler, null)
                .setPositiveButton(R.string.btn_supprimer, (dialog, which) -> supprimerTache())
                .show();
    }

    private void supprimerTache() {
        if (!dbHelper.supprimerTache(taskId, userId)) {
            Toast.makeText(this, R.string.err_tache_enregistrement, Toast.LENGTH_SHORT).show();
            return;
        }

        Toast.makeText(this, R.string.msg_tache_supprimee, Toast.LENGTH_SHORT).show();
        finish();
    }
}
