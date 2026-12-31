package tn.rnu.isi.silvercare;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

/**
 * Écran d'accueil de SilverCare avec 3 grands boutons lisibles pour les personnes âgées.
 */
public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Toolbar toolbar = findViewById(R.id.toolbar_main);
        setSupportActionBar(toolbar);

        Button btnMedications = findViewById(R.id.btn_medications);
        Button btnContacts = findViewById(R.id.btn_contacts);
        Button btnJournal = findViewById(R.id.btn_journal);

        // Navigation explicite vers l'activité Contacts d'urgence (Atelier 4)
        btnContacts.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, EmergencyContactsActivity.class);
                startActivity(intent);
            }
        });

        // Navigation explicite vers l'activité Médicaments (Atelier 4)
        btnMedications.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, MedicationsActivity.class);
                startActivity(intent);
            }
        });

        // Navigation explicite vers l'activité Journal de santé (Atelier 4)
        btnJournal.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, HealthJournalActivity.class);
                startActivity(intent);
            }
        });
    }
}
