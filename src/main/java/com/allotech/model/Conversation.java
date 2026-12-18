package com.allotech.model;

import java.time.LocalDateTime;

/**
 * Conversation ouverte suite a l'acceptation d'une demande (table {@code conversation}, RG10).
 */
public class Conversation {

    private int id;
    private int demandeId;
    private LocalDateTime dateCreation;

    public Conversation() {
    }

    public Conversation(int id, int demandeId, LocalDateTime dateCreation) {
        this.id = id;
        this.demandeId = demandeId;
        this.dateCreation = dateCreation;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getDemandeId() { return demandeId; }
    public void setDemandeId(int demandeId) { this.demandeId = demandeId; }

    public LocalDateTime getDateCreation() { return dateCreation; }
    public void setDateCreation(LocalDateTime dateCreation) { this.dateCreation = dateCreation; }
}
