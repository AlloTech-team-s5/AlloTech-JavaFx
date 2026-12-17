package com.allotech.model;

import java.time.LocalDateTime;

/**
 * Offre de prix en DH proposee dans une conversation (table {@code offre}, RG17).
 */
public class Offre {

    private int id;
    private int conversationId;
    private double montant;
    private StatutOffre statut;
    private LocalDateTime dateProposition;
    private LocalDateTime dateReponse;

    public Offre() {
        this.statut = StatutOffre.PROPOSEE;
    }

    public Offre(int id, int conversationId, double montant, StatutOffre statut,
                 LocalDateTime dateProposition, LocalDateTime dateReponse) {
        this.id = id;
        this.conversationId = conversationId;
        this.montant = montant;
        this.statut = statut;
        this.dateProposition = dateProposition;
        this.dateReponse = dateReponse;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getConversationId() { return conversationId; }
    public void setConversationId(int conversationId) { this.conversationId = conversationId; }

    public double getMontant() { return montant; }
    public void setMontant(double montant) { this.montant = montant; }

    public StatutOffre getStatut() { return statut; }
    public void setStatut(StatutOffre statut) { this.statut = statut; }

    public LocalDateTime getDateProposition() { return dateProposition; }
    public void setDateProposition(LocalDateTime dateProposition) { this.dateProposition = dateProposition; }

    public LocalDateTime getDateReponse() { return dateReponse; }
    public void setDateReponse(LocalDateTime dateReponse) { this.dateReponse = dateReponse; }
}
