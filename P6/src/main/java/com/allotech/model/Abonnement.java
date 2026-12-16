package com.allotech.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

/**
 * Abonnement ou periode d'essai d'un technicien (table {@code abonnement}, RF28, RF29, RG4).
 */
public class Abonnement {

    private int id;
    private int technicienId;
    private Integer planId;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private boolean periodeGratuite;
    private StatutAbonnement statut;

    // Champs enrichis depuis plan_abonnement
    private String nomPlan;
    private double prixPlan;

    public Abonnement() {
    }

    public Abonnement(int id, int technicienId, Integer planId, LocalDate dateDebut,
                      LocalDate dateFin, boolean periodeGratuite, StatutAbonnement statut) {
        this.id = id;
        this.technicienId = technicienId;
        this.planId = planId;
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
        this.periodeGratuite = periodeGratuite;
        this.statut = statut;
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

    public Integer getPlanId() {
        return planId;
    }

    public void setPlanId(Integer planId) {
        this.planId = planId;
    }

    public LocalDate getDateDebut() {
        return dateDebut;
    }

    public void setDateDebut(LocalDate dateDebut) {
        this.dateDebut = dateDebut;
    }

    public LocalDate getDateFin() {
        return dateFin;
    }

    public void setDateFin(LocalDate dateFin) {
        this.dateFin = dateFin;
    }

    public boolean isPeriodeGratuite() {
        return periodeGratuite;
    }

    public void setPeriodeGratuite(boolean periodeGratuite) {
        this.periodeGratuite = periodeGratuite;
    }

    public StatutAbonnement getStatut() {
        return statut;
    }

    public void setStatut(StatutAbonnement statut) {
        this.statut = statut;
    }

    public String getNomPlan() {
        return nomPlan;
    }

    public void setNomPlan(String nomPlan) {
        this.nomPlan = nomPlan;
    }

    public double getPrixPlan() {
        return prixPlan;
    }

    public void setPrixPlan(double prixPlan) {
        this.prixPlan = prixPlan;
    }

    public boolean estActif() {
        return (statut == StatutAbonnement.ESSAI || statut == StatutAbonnement.ACTIF)
                && dateFin != null
                && !dateFin.isBefore(LocalDate.now());
    }

    public long getJoursRestants() {
        if (dateFin == null) {
            return 0;
        }
        long diff = ChronoUnit.DAYS.between(LocalDate.now(), dateFin);
        return Math.max(0, diff);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Abonnement autre)) {
            return false;
        }
        return id != 0 && id == autre.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
