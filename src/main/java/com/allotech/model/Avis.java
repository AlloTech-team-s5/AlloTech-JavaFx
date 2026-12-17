package com.allotech.model;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Avis client sur une demande acceptee (table {@code avis}, RF17, RF27, RG11).
 */
public class Avis {

    private int id;
    private int demandeId;
    private int clientId;
    private int technicienId;
    private int note;
    private String commentaire;
    private LocalDate dateAvis;

    // Champs enrichis pour l'affichage
    private String clientNom;
    private String technicienNom;
    private String titreProbleme;

    public Avis() {
    }

    public Avis(int id, int demandeId, int clientId, int technicienId,
                int note, String commentaire, LocalDate dateAvis) {
        this.id = id;
        this.demandeId = demandeId;
        this.clientId = clientId;
        this.technicienId = technicienId;
        this.note = note;
        this.commentaire = commentaire;
        this.dateAvis = dateAvis;
    }

    public Avis(int demandeId, int clientId, int technicienId,
                int note, String commentaire, LocalDate dateAvis) {
        this(0, demandeId, clientId, technicienId, note, commentaire, dateAvis);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getDemandeId() {
        return demandeId;
    }

    public void setDemandeId(int demandeId) {
        this.demandeId = demandeId;
    }

    public int getClientId() {
        return clientId;
    }

    public void setClientId(int clientId) {
        this.clientId = clientId;
    }

    public int getTechnicienId() {
        return technicienId;
    }

    public void setTechnicienId(int technicienId) {
        this.technicienId = technicienId;
    }

    public int getNote() {
        return note;
    }

    public void setNote(int note) {
        this.note = note;
    }

    public String getCommentaire() {
        return commentaire;
    }

    public void setCommentaire(String commentaire) {
        this.commentaire = commentaire;
    }

    public LocalDate getDateAvis() {
        return dateAvis;
    }

    public void setDateAvis(LocalDate dateAvis) {
        this.dateAvis = dateAvis;
    }

    public String getClientNom() {
        return clientNom;
    }

    public void setClientNom(String clientNom) {
        this.clientNom = clientNom;
    }

    public String getTechnicienNom() {
        return technicienNom;
    }

    public void setTechnicienNom(String technicienNom) {
        this.technicienNom = technicienNom;
    }

    public String getTitreProbleme() {
        return titreProbleme;
    }

    public void setTitreProbleme(String titreProbleme) {
        this.titreProbleme = titreProbleme;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Avis avis)) {
            return false;
        }
        return id != 0 && id == avis.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
