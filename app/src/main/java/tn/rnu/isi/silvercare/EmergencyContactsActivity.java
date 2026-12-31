package tn.rnu.isi.silvercare;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import java.util.ArrayList;
import java.util.List;

import tn.rnu.isi.silvercare.db.DatabaseHelper;
import tn.rnu.isi.silvercare.model.EmergencyContact;

/**
 * Fonctionnalité : Contacts d'urgence.
 * Permet d'enregistrer des numéros (Famille / Médecin), les supprimer avec confirmation,
 * et ouvrir le numéroteur téléphonique via un grand bouton APPELER (Intent.ACTION_DIAL).
 */
public class EmergencyContactsActivity extends AppCompatActivity {

    private EditText etName;
    private EditText etPhone;
    private RadioGroup rgType;
    private RadioButton rbFamily;
    private Button btnSave;
    private ListView lvContacts;
    private TextView tvEmpty;

    private DatabaseHelper dbHelper;
    private List<EmergencyContact> contactList;
    private ContactAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_emergency_contacts);

        // Barre d'outils avec flèche de retour (Atelier 2-3)
        Toolbar toolbar = findViewById(R.id.toolbar_contacts);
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

        // Récupération des composants graphiques
        etName = findViewById(R.id.et_contact_name);
        etPhone = findViewById(R.id.et_contact_phone);
        rgType = findViewById(R.id.rg_contact_type);
        rbFamily = findViewById(R.id.rb_family);
        btnSave = findViewById(R.id.btn_save_contact);
        lvContacts = findViewById(R.id.lv_contacts);
        tvEmpty = findViewById(R.id.tv_contacts_empty);

        dbHelper = new DatabaseHelper(this);
        contactList = new ArrayList<>();
        adapter = new ContactAdapter(contactList);
        lvContacts.setAdapter(adapter);

        // Bouton d'enregistrement
        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveContact();
            }
        });

        loadContacts();
    }

    private void saveContact() {
        String name = etName.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();

        // Contrôle de saisie avec AlertDialog (Atelier 2-1 & Atelier 3)
        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(phone)) {
            new AlertDialog.Builder(this)
                    .setTitle(R.string.error_title)
                    .setIcon(android.R.drawable.ic_dialog_alert)
                    .setMessage(R.string.error_empty_contact)
                    .setPositiveButton(R.string.btn_ok, null)
                    .show();
            return;
        }

        String type = (rgType.getCheckedRadioButtonId() == R.id.rb_doctor)
                ? getString(R.string.type_doctor)
                : getString(R.string.type_family);

        EmergencyContact contact = new EmergencyContact(name, phone, type);
        dbHelper.insertContact(contact);

        // Réinitialisation du formulaire
        etName.setText("");
        etPhone.setText("");
        rbFamily.setChecked(true);

        Toast.makeText(this, R.string.toast_contact_saved, Toast.LENGTH_SHORT).show();
        loadContacts();
    }

    private void loadContacts() {
        contactList.clear();
        contactList.addAll(dbHelper.getAllContacts());
        adapter.notifyDataSetChanged();

        if (contactList.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
            lvContacts.setVisibility(View.GONE);
        } else {
            tvEmpty.setVisibility(View.GONE);
            lvContacts.setVisibility(View.VISIBLE);
        }
    }

    private void confirmDelete(final EmergencyContact contact) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.confirm_delete_title)
                .setIcon(android.R.drawable.ic_dialog_alert)
                .setMessage("Voulez-vous vraiment supprimer \"" + contact.getName() + "\" ?")
                .setPositiveButton(R.string.btn_yes, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dbHelper.deleteContact(contact.getId());
                        Toast.makeText(EmergencyContactsActivity.this,
                                R.string.toast_contact_deleted, Toast.LENGTH_SHORT).show();
                        loadContacts();
                    }
                })
                .setNegativeButton(R.string.btn_no, null)
                .show();
    }

    private void openDialer(String phone) {
        // Intent implicite ACTION_DIAL : ouvre le numéroteur sans demander la permission CALL_PHONE
        Intent dialIntent = new Intent(Intent.ACTION_DIAL);
        dialIntent.setData(Uri.parse("tel:" + phone));
        if (dialIntent.resolveActivity(getPackageManager()) != null) {
            startActivity(dialIntent);
        } else {
            Toast.makeText(this, R.string.toast_no_dialer, Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Adaptateur personnalisé simple pour afficher chaque contact dans la ListView
     * avec un grand bouton APPELER et un bouton Supprimer.
     */
    private class ContactAdapter extends ArrayAdapter<EmergencyContact> {

        ContactAdapter(List<EmergencyContact> contacts) {
            super(EmergencyContactsActivity.this, R.layout.item_emergency_contact, contacts);
        }

        @NonNull
        @Override
        public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(getContext())
                        .inflate(R.layout.item_emergency_contact, parent, false);
            }

            final EmergencyContact contact = getItem(position);
            if (contact == null) {
                return convertView;
            }

            TextView tvName = convertView.findViewById(R.id.tv_item_name);
            TextView tvType = convertView.findViewById(R.id.tv_item_type);
            TextView tvPhone = convertView.findViewById(R.id.tv_item_phone);
            Button btnCall = convertView.findViewById(R.id.btn_item_call);
            Button btnDelete = convertView.findViewById(R.id.btn_item_delete);

            tvName.setText(contact.getName());
            tvType.setText(contact.getType());
            tvPhone.setText(contact.getPhone());

            btnCall.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    openDialer(contact.getPhone());
                }
            });

            btnDelete.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    confirmDelete(contact);
                }
            });

            return convertView;
        }
    }
}
