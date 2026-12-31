package tn.rnu.isi.silvercare;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import tn.rnu.isi.silvercare.db.DatabaseHelper;
import tn.rnu.isi.silvercare.model.HealthEntry;

/**
 * Fonctionnalité : Journal de santé.
 * Permet d'enregistrer la tension artérielle (systolique / diastolique en mmHg)
 * et/ou la glycémie (en mg/dL) avec la date choisie via un DatePicker (Atelier 2),
 * puis de consulter l'historique (du plus récent au plus ancien).
 * Aucun avis médical ni diagnostic n'est fourni.
 */
public class HealthJournalActivity extends AppCompatActivity {

    private EditText etSystolic;
    private EditText etDiastolic;
    private EditText etBloodSugar;
    private DatePicker datePicker;
    private ListView lvHistory;
    private TextView tvEmpty;

    private DatabaseHelper dbHelper;
    private List<HealthEntry> entryList;
    private HealthEntryAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_health_journal);

        Toolbar toolbar = findViewById(R.id.toolbar_journal);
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

        etSystolic = findViewById(R.id.et_systolic);
        etDiastolic = findViewById(R.id.et_diastolic);
        etBloodSugar = findViewById(R.id.et_blood_sugar);
        datePicker = findViewById(R.id.dp_health_date);
        lvHistory = findViewById(R.id.lv_health_history);
        tvEmpty = findViewById(R.id.tv_journal_empty);

        Button btnSave = findViewById(R.id.btn_save_entry);

        dbHelper = new DatabaseHelper(this);
        entryList = new ArrayList<>();
        adapter = new HealthEntryAdapter(entryList);
        lvHistory.setAdapter(adapter);

        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveEntry();
            }
        });

        loadEntries();
    }

    private void saveEntry() {
        String sysText = etSystolic.getText().toString().trim();
        String diaText = etDiastolic.getText().toString().trim();
        String sugText = etBloodSugar.getText().toString().trim();

        // Vérifier qu'au moins une mesure est saisie
        if (TextUtils.isEmpty(sysText) && TextUtils.isEmpty(diaText) && TextUtils.isEmpty(sugText)) {
            showErrorDialog(getString(R.string.error_empty_journal));
            return;
        }

        // Si l'une des deux valeurs de tension est saisie, les deux sont nécessaires
        if (TextUtils.isEmpty(sysText) != TextUtils.isEmpty(diaText)) {
            showErrorDialog(getString(R.string.error_incomplete_bp));
            return;
        }

        Integer systolic = null;
        Integer diastolic = null;
        Integer bloodSugar = null;

        try {
            if (!TextUtils.isEmpty(sysText)) {
                systolic = Integer.parseInt(sysText);
                diastolic = Integer.parseInt(diaText);
                if (systolic <= 0 || diastolic <= 0 || systolic > 300 || diastolic > 200 || systolic <= diastolic) {
                    showErrorDialog(getString(R.string.error_invalid_bp));
                    return;
                }
            }

            if (!TextUtils.isEmpty(sugText)) {
                bloodSugar = Integer.parseInt(sugText);
                if (bloodSugar <= 0 || bloodSugar > 1000) {
                    showErrorDialog(getString(R.string.error_invalid_sugar));
                    return;
                }
            }
        } catch (NumberFormatException e) {
            showErrorDialog(getString(R.string.error_invalid_number));
            return;
        }

        // Récupérer la date du DatePicker au format ISO (YYYY-MM-DD) pour le tri SQL
        int year = datePicker.getYear();
        int month = datePicker.getMonth() + 1; // Janvier = 0 dans DatePicker
        int day = datePicker.getDayOfMonth();
        String dateIso = String.format(Locale.getDefault(), "%04d-%02d-%02d", year, month, day);

        HealthEntry entry = new HealthEntry(dateIso, systolic, diastolic, bloodSugar);
        dbHelper.insertHealthEntry(entry);

        etSystolic.setText("");
        etDiastolic.setText("");
        etBloodSugar.setText("");

        Toast.makeText(this, R.string.toast_entry_saved, Toast.LENGTH_SHORT).show();
        loadEntries();
    }

    private void showErrorDialog(String message) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.error_title)
                .setIcon(android.R.drawable.ic_dialog_alert)
                .setMessage(message)
                .setPositiveButton(R.string.btn_ok, null)
                .show();
    }

    private void loadEntries() {
        entryList.clear();
        entryList.addAll(dbHelper.getAllHealthEntries());
        adapter.notifyDataSetChanged();

        if (entryList.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
            lvHistory.setVisibility(View.GONE);
        } else {
            tvEmpty.setVisibility(View.GONE);
            lvHistory.setVisibility(View.VISIBLE);
        }
    }

    private class HealthEntryAdapter extends ArrayAdapter<HealthEntry> {

        HealthEntryAdapter(List<HealthEntry> entries) {
            super(HealthJournalActivity.this, R.layout.item_health_entry, entries);
        }

        @NonNull
        @Override
        public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(getContext())
                        .inflate(R.layout.item_health_entry, parent, false);
            }

            HealthEntry entry = getItem(position);
            if (entry == null) {
                return convertView;
            }

            TextView tvDate = convertView.findViewById(R.id.tv_entry_date);
            TextView tvBp = convertView.findViewById(R.id.tv_entry_bp);
            TextView tvSugar = convertView.findViewById(R.id.tv_entry_sugar);

            tvDate.setText(entry.getDisplayDate());

            if (entry.getSystolic() != null && entry.getDiastolic() != null) {
                tvBp.setVisibility(View.VISIBLE);
                tvBp.setText("Tension : " + entry.getSystolic() + " / " + entry.getDiastolic() + " mmHg");
            } else {
                tvBp.setVisibility(View.GONE);
            }

            if (entry.getBloodSugar() != null) {
                tvSugar.setVisibility(View.VISIBLE);
                tvSugar.setText("Glycémie : " + entry.getBloodSugar() + " mg/dL");
            } else {
                tvSugar.setVisibility(View.GONE);
            }

            return convertView;
        }
    }
}
