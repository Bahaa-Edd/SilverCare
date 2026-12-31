package tn.rnu.isi.silvercare.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

import tn.rnu.isi.silvercare.model.EmergencyContact;
import tn.rnu.isi.silvercare.model.HealthEntry;
import tn.rnu.isi.silvercare.model.Medication;

/**
 * Classe d'accès à la base de données locale SQLite (intégrée au SDK Android).
 * Note : SQLiteOpenHelper n'était pas dans les PDF TP1-TP5, mais a été choisi
 * comme solution la plus simple et sans bibliothèque externe pour stocker les données.
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "silvercare.db";
    private static final int DATABASE_VERSION = 3;

    // Table des contacts d'urgence
    public static final String TABLE_CONTACTS = "contacts";
    public static final String COL_CONTACT_ID = "id";
    public static final String COL_CONTACT_NAME = "name";
    public static final String COL_CONTACT_PHONE = "phone";
    public static final String COL_CONTACT_TYPE = "type";

    private static final String CREATE_TABLE_CONTACTS =
            "CREATE TABLE " + TABLE_CONTACTS + " ("
                    + COL_CONTACT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + COL_CONTACT_NAME + " TEXT NOT NULL, "
                    + COL_CONTACT_PHONE + " TEXT NOT NULL, "
                    + COL_CONTACT_TYPE + " TEXT NOT NULL"
                    + ");";

    // Table des médicaments
    public static final String TABLE_MEDICATIONS = "medications";
    public static final String COL_MED_ID = "id";
    public static final String COL_MED_NAME = "name";
    public static final String COL_MED_DOSE = "dose";
    public static final String COL_MED_HOUR = "hour";
    public static final String COL_MED_MINUTE = "minute";

    private static final String CREATE_TABLE_MEDICATIONS =
            "CREATE TABLE IF NOT EXISTS " + TABLE_MEDICATIONS + " ("
                    + COL_MED_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + COL_MED_NAME + " TEXT NOT NULL, "
                    + COL_MED_DOSE + " TEXT NOT NULL, "
                    + COL_MED_HOUR + " INTEGER NOT NULL, "
                    + COL_MED_MINUTE + " INTEGER NOT NULL"
                    + ");";

    // Table du journal de santé
    public static final String TABLE_HEALTH = "health_entries";
    public static final String COL_HEALTH_ID = "id";
    public static final String COL_HEALTH_DATE = "date_iso";
    public static final String COL_HEALTH_SYSTOLIC = "systolic";
    public static final String COL_HEALTH_DIASTOLIC = "diastolic";
    public static final String COL_HEALTH_SUGAR = "blood_sugar";

    private static final String CREATE_TABLE_HEALTH =
            "CREATE TABLE IF NOT EXISTS " + TABLE_HEALTH + " ("
                    + COL_HEALTH_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + COL_HEALTH_DATE + " TEXT NOT NULL, "
                    + COL_HEALTH_SYSTOLIC + " INTEGER, "
                    + COL_HEALTH_DIASTOLIC + " INTEGER, "
                    + COL_HEALTH_SUGAR + " INTEGER"
                    + ");";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_CONTACTS);
        db.execSQL(CREATE_TABLE_MEDICATIONS);
        db.execSQL(CREATE_TABLE_HEALTH);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // On conserve toutes les données existantes lors des mises à jour du schéma
        if (oldVersion < 2) {
            db.execSQL(CREATE_TABLE_MEDICATIONS);
        }
        if (oldVersion < 3) {
            db.execSQL(CREATE_TABLE_HEALTH);
        }
    }

    // Ajouter un contact dans SQLite
    public long insertContact(EmergencyContact contact) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_CONTACT_NAME, contact.getName());
        values.put(COL_CONTACT_PHONE, contact.getPhone());
        values.put(COL_CONTACT_TYPE, contact.getType());
        long id = db.insert(TABLE_CONTACTS, null, values);
        db.close();
        return id;
    }

    // Récupérer tous les contacts d'urgence
    public List<EmergencyContact> getAllContacts() {
        List<EmergencyContact> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(
                TABLE_CONTACTS,
                null,
                null,
                null,
                null,
                null,
                COL_CONTACT_ID + " DESC"
        );

        if (cursor != null && cursor.moveToFirst()) {
            do {
                long id = cursor.getLong(cursor.getColumnIndexOrThrow(COL_CONTACT_ID));
                String name = cursor.getString(cursor.getColumnIndexOrThrow(COL_CONTACT_NAME));
                String phone = cursor.getString(cursor.getColumnIndexOrThrow(COL_CONTACT_PHONE));
                String type = cursor.getString(cursor.getColumnIndexOrThrow(COL_CONTACT_TYPE));
                list.add(new EmergencyContact(id, name, phone, type));
            } while (cursor.moveToNext());
            cursor.close();
        }
        db.close();
        return list;
    }

    // Supprimer un contact par son identifiant
    public int deleteContact(long id) {
        SQLiteDatabase db = getWritableDatabase();
        int rows = db.delete(
                TABLE_CONTACTS,
                COL_CONTACT_ID + " = ?",
                new String[]{String.valueOf(id)}
        );
        db.close();
        return rows;
    }

    // ==================== MÉDICAMENTS ====================

    // Ajouter un médicament dans SQLite
    public long insertMedication(Medication med) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_MED_NAME, med.getName());
        values.put(COL_MED_DOSE, med.getDose());
        values.put(COL_MED_HOUR, med.getHour());
        values.put(COL_MED_MINUTE, med.getMinute());
        long id = db.insert(TABLE_MEDICATIONS, null, values);
        db.close();
        return id;
    }

    // Mettre à jour un médicament existant
    public int updateMedication(Medication med) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_MED_NAME, med.getName());
        values.put(COL_MED_DOSE, med.getDose());
        values.put(COL_MED_HOUR, med.getHour());
        values.put(COL_MED_MINUTE, med.getMinute());
        int rows = db.update(
                TABLE_MEDICATIONS,
                values,
                COL_MED_ID + " = ?",
                new String[]{String.valueOf(med.getId())}
        );
        db.close();
        return rows;
    }

    // Récupérer tous les médicaments triés par heure
    public List<Medication> getAllMedications() {
        List<Medication> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(
                TABLE_MEDICATIONS,
                null,
                null,
                null,
                null,
                null,
                COL_MED_HOUR + " ASC, " + COL_MED_MINUTE + " ASC"
        );

        if (cursor != null && cursor.moveToFirst()) {
            do {
                long id = cursor.getLong(cursor.getColumnIndexOrThrow(COL_MED_ID));
                String name = cursor.getString(cursor.getColumnIndexOrThrow(COL_MED_NAME));
                String dose = cursor.getString(cursor.getColumnIndexOrThrow(COL_MED_DOSE));
                int hour = cursor.getInt(cursor.getColumnIndexOrThrow(COL_MED_HOUR));
                int minute = cursor.getInt(cursor.getColumnIndexOrThrow(COL_MED_MINUTE));
                list.add(new Medication(id, name, dose, hour, minute));
            } while (cursor.moveToNext());
            cursor.close();
        }
        db.close();
        return list;
    }

    // Supprimer un médicament par son identifiant
    public int deleteMedication(long id) {
        SQLiteDatabase db = getWritableDatabase();
        int rows = db.delete(
                TABLE_MEDICATIONS,
                COL_MED_ID + " = ?",
                new String[]{String.valueOf(id)}
        );
        db.close();
        return rows;
    }

    // ==================== JOURNAL DE SANTÉ ====================

    // Ajouter une mesure de santé dans SQLite
    public long insertHealthEntry(HealthEntry entry) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_HEALTH_DATE, entry.getDateIso());
        if (entry.getSystolic() != null) {
            values.put(COL_HEALTH_SYSTOLIC, entry.getSystolic());
        } else {
            values.putNull(COL_HEALTH_SYSTOLIC);
        }
        if (entry.getDiastolic() != null) {
            values.put(COL_HEALTH_DIASTOLIC, entry.getDiastolic());
        } else {
            values.putNull(COL_HEALTH_DIASTOLIC);
        }
        if (entry.getBloodSugar() != null) {
            values.put(COL_HEALTH_SUGAR, entry.getBloodSugar());
        } else {
            values.putNull(COL_HEALTH_SUGAR);
        }
        long id = db.insert(TABLE_HEALTH, null, values);
        db.close();
        return id;
    }

    // Récupérer l'historique trié du plus récent au plus ancien
    public List<HealthEntry> getAllHealthEntries() {
        List<HealthEntry> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(
                TABLE_HEALTH,
                null,
                null,
                null,
                null,
                null,
                COL_HEALTH_DATE + " DESC, " + COL_HEALTH_ID + " DESC"
        );

        if (cursor != null && cursor.moveToFirst()) {
            do {
                long id = cursor.getLong(cursor.getColumnIndexOrThrow(COL_HEALTH_ID));
                String dateIso = cursor.getString(cursor.getColumnIndexOrThrow(COL_HEALTH_DATE));

                int sysIdx = cursor.getColumnIndexOrThrow(COL_HEALTH_SYSTOLIC);
                int diaIdx = cursor.getColumnIndexOrThrow(COL_HEALTH_DIASTOLIC);
                int sugIdx = cursor.getColumnIndexOrThrow(COL_HEALTH_SUGAR);

                Integer systolic = cursor.isNull(sysIdx) ? null : cursor.getInt(sysIdx);
                Integer diastolic = cursor.isNull(diaIdx) ? null : cursor.getInt(diaIdx);
                Integer bloodSugar = cursor.isNull(sugIdx) ? null : cursor.getInt(sugIdx);

                list.add(new HealthEntry(id, dateIso, systolic, diastolic, bloodSugar));
            } while (cursor.moveToNext());
            cursor.close();
        }
        db.close();
        return list;
    }
}
