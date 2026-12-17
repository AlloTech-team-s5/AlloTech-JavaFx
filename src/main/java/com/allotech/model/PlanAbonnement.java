package com.allotech.model;

/**
 * Plan d'abonnement technicien (table {@code plan_abonnement}, RF37, RG14).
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

    public PlanAbonnement(String nom, double prix, int dureeJours, boolean actif) {
        this.nom = nom;
        this.prix = prix;
        this.dureeJours = dureeJours;
        this.actif = actif;
    }

    public PlanAbonnement(int id, String nom, double prix, int dureeJours, boolean actif) {
        this.id = id;
        this.nom = nom;
        this.prix = prix;
        this.dureeJours = dureeJours;
        this.actif = actif;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public double getPrix() { return prix; }
    public void setPrix(double prix) { this.prix = prix; }

    public int getDureeJours() { return dureeJours; }
    public void setDureeJours(int dureeJours) { this.dureeJours = dureeJours; }

    public boolean isActif() { return actif; }
    public void setActif(boolean actif) { this.actif = actif; }

    @Override
    public String toString() {
        return nom + " (" + String.format("%.0f DH / %d jours", prix, dureeJours) + ")";
    }
}
