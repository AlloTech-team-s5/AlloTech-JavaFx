package com.allotech.model;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Signalement (reclamation) d'un technicien par un client (table {@code reclamation}, RF34, RG12).
 */
public class Reclamation {

    private int id;
    private int clientId;
    private int technicienId;
    private Integer adminId;
    private String motif;
    private String description;
    private StatutReclamation statut;
    private String decision;
    private LocalDateTime dateReclamation;
    private LocalDateTime dateTraitement;

    // Champs enrichis pour l'affichage
    private String clientNom;
    private String technicienNom;
    private String adminNom;

    public Reclamation() {
        this.statut = StatutReclamation.EN_ATTENTE;
    }

    public Reclamation(int clientId, int technicienId, String motif, String description) {
        this.clientId = clientId;
        this.technicienId = technicienId;
        this.motif = motif;
        this.description = description;
        this.statut = StatutReclamation.EN_ATTENTE;
        this.dateReclamation = LocalDateTime.now();
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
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

    public Integer getAdminId() {
        return adminId;
    }

    public void setAdminId(Integer adminId) {
        this.adminId = adminId;
    }

    public String getMotif() {
        return motif;
    }

    public void setMotif(String motif) {
        this.motif = motif;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public StatutReclamation getStatut() {
        return statut;
    }

    public void setStatut(StatutReclamation statut) {
        this.statut = statut;
    }

    public String getDecision() {
        return decision;
    }

    public void setDecision(String decision) {
        this.decision = decision;
    }

    public LocalDateTime getDateReclamation() {
        return dateReclamation;
    }

    public void setDateReclamation(LocalDateTime dateReclamation) {
        this.dateReclamation = dateReclamation;
    }

    public LocalDateTime getDateTraitement() {
        return dateTraitement;
    }

    public void setDateTraitement(LocalDateTime dateTraitement) {
        this.dateTraitement = dateTraitement;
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

    public String getAdminNom() {
        return adminNom;
    }

    public void setAdminNom(String adminNom) {
        this.adminNom = adminNom;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Reclamation autre)) {
            return false;
        }
        return id != 0 && id == autre.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
