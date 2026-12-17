package com.allotech.model;

import java.time.LocalDate;

/**
 * Vue complete du profil professionnel edite par le technicien (RF20).
 */
public class TechnicienProfilInfo {

    private int id;
    private String nomComplet;
    private String email;
    private String ville;
    private String photo;
    private int categorieId;
    private String categorieNom;
    private String cv;
    private String experience;
    private String lienLocalisation;
    private double scoreMoyenne;
    private StatutCompte statutCompte;
    private LocalDate dateApprobation;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNomComplet() {
        return nomComplet;
    }

    public void setNomComplet(String nomComplet) {
        this.nomComplet = nomComplet;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getVille() {
        return ville;
    }

    public void setVille(String ville) {
        this.ville = ville;
    }

    public String getPhoto() {
        return photo;
    }

    public void setPhoto(String photo) {
        this.photo = photo;
    }

    public int getCategorieId() {
        return categorieId;
    }

    public void setCategorieId(int categorieId) {
        this.categorieId = categorieId;
    }

    public String getCategorieNom() {
        return categorieNom;
    }

    public void setCategorieNom(String categorieNom) {
        this.categorieNom = categorieNom;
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

    public StatutCompte getStatutCompte() {
        return statutCompte;
    }

    public void setStatutCompte(StatutCompte statutCompte) {
        this.statutCompte = statutCompte;
    }

    public LocalDate getDateApprobation() {
        return dateApprobation;
    }

    public void setDateApprobation(LocalDate dateApprobation) {
        this.dateApprobation = dateApprobation;
    }
}
