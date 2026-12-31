package tn.rnu.isi.silvercare.model;

import java.io.Serializable;

/**
 * Modèle représentant une mesure du journal de santé (tension et/ou glycémie) à une date donnée.
 * Ne contient aucun avis médical ni diagnostic.
 */
public class HealthEntry implements Serializable {
    private static final long serialVersionUID = 1L;

    private long id;
    private String dateIso;       // Format YYYY-MM-DD pour le tri SQL (plus récent en premier)
    private Integer systolic;     // mmHg (nullable si non saisi)
    private Integer diastolic;    // mmHg (nullable si non saisi)
    private Integer bloodSugar;   // mg/dL (nullable si non saisi)

    public HealthEntry(long id, String dateIso, Integer systolic, Integer diastolic, Integer bloodSugar) {
        this.id = id;
        this.dateIso = dateIso;
        this.systolic = systolic;
        this.diastolic = diastolic;
        this.bloodSugar = bloodSugar;
    }

    public HealthEntry(String dateIso, Integer systolic, Integer diastolic, Integer bloodSugar) {
        this(-1, dateIso, systolic, diastolic, bloodSugar);
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getDateIso() {
        return dateIso;
    }

    public void setDateIso(String dateIso) {
        this.dateIso = dateIso;
    }

    public Integer getSystolic() {
        return systolic;
    }

    public void setSystolic(Integer systolic) {
        this.systolic = systolic;
    }

    public Integer getDiastolic() {
        return diastolic;
    }

    public void setDiastolic(Integer diastolic) {
        this.diastolic = diastolic;
    }

    public Integer getBloodSugar() {
        return bloodSugar;
    }

    public void setBloodSugar(Integer bloodSugar) {
        this.bloodSugar = bloodSugar;
    }

    /** Convertit YYYY-MM-DD en DD/MM/YYYY pour l'affichage. */
    public String getDisplayDate() {
        if (dateIso != null && dateIso.length() == 10 && dateIso.contains("-")) {
            String[] parts = dateIso.split("-");
            if (parts.length == 3) {
                return parts[2] + "/" + parts[1] + "/" + parts[0];
            }
        }
        return dateIso;
    }
}
