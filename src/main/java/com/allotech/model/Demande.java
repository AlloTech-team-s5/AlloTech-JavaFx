package com.allotech.model;

import java.time.LocalDateTime;

/**
 * Demande de service envoyee par un client a un technicien (table {@code demande}).
 */
public class Demande {

    private int id;
    private int problemeId;
    private int technicienId;
    private LocalDateTime dateCreation;
    private LocalDateTime dateExpiration;
    private LocalDateTime dateReponse;
    private StatutDemande statut;
    private String motifRefus;
    private Double prixConvenu;

    // Champs enrichis par jointure pour l'affichage UI
    private int clientId;
    private String clientNom;
    private String clientPhoto;
    private String technicienNom;
    private String technicienPhoto;
    private String categorieNom;
    private String problemeTitre;
    private String problemeDescription;
    private Integer conversationId;

    public Demande() {
        this.statut = StatutDemande.EN_ATTENTE;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getProblemeId() { return problemeId; }
    public void setProblemeId(int problemeId) { this.problemeId = problemeId; }

    public int getTechnicienId() { return technicienId; }
    public void setTechnicienId(int technicienId) { this.technicienId = technicienId; }

    public LocalDateTime getDateCreation() { return dateCreation; }
    public void setDateCreation(LocalDateTime dateCreation) { this.dateCreation = dateCreation; }

    public LocalDateTime getDateExpiration() { return dateExpiration; }
    public void setDateExpiration(LocalDateTime dateExpiration) { this.dateExpiration = dateExpiration; }

    public LocalDateTime getDateReponse() { return dateReponse; }
    public void setDateReponse(LocalDateTime dateReponse) { this.dateReponse = dateReponse; }

    public StatutDemande getStatut() { return statut; }
    public void setStatut(StatutDemande statut) { this.statut = statut; }

    public String getMotifRefus() { return motifRefus; }
    public void setMotifRefus(String motifRefus) { this.motifRefus = motifRefus; }

    public Double getPrixConvenu() { return prixConvenu; }
    public void setPrixConvenu(Double prixConvenu) { this.prixConvenu = prixConvenu; }

    public int getClientId() { return clientId; }
    public void setClientId(int clientId) { this.clientId = clientId; }

    public String getClientNom() { return clientNom; }
    public void setClientNom(String clientNom) { this.clientNom = clientNom; }

    public String getClientPhoto() { return clientPhoto; }
    public void setClientPhoto(String clientPhoto) { this.clientPhoto = clientPhoto; }

    public String getTechnicienNom() { return technicienNom; }
    public void setTechnicienNom(String technicienNom) { this.technicienNom = technicienNom; }

    public String getTechnicienPhoto() { return technicienPhoto; }
    public void setTechnicienPhoto(String technicienPhoto) { this.technicienPhoto = technicienPhoto; }

    public String getCategorieNom() { return categorieNom; }
    public void setCategorieNom(String categorieNom) { this.categorieNom = categorieNom; }

    public String getProblemeTitre() { return problemeTitre; }
    public void setProblemeTitre(String problemeTitre) { this.problemeTitre = problemeTitre; }

    public String getProblemeDescription() { return problemeDescription; }
    public void setProblemeDescription(String problemeDescription) { this.problemeDescription = problemeDescription; }

    public Integer getConversationId() { return conversationId; }
    public void setConversationId(Integer conversationId) { this.conversationId = conversationId; }

    public boolean estExpiree() {
        return statut == StatutDemande.EXPIREE
                || (statut == StatutDemande.EN_ATTENTE
                && dateExpiration != null
                && LocalDateTime.now().isAfter(dateExpiration));
    }
}
