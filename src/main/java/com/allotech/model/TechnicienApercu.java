package com.allotech.model;

/**
 * DTO d'apercu d'un technicien dans les resultats de recherche client (RF9, RG15).
 * Ne contient ni telephone ni CIN.
 */
public class TechnicienApercu {

    private int id;
    private String nomComplet;
    private String ville;
    private String photo;
    private int categorieId;
    private String categorieNom;
    private String experience;
    private String lienLocalisation;
    private double scoreMoyenne;
    private long nombreAvis;
    private boolean disponible;
    private boolean abonnementPro;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNomComplet() { return nomComplet; }
    public void setNomComplet(String nomComplet) { this.nomComplet = nomComplet; }

    public String getVille() { return ville; }
    public void setVille(String ville) { this.ville = ville; }

    public String getPhoto() { return photo; }
    public void setPhoto(String photo) { this.photo = photo; }

    public int getCategorieId() { return categorieId; }
    public void setCategorieId(int categorieId) { this.categorieId = categorieId; }

    public String getCategorieNom() { return categorieNom; }
    public void setCategorieNom(String categorieNom) { this.categorieNom = categorieNom; }

    public String getExperience() { return experience; }
    public void setExperience(String experience) { this.experience = experience; }

    public String getLienLocalisation() { return lienLocalisation; }
    public void setLienLocalisation(String lienLocalisation) { this.lienLocalisation = lienLocalisation; }

    public double getScoreMoyenne() { return scoreMoyenne; }
    public void setScoreMoyenne(double scoreMoyenne) { this.scoreMoyenne = scoreMoyenne; }

    public long getNombreAvis() { return nombreAvis; }
    public void setNombreAvis(long nombreAvis) { this.nombreAvis = nombreAvis; }

    public boolean isDisponible() { return disponible; }
    public void setDisponible(boolean disponible) { this.disponible = disponible; }

    public boolean isAbonnementPro() { return abonnementPro; }
    public void setAbonnementPro(boolean abonnementPro) { this.abonnementPro = abonnementPro; }
}
