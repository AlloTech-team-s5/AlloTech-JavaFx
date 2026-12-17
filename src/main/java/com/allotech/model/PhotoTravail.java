package com.allotech.model;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Photo de realisation ajoutee par un technicien a sa galerie (table {@code photo_travail}, RF22).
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
        this(0, technicienId, chemin, description, LocalDate.now());
    }

    public PhotoTravail(int id, int technicienId, String chemin, String description, LocalDate dateAjout) {
        this.id = id;
        this.technicienId = technicienId;
        this.chemin = chemin;
        this.description = description;
        this.dateAjout = dateAjout;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getTechnicienId() {
        return technicienId;
    }

    public void setTechnicienId(int technicienId) {
        this.technicienId = technicienId;
    }

    public String getChemin() {
        return chemin;
    }

    public void setChemin(String chemin) {
        this.chemin = chemin;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDate getDateAjout() {
        return dateAjout;
    }

    public void setDateAjout(LocalDate dateAjout) {
        this.dateAjout = dateAjout;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof PhotoTravail autre)) {
            return false;
        }
        return id != 0 && id == autre.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
