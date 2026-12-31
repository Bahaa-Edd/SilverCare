package tn.rnu.isi.silvercare.model;

import java.io.Serializable;
import java.util.Locale;

/**
 * Modèle représentant un médicament et son heure de rappel quotidien.
 * Implémente Serializable pour être transmis via Intent/Bundle (Atelier 4).
 */
public class Medication implements Serializable {
    private static final long serialVersionUID = 1L;

    private long id;
    private String name;
    private String dose;
    private int hour;   // 0..23
    private int minute; // 0..59

    public Medication(long id, String name, String dose, int hour, int minute) {
        this.id = id;
        this.name = name;
        this.dose = dose;
        this.hour = hour;
        this.minute = minute;
    }

    public Medication(String name, String dose, int hour, int minute) {
        this(-1, name, dose, hour, minute);
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDose() {
        return dose;
    }

    public void setDose(String dose) {
        this.dose = dose;
    }

    public int getHour() {
        return hour;
    }

    public void setHour(int hour) {
        this.hour = hour;
    }

    public int getMinute() {
        return minute;
    }

    public void setMinute(int minute) {
        this.minute = minute;
    }

    /** Retourne l'heure formatée, ex: "08:30". */
    public String getFormattedTime() {
        return String.format(Locale.getDefault(), "%02d:%02d", hour, minute);
    }
}
