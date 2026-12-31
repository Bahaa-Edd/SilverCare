# SilverCare — Notes de projet

- **Module :** Développement Mobile Android (ADM) — 3ᵉ année Licence ISI
- **Package :** `tn.rnu.isi.silvercare`
- **Langage :** Java (`androidx.appcompat:appcompat:1.8.0`)
- **SDK :** `minSdk 24` | `targetSdk 27` | `compileSdk 37`
- **Build :** Gradle 9.6.0 / AGP 9.5.3

## Structure du projet
- `app/src/main/java/tn/rnu/isi/silvercare/`
  - `MainActivity.java` — Accueil (3 grands boutons actifs)
  - `EmergencyContactsActivity.java` — Contacts d'urgence (`ACTION_DIAL`)
  - `MedicationsActivity.java` — Liste des rappels de médicaments
  - `AddEditMedicationActivity.java` — Ajout / modification (`TimePicker`)
  - `AlarmHelper.java` — Programmation, mise à jour et annulation des alarmes
  - `MedicationReceiver.java` — `BroadcastReceiver` + `NotificationChannel` (API 26+)
  - `HealthJournalActivity.java` — Journal de santé (`DatePicker` + historique)
  - `db/DatabaseHelper.java` — SQLite (`silvercare.db`, version 3)
  - `model/` — `EmergencyContact.java`, `Medication.java`, `HealthEntry.java`
- `conception/` — 7 diagrammes PlantUML en français (1 cas d'utilisation, 3 séquences, 3 activités)
- `RAPPORT.md` — Rapport du projet en français avec emplacements pour les captures d'écran

## Base de données SQLite (`silvercare.db` — v3)
- `contacts` (`id`, `name`, `phone`, `type`)
- `medications` (`id`, `name`, `dose`, `hour`, `minute`)
- `health_entries` (`id`, `date_iso`, `systolic`, `diastolic`, `blood_sugar`)
- Les migrations `onUpgrade` (v1→v2→v3) ajoutent les nouvelles tables sans supprimer les données existantes.

## Correspondance TP1 à TP5
- **TP1 :** `AppCompatActivity`, `onCreate`, `LinearLayout`, `strings.xml`, `colors.xml`, `findViewById`, `setOnClickListener`, `Toast`.
- **TP2 :** `TextView`, `EditText`, `RadioGroup`, `Button`, `ListView`, `TimePicker`, `DatePicker`, `AlertDialog`, `Toolbar`.
- **TP3 :** Validation des formulaires (`AlertDialog` d'erreur et confirmation `OUI`/`NON`).
- **TP4 :** `Intent` explicite, `Intent` implicite (`ACTION_DIAL`), `Serializable`, `Bundle`, `startActivityForResult`.
- **TP5 :** `BroadcastReceiver` (`MedicationReceiver`) déclaré dans `AndroidManifest.xml`.
- **Hors TP (API natives simples) :** `SQLiteOpenHelper`, `AlarmManager`, `PendingIntent`, `NotificationChannel`.

## État des tests (Genymotion Android 8.1 / API 27)
- [x] **Contacts d'urgence** : testé et confirmé par l'utilisateur.
- [ ] **Rappels de médicaments** : à tester sur Genymotion (incluant notification application fermée).
- [ ] **Journal de santé** : à tester sur Genymotion.
