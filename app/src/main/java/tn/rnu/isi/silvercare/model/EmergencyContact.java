package tn.rnu.isi.silvercare.model;

import java.io.Serializable;

/**
 * Modèle représentant un contact d'urgence (Famille ou Médecin).
 * Implémente Serializable comme vu dans l'Atelier 4.
 */
public class EmergencyContact implements Serializable {
    private static final long serialVersionUID = 1L;

    private long id;
    private String name;
    private String phone;
    private String type; // "Famille" ou "Médecin"

    public EmergencyContact(long id, String name, String phone, String type) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.type = type;
    }

    public EmergencyContact(String name, String phone, String type) {
        this(-1, name, phone, type);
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

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }
}
