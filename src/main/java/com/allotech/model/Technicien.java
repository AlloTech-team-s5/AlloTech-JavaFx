package com.allotech.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Utilisateur Technicien (table {@code technicien}, meme {@code id} que {@code utilisateur}).
 */
public class Technicien extends Utilisateur {

    private int categorieId;
    private String categorieNom;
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
        setRole(Role.TECHNICIEN);
        setStatutCompte(StatutCompte.EN_ATTENTE);
        this.nombreSoumissions = 1;
    }

    public Technicien(int id, String nomComplet, String email, String motDePasse,
                      String telephone, String ville, String photo, StatutCompte statutCompte,
                      LocalDateTime dateInscription, int categorieId, String categorieNom,
                      String cin, String photoCin, String cv, String experience,
                      String lienLocalisation, double scoreMoyenne, String motifRefus,
                      int nombreSoumissions, LocalDate dateApprobation) {
        super(id, nomComplet, email, motDePasse, telephone, ville, photo, Role.TECHNICIEN, statutCompte, dateInscription);
        this.categorieId = categorieId;
        this.categorieNom = categorieNom;
        this.cin = cin;
        this.photoCin = photoCin;
        this.cv = cv;
        this.experience = experience;
        this.lienLocalisation = lienLocalisation;
        this.scoreMoyenne = scoreMoyenne;
        this.motifRefus = motifRefus;
        this.nombreSoumissions = nombreSoumissions;
        this.dateApprobation = dateApprobation;
    }

    public int getCategorieId() { return categorieId; }
    public void setCategorieId(int categorieId) { this.categorieId = categorieId; }

    public String getCategorieNom() { return categorieNom; }
    public void setCategorieNom(String categorieNom) { this.categorieNom = categorieNom; }

    public String getCin() { return cin; }
    public void setCin(String cin) { this.cin = cin; }

    public String getPhotoCin() { return photoCin; }
    public void setPhotoCin(String photoCin) { this.photoCin = photoCin; }

    public String getCv() { return cv; }
    public void setCv(String cv) { this.cv = cv; }

    public String getExperience() { return experience; }
    public void setExperience(String experience) { this.experience = experience; }

    public String getLienLocalisation() { return lienLocalisation; }
    public void setLienLocalisation(String lienLocalisation) { this.lienLocalisation = lienLocalisation; }

    public double getScoreMoyenne() { return scoreMoyenne; }
    public void setScoreMoyenne(double scoreMoyenne) { this.scoreMoyenne = scoreMoyenne; }

    public String getMotifRefus() { return motifRefus; }
    public void setMotifRefus(String motifRefus) { this.motifRefus = motifRefus; }

    public int getNombreSoumissions() { return nombreSoumissions; }
    public void setNombreSoumissions(int nombreSoumissions) { this.nombreSoumissions = nombreSoumissions; }

    public LocalDate getDateApprobation() { return dateApprobation; }
    public void setDateApprobation(LocalDate dateApprobation) { this.dateApprobation = dateApprobation; }
}
