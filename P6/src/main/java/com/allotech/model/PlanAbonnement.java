package com.allotech.model;

import java.util.Objects;

/**
 * Plan d'abonnement configurable par l'administrateur (table {@code plan_abonnement}, RF37, RG14).
 */
public class PlanAbonnement {

    private int id;
    private String nom;
    private double prix;
    private int dureeJours;
    private boolean actif;

    public PlanAbonnement() {
        this.actif = true;
    }

    public PlanAbonnement(String nom, double prix, int dureeJours) {
        this(0, nom, prix, dureeJours, true);
    }

    public PlanAbonnement(int id, String nom, double prix, int dureeJours, boolean actif) {
        this.id = id;
        this.nom = nom;
        this.prix = prix;
        this.dureeJours = dureeJours;
        this.actif = actif;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public double getPrix() {
        return prix;
    }

    public void setPrix(double prix) {
        this.prix = prix;
    }

    public int getDureeJours() {
        return dureeJours;
    }

    public void setDureeJours(int dureeJours) {
        this.dureeJours = dureeJours;
    }

    public boolean isActif() {
        return actif;
    }

    public void setActif(boolean actif) {
        this.actif = actif;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof PlanAbonnement autre)) {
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
        return nom + " — " + String.format(java.util.Locale.US, "%.0f DH / %d jours", prix, dureeJours);
    }
}
