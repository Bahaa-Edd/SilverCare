package tn.rnu.isi.silvercare;

import android.app.AlertDialog;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TimePicker;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import tn.rnu.isi.silvercare.db.DatabaseHelper;
import tn.rnu.isi.silvercare.model.Medication;

/**
 * Formulaire d'ajout et de modification d'un médicament avec TimePicker (Atelier 2).
 */
public class AddEditMedicationActivity extends AppCompatActivity {

    private EditText etName;
    private EditText etDose;
    private TimePicker timePicker;
    private DatabaseHelper dbHelper;

    private Medication editingMedication = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_medication);

        Toolbar toolbar = findViewById(R.id.toolbar_add_edit_med);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        etName = findViewById(R.id.et_med_name);
        etDose = findViewById(R.id.et_med_dose);
        timePicker = findViewById(R.id.tp_med_time);
        timePicker.setIs24HourView(true);

        Button btnSave = findViewById(R.id.btn_save_med);
        Button btnCancel = findViewById(R.id.btn_cancel_med);

        dbHelper = new DatabaseHelper(this);

        // Vérifier si on est en mode Modification (objet Serializable reçu via Bundle)
        Bundle bundle = getIntent().getExtras();
        if (bundle != null && bundle.containsKey(MedicationsActivity.EXTRA_MEDICATION)) {
            editingMedication = (Medication) bundle.getSerializable(MedicationsActivity.EXTRA_MEDICATION);
            if (editingMedication != null) {
                setTitle(R.string.title_edit_med);
                toolbar.setTitle(R.string.title_edit_med);
                etName.setText(editingMedication.getName());
                etDose.setText(editingMedication.getDose());
                setTimePickerValue(editingMedication.getHour(), editingMedication.getMinute());
            }
        }

        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveMedication();
            }
        });

        btnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    private void saveMedication() {
        String name = etName.getText().toString().trim();
        String dose = etDose.getText().toString().trim();

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(dose)) {
            new AlertDialog.Builder(this)
                    .setTitle(R.string.error_title)
                    .setIcon(android.R.drawable.ic_dialog_alert)
                    .setMessage(R.string.error_empty_med)
                    .setPositiveButton(R.string.btn_ok, null)
                    .show();
            return;
        }

        int hour = getTimePickerHour();
        int minute = getTimePickerMinute();

        if (editingMedication == null) {
            // Mode Ajout
            Medication newMed = new Medication(name, dose, hour, minute);
            long id = dbHelper.insertMedication(newMed);
            newMed.setId(id);
            AlarmHelper.scheduleAlarm(this, newMed);
            Toast.makeText(this,
                    "Rappel ajouté pour " + newMed.getFormattedTime(),
                    Toast.LENGTH_SHORT).show();
        } else {
            // Mode Modification : met à jour SQLite puis remplace l'alarme existante
            editingMedication.setName(name);
            editingMedication.setDose(dose);
            editingMedication.setHour(hour);
            editingMedication.setMinute(minute);
            dbHelper.updateMedication(editingMedication);
            AlarmHelper.scheduleAlarm(this, editingMedication);
            Toast.makeText(this,
                    "Rappel mis à jour pour " + editingMedication.getFormattedTime(),
                    Toast.LENGTH_SHORT).show();
        }

        setResult(RESULT_OK);
        finish();
    }

    @SuppressWarnings("deprecation")
    private int getTimePickerHour() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            return timePicker.getHour();
        }
        return timePicker.getCurrentHour();
    }

    @SuppressWarnings("deprecation")
    private int getTimePickerMinute() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            return timePicker.getMinute();
        }
        return timePicker.getCurrentMinute();
    }

    @SuppressWarnings("deprecation")
    private void setTimePickerValue(int hour, int minute) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            timePicker.setHour(hour);
            timePicker.setMinute(minute);
        } else {
            timePicker.setCurrentHour(hour);
            timePicker.setCurrentMinute(minute);
        }
    }
}
