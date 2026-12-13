package com.allotech.model;

import java.time.LocalDate;

/**
 * Compte technicien (table {@code technicien}, herite de {@link Utilisateur}).
 */
public class Technicien extends Utilisateur {

    private int categorieId;
    private String cin;
    private String photoCin;
    private String cv;
    private String experience;
    private String lienLocalisation;
    private double scoreMoyenne;
    private String motifRefus;
    private int nombreSoumissions;
    private LocalDate dateApprobation;

    public Technicien() {
        super(Role.TECHNICIEN, StatutCompte.EN_ATTENTE);
        this.nombreSoumissions = 1;
    }

    public int getCategorieId() {
        return categorieId;
    }

    public void setCategorieId(int categorieId) {
        this.categorieId = categorieId;
    }

    public String getCin() {
        return cin;
    }

    public void setCin(String cin) {
        this.cin = cin;
    }

    public String getPhotoCin() {
        return photoCin;
    }

    public void setPhotoCin(String photoCin) {
        this.photoCin = photoCin;
    }

    public String getCv() {
        return cv;
    }

    public void setCv(String cv) {
        this.cv = cv;
    }

    public String getExperience() {
        return experience;
    }

    public void setExperience(String experience) {
        this.experience = experience;
    }

    public String getLienLocalisation() {
        return lienLocalisation;
    }

    public void setLienLocalisation(String lienLocalisation) {
        this.lienLocalisation = lienLocalisation;
    }

    public double getScoreMoyenne() {
        return scoreMoyenne;
    }

    public void setScoreMoyenne(double scoreMoyenne) {
        this.scoreMoyenne = scoreMoyenne;
    }

    public String getMotifRefus() {
        return motifRefus;
    }

    public void setMotifRefus(String motifRefus) {
        this.motifRefus = motifRefus;
    }

    public int getNombreSoumissions() {
        return nombreSoumissions;
    }

    public void setNombreSoumissions(int nombreSoumissions) {
        this.nombreSoumissions = nombreSoumissions;
    }

    public LocalDate getDateApprobation() {
        return dateApprobation;
    }

    public void setDateApprobation(LocalDate dateApprobation) {
        this.dateApprobation = dateApprobation;
    }
}
