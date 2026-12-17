package com.allotech.model;

import java.time.LocalTime;
import java.util.Objects;

/**
 * Creneau horaire hebdomadaire d'un technicien (table {@code disponibilite}, RF21).
 */
public class Disponibilite {

    private int id;
    private int technicienId;
    private JourSemaine jourSemaine;
    private LocalTime heureDebut;
    private LocalTime heureFin;

    public Disponibilite() {
    }

    public Disponibilite(int technicienId, JourSemaine jourSemaine, LocalTime heureDebut, LocalTime heureFin) {
        this(0, technicienId, jourSemaine, heureDebut, heureFin);
    }

    public Disponibilite(int id, int technicienId, JourSemaine jourSemaine,
                         LocalTime heureDebut, LocalTime heureFin) {
        this.id = id;
        this.technicienId = technicienId;
        this.jourSemaine = jourSemaine;
        this.heureDebut = heureDebut;
        this.heureFin = heureFin;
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

    public JourSemaine getJourSemaine() {
        return jourSemaine;
    }

    public void setJourSemaine(JourSemaine jourSemaine) {
        this.jourSemaine = jourSemaine;
    }

    public LocalTime getHeureDebut() {
        return heureDebut;
    }

    public void setHeureDebut(LocalTime heureDebut) {
        this.heureDebut = heureDebut;
    }

    public LocalTime getHeureFin() {
        return heureFin;
    }

    public void setHeureFin(LocalTime heureFin) {
        this.heureFin = heureFin;
    }

    /** Vrai si les champs sont renseignes et heureFin > heureDebut. */
    public boolean estValide() {
        return jourSemaine != null && heureDebut != null && heureFin != null && heureFin.isAfter(heureDebut);
    }

    /** Vrai si ce creneau chevauche un autre creneau le meme jour. */
    public boolean chevauche(Disponibilite autre) {
        if (autre == null || !this.estValide() || !autre.estValide()) {
            return false;
        }
        if (this.jourSemaine != autre.jourSemaine) {
            return false;
        }
        return this.heureDebut.isBefore(autre.heureFin) && autre.heureDebut.isBefore(this.heureFin);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Disponibilite autre)) {
            return false;
        }
        return id != 0 && id == autre.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return (jourSemaine != null ? jourSemaine.getLibelle() : "")
                + " : " + heureDebut + " - " + heureFin;
    }
}
