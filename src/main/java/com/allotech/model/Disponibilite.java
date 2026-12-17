package com.allotech.model;

import java.time.LocalTime;

/**
 * Creneau horaire de disponibilite d'un technicien (table {@code disponibilite}).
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
        this.technicienId = technicienId;
        this.jourSemaine = jourSemaine;
        this.heureDebut = heureDebut;
        this.heureFin = heureFin;
    }

    public Disponibilite(int id, int technicienId, JourSemaine jourSemaine, LocalTime heureDebut, LocalTime heureFin) {
        this.id = id;
        this.technicienId = technicienId;
        this.jourSemaine = jourSemaine;
        this.heureDebut = heureDebut;
        this.heureFin = heureFin;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getTechnicienId() { return technicienId; }
    public void setTechnicienId(int technicienId) { this.technicienId = technicienId; }

    public JourSemaine getJourSemaine() { return jourSemaine; }
    public void setJourSemaine(JourSemaine jourSemaine) { this.jourSemaine = jourSemaine; }

    public LocalTime getHeureDebut() { return heureDebut; }
    public void setHeureDebut(LocalTime heureDebut) { this.heureDebut = heureDebut; }

    public LocalTime getHeureFin() { return heureFin; }
    public void setHeureFin(LocalTime heureFin) { this.heureFin = heureFin; }

    public boolean chevauche(Disponibilite autre) {
        if (autre == null || this.jourSemaine != autre.jourSemaine) {
            return false;
        }
        return this.heureDebut.isBefore(autre.heureFin) && autre.heureDebut.isBefore(this.heureFin);
    }
}
