package com.allotech.model;

import java.time.LocalDate;

/**
 * Photo de travaux realises par un technicien (table {@code photo_travail}).
 */
public class PhotoTravail {

    private int id;
    private int technicienId;
    private String chemin;
    private String description;
    private LocalDate dateAjout;

    public PhotoTravail() {
    }

    public PhotoTravail(int technicienId, String chemin, String description) {
        this.technicienId = technicienId;
        this.chemin = chemin;
        this.description = description;
    }

    public PhotoTravail(int id, int technicienId, String chemin, String description, LocalDate dateAjout) {
        this.id = id;
        this.technicienId = technicienId;
        this.chemin = chemin;
        this.description = description;
        this.dateAjout = dateAjout;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getTechnicienId() { return technicienId; }
    public void setTechnicienId(int technicienId) { this.technicienId = technicienId; }

    public String getChemin() { return chemin; }
    public void setChemin(String chemin) { this.chemin = chemin; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public LocalDate getDateAjout() { return dateAjout; }
    public void setDateAjout(LocalDate dateAjout) { this.dateAjout = dateAjout; }
}
