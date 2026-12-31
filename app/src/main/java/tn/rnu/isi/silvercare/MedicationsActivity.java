package tn.rnu.isi.silvercare;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import java.util.ArrayList;
import java.util.List;

import tn.rnu.isi.silvercare.db.DatabaseHelper;
import tn.rnu.isi.silvercare.model.Medication;

/**
 * Écran de gestion des rappels de médicaments (liste, ajout, modification, suppression).
 */
public class MedicationsActivity extends AppCompatActivity {

    private static final int REQUEST_ADD_EDIT_MED = 100;
    public static final String EXTRA_MEDICATION = "extra_medication";

    private ListView lvMedications;
    private TextView tvEmpty;

    private DatabaseHelper dbHelper;
    private List<Medication> medicationList;
    private MedicationAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_medications);

        Toolbar toolbar = findViewById(R.id.toolbar_medications);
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

        Button btnAdd = findViewById(R.id.btn_add_medication);
        lvMedications = findViewById(R.id.lv_medications);
        tvEmpty = findViewById(R.id.tv_medications_empty);

        dbHelper = new DatabaseHelper(this);
        medicationList = new ArrayList<>();
        adapter = new MedicationAdapter(medicationList);
        lvMedications.setAdapter(adapter);

        // Ouvrir le formulaire en mode Ajout (startActivityForResult - Atelier 4)
        btnAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MedicationsActivity.this, AddEditMedicationActivity.class);
                startActivityForResult(intent, REQUEST_ADD_EDIT_MED);
            }
        });

        loadMedications();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_ADD_EDIT_MED && resultCode == RESULT_OK) {
            loadMedications();
        }
    }

    private void loadMedications() {
        medicationList.clear();
        medicationList.addAll(dbHelper.getAllMedications());
        adapter.notifyDataSetChanged();

        if (medicationList.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
            lvMedications.setVisibility(View.GONE);
        } else {
            tvEmpty.setVisibility(View.GONE);
            lvMedications.setVisibility(View.VISIBLE);
        }
    }

    private void openEditForm(Medication med) {
        Intent intent = new Intent(this, AddEditMedicationActivity.class);
        Bundle bundle = new Bundle();
        bundle.putSerializable(EXTRA_MEDICATION, med);
        intent.putExtras(bundle);
        startActivityForResult(intent, REQUEST_ADD_EDIT_MED);
    }

    private void confirmDelete(final Medication med) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.confirm_delete_med_title)
                .setIcon(android.R.drawable.ic_dialog_alert)
                .setMessage("Voulez-vous vraiment supprimer \"" + med.getName() + "\" ?")
                .setPositiveButton(R.string.btn_yes, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        // Annuler d'abord l'alarme associée
                        AlarmHelper.cancelAlarm(MedicationsActivity.this, med.getId());
                        dbHelper.deleteMedication(med.getId());
                        Toast.makeText(MedicationsActivity.this,
                                R.string.toast_med_deleted, Toast.LENGTH_SHORT).show();
                        loadMedications();
                    }
                })
                .setNegativeButton(R.string.btn_no, null)
                .show();
    }

    private class MedicationAdapter extends ArrayAdapter<Medication> {

        MedicationAdapter(List<Medication> meds) {
            super(MedicationsActivity.this, R.layout.item_medication, meds);
        }

        @NonNull
        @Override
        public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(getContext())
                        .inflate(R.layout.item_medication, parent, false);
            }

            final Medication med = getItem(position);
            if (med == null) {
                return convertView;
            }

            TextView tvName = convertView.findViewById(R.id.tv_med_item_name);
            TextView tvTime = convertView.findViewById(R.id.tv_med_item_time);
            TextView tvDose = convertView.findViewById(R.id.tv_med_item_dose);
            Button btnEdit = convertView.findViewById(R.id.btn_med_item_edit);
            Button btnDelete = convertView.findViewById(R.id.btn_med_item_delete);

            tvName.setText(med.getName());
            tvTime.setText(med.getFormattedTime());
            tvDose.setText("Dose : " + med.getDose());

            btnEdit.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    openEditForm(med);
                }
            });

            btnDelete.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    confirmDelete(med);
                }
            });

            return convertView;
        }
    }
}
