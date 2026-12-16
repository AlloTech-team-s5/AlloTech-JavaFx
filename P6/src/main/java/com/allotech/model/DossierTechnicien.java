package com.allotech.model;

import java.time.LocalDateTime;

/**
 * Dossier complet d'un technicien soumis a validation de l'administrateur (RF31, RG2).
 */
public class DossierTechnicien {

    private int id;
    private String nomComplet;
    private String email;
    private String telephone;
    private String ville;
    private String photo;
    private int categorieId;
    private String categorieNom;
    private String cin;
    private String photoCin;
    private String cv;
    private String experience;
    private StatutCompte statutCompte;
    private String motifRefus;
    private int nombreSoumissions;
    private LocalDateTime dateInscription;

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

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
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

    public StatutCompte getStatutCompte() {
        return statutCompte;
    }

    public void setStatutCompte(StatutCompte statutCompte) {
        this.statutCompte = statutCompte;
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

    public LocalDateTime getDateInscription() {
        return dateInscription;
    }

    public void setDateInscription(LocalDateTime dateInscription) {
        this.dateInscription = dateInscription;
    }
}
