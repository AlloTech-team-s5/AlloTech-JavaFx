package com.allotech.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Demande recue par un technicien (invitations EN_ATTENTE, acceptees, refusees ou expirees, RF23-RF25).
 */
public class InvitationDemande {

    private int demandeId;
    private int problemeId;
    private int clientId;
    private int technicienId;
    private String clientNom;
    private String clientVille;
    private String titreProbleme;
    private String descriptionProbleme;
    private StatutDemande statut;
    private String motifRefus;
    private BigDecimal prixConvenu;
    private LocalDateTime dateCreation;
    private LocalDateTime dateExpiration;
    private LocalDateTime dateReponse;

    public int getDemandeId() {
        return demandeId;
    }

    public void setDemandeId(int demandeId) {
        this.demandeId = demandeId;
    }

    public int getProblemeId() {
        return problemeId;
    }

    public void setProblemeId(int problemeId) {
        this.problemeId = problemeId;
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

    public String getClientNom() {
        return clientNom;
    }

    public void setClientNom(String clientNom) {
        this.clientNom = clientNom;
    }

    public String getClientVille() {
        return clientVille;
    }

    public void setClientVille(String clientVille) {
        this.clientVille = clientVille;
    }

    public String getTitreProbleme() {
        return titreProbleme;
    }

    public void setTitreProbleme(String titreProbleme) {
        this.titreProbleme = titreProbleme;
    }

    public String getDescriptionProbleme() {
        return descriptionProbleme;
    }

    public void setDescriptionProbleme(String descriptionProbleme) {
        this.descriptionProbleme = descriptionProbleme;
    }

    public StatutDemande getStatut() {
        return statut;
    }

    public void setStatut(StatutDemande statut) {
        this.statut = statut;
    }

    public String getMotifRefus() {
        return motifRefus;
    }

    public void setMotifRefus(String motifRefus) {
        this.motifRefus = motifRefus;
    }

    public BigDecimal getPrixConvenu() {
        return prixConvenu;
    }

    public void setPrixConvenu(BigDecimal prixConvenu) {
        this.prixConvenu = prixConvenu;
    }

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(LocalDateTime dateCreation) {
        this.dateCreation = dateCreation;
    }

    public LocalDateTime getDateExpiration() {
        return dateExpiration;
    }

    public void setDateExpiration(LocalDateTime dateExpiration) {
        this.dateExpiration = dateExpiration;
    }

    public LocalDateTime getDateReponse() {
        return dateReponse;
    }

    public void setDateReponse(LocalDateTime dateReponse) {
        this.dateReponse = dateReponse;
    }
}
