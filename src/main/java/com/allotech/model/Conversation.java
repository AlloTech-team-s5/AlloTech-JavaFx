package com.allotech.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Conversation associee a une demande acceptee (table {@code conversation}, RG10).
 */
public class Conversation {

    private int id;
    private int demandeId;
    private LocalDateTime dateCreation;

    // Champs d'affichage enrichis (jointures DAO)
    private String titreProbleme;
    private String nomCorrespondant;
    private int clientId;
    private int technicienId;
    private BigDecimal prixConvenu;
    private long messagesNonLus;

    public Conversation() {
    }

    public Conversation(int id, int demandeId, LocalDateTime dateCreation) {
        this.id = id;
        this.demandeId = demandeId;
        this.dateCreation = dateCreation;
    }

    public Conversation(int demandeId, LocalDateTime dateCreation) {
        this(0, demandeId, dateCreation);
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

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(LocalDateTime dateCreation) {
        this.dateCreation = dateCreation;
    }

    public String getTitreProbleme() {
        return titreProbleme;
    }

    public void setTitreProbleme(String titreProbleme) {
        this.titreProbleme = titreProbleme;
    }

    public String getNomCorrespondant() {
        return nomCorrespondant;
    }

    public void setNomCorrespondant(String nomCorrespondant) {
        this.nomCorrespondant = nomCorrespondant;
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

    public BigDecimal getPrixConvenu() {
        return prixConvenu;
    }

    public void setPrixConvenu(BigDecimal prixConvenu) {
        this.prixConvenu = prixConvenu;
    }

    public long getMessagesNonLus() {
        return messagesNonLus;
    }

    public void setMessagesNonLus(long messagesNonLus) {
        this.messagesNonLus = messagesNonLus;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Conversation that)) {
            return false;
        }
        return id != 0 && id == that.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        if (nomCorrespondant != null && titreProbleme != null) {
            return nomCorrespondant + " • " + titreProbleme;
        }
        return "Conversation #" + id + " (Demande #" + demandeId + ")";
    }
}
