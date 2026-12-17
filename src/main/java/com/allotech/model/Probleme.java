package com.allotech.model;

import java.time.LocalDateTime;

/**
 * Probleme decrit par un client (table {@code probleme}).
 */
public class Probleme {

    private int id;
    private int clientId;
    private String titre;
    private String description;
    private LocalDateTime dateCreation;

    public Probleme() {
    }

    public Probleme(int clientId, String titre, String description) {
        this.clientId = clientId;
        this.titre = titre;
        this.description = description;
    }

    public Probleme(int id, int clientId, String titre, String description, LocalDateTime dateCreation) {
        this.id = id;
        this.clientId = clientId;
        this.titre = titre;
        this.description = description;
        this.dateCreation = dateCreation;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getClientId() { return clientId; }
    public void setClientId(int clientId) { this.clientId = clientId; }

    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public LocalDateTime getDateCreation() { return dateCreation; }
    public void setDateCreation(LocalDateTime dateCreation) { this.dateCreation = dateCreation; }
}
