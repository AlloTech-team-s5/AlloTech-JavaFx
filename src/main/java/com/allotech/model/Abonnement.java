package com.allotech.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Abonnement d'un technicien (table {@code abonnement}, RG4).
 */
public class Abonnement {

    private int id;
    private int technicienId;
    private Integer planId;
    private String planNom;
    private Double planPrix;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private boolean periodeGratuite;
    private StatutAbonnement statut;

    public Abonnement() {
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getTechnicienId() { return technicienId; }
    public void setTechnicienId(int technicienId) { this.technicienId = technicienId; }

    public Integer getPlanId() { return planId; }
    public void setPlanId(Integer planId) { this.planId = planId; }

    public String getPlanNom() { return planNom; }
    public void setPlanNom(String planNom) { this.planNom = planNom; }

    public Double getPlanPrix() { return planPrix; }
    public void setPlanPrix(Double planPrix) { this.planPrix = planPrix; }

    public LocalDate getDateDebut() { return dateDebut; }
    public void setDateDebut(LocalDate dateDebut) { this.dateDebut = dateDebut; }

    public LocalDate getDateFin() { return dateFin; }
    public void setDateFin(LocalDate dateFin) { this.dateFin = dateFin; }

    public boolean isPeriodeGratuite() { return periodeGratuite; }
    public void setPeriodeGratuite(boolean periodeGratuite) { this.periodeGratuite = periodeGratuite; }

    public StatutAbonnement getStatut() { return statut; }
    public void setStatut(StatutAbonnement statut) { this.statut = statut; }

    public long getJoursRestants() {
        if (dateFin == null) {
            return 0;
        }
        return Math.max(0, ChronoUnit.DAYS.between(LocalDate.now(), dateFin));
    }

    public boolean isEstActif() {
        return statut != StatutAbonnement.EXPIRE && dateFin != null && !dateFin.isBefore(LocalDate.now());
    }
}
