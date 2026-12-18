package com.allotech.model;

import java.time.LocalDateTime;

/**
 * Message echange dans une conversation (table {@code message}).
 */
public class Message {

    private int id;
    private int conversationId;
    private int expediteurId;
    private String expediteurNom;
    private String contenu;
    private LocalDateTime dateEnvoi;
    private boolean lu;

    public Message() {
    }

    public Message(int conversationId, int expediteurId, String contenu) {
        this.conversationId = conversationId;
        this.expediteurId = expediteurId;
        this.contenu = contenu;
        this.lu = false;
    }

    public Message(int id, int conversationId, int expediteurId, String expediteurNom,
                   String contenu, LocalDateTime dateEnvoi, boolean lu) {
        this.id = id;
        this.conversationId = conversationId;
        this.expediteurId = expediteurId;
        this.expediteurNom = expediteurNom;
        this.contenu = contenu;
        this.dateEnvoi = dateEnvoi;
        this.lu = lu;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getConversationId() { return conversationId; }
    public void setConversationId(int conversationId) { this.conversationId = conversationId; }

    public int getExpediteurId() { return expediteurId; }
    public void setExpediteurId(int expediteurId) { this.expediteurId = expediteurId; }

    public String getExpediteurNom() { return expediteurNom; }
    public void setExpediteurNom(String expediteurNom) { this.expediteurNom = expediteurNom; }

    public String getContenu() { return contenu; }
    public void setContenu(String contenu) { this.contenu = contenu; }

    public LocalDateTime getDateEnvoi() { return dateEnvoi; }
    public void setDateEnvoi(LocalDateTime dateEnvoi) { this.dateEnvoi = dateEnvoi; }

    public boolean isLu() { return lu; }
    public void setLu(boolean lu) { this.lu = lu; }
}
