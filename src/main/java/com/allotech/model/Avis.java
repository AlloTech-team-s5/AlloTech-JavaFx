package com.allotech.model;

import java.time.LocalDate;

/**
 * Avis d'un client sur une demande acceptee (table {@code avis}, RG11).
 */
public class Avis {

    private int id;
    private int demandeId;
    private int clientId;
    private int technicienId;
    private int note;
    private String commentaire;
    private LocalDate dateAvis;

    // Champs d'affichage
    private String clientNom;
    private String technicienNom;
    private String problemeTitre;
    private Double prixConvenu;

    public Avis() {
    }

    public Avis(int demandeId, int clientId, int technicienId, int note, String commentaire) {
        this.demandeId = demandeId;
        this.clientId = clientId;
        this.technicienId = technicienId;
        this.note = note;
        this.commentaire = commentaire;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getDemandeId() { return demandeId; }
    public void setDemandeId(int demandeId) { this.demandeId = demandeId; }

    public int getClientId() { return clientId; }
    public void setClientId(int clientId) { this.clientId = clientId; }

    public int getTechnicienId() { return technicienId; }
    public void setTechnicienId(int technicienId) { this.technicienId = technicienId; }

    public int getNote() { return note; }
    public void setNote(int note) { this.note = note; }

    public String getCommentaire() { return commentaire; }
    public void setCommentaire(String commentaire) { this.commentaire = commentaire; }

    public LocalDate getDateAvis() { return dateAvis; }
    public void setDateAvis(LocalDate dateAvis) { this.dateAvis = dateAvis; }

    public String getClientNom() { return clientNom; }
    public void setClientNom(String clientNom) { this.clientNom = clientNom; }

    public String getTechnicienNom() { return technicienNom; }
    public void setTechnicienNom(String technicienNom) { this.technicienNom = technicienNom; }

    public String getProblemeTitre() { return problemeTitre; }
    public void setProblemeTitre(String problemeTitre) { this.problemeTitre = problemeTitre; }

    public Double getPrixConvenu() { return prixConvenu; }
    public void setPrixConvenu(Double prixConvenu) { this.prixConvenu = prixConvenu; }
}
