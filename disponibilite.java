package com.allotech.model;

import java.time.LocalDate;
import java.time.LocalTime;

public class Disponibilite {
    private int id;
    private int technicienId;
    private LocalDate dateDispo;
    private LocalTime heureDebut;
    private LocalTime heureFin;
    private boolean estReserve;

    public Disponibilite() {}

    public Disponibilite(int id, int technicienId, LocalDate dateDispo, LocalTime heureDebut, LocalTime heureFin, boolean estReserve) {
        this.id = id;
        this.technicienId = technicienId;
        this.dateDispo = dateDispo;
        this.heureDebut = heureDebut;
        this.heureFin = heureFin;
        this.estReserve = estReserve;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getTechnicienId() { return technicienId; }
    public void setTechnicienId(int technicienId) { this.technicienId = technicienId; }

    public LocalDate getDateDispo() { return dateDispo; }
    public void setDateDispo(LocalDate dateDispo) { this.dateDispo = dateDispo; }

    public LocalTime getHeureDebut() { return heureDebut; }
    public void setHeureDebut(LocalTime heureDebut) { this.heureDebut = heureDebut; }

    public LocalTime getHeureFin() { return heureFin; }
    public void setHeureFin(LocalTime heureFin) { this.heureFin = heureFin; }

    public boolean isEstReserve() { return estReserve; }
    public void setEstReserve(boolean estReserve) { this.estReserve = estReserve; }
}