package com.allotech.model;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Notification systeme destinee a un utilisateur (table {@code notification}, exigence RF39).
 */
public class Notification {

    private int id;
    private int utilisateurId;
    private TypeNotification type;
    private String message;
    private boolean lu;
    private LocalDateTime dateEnvoi;
    private Integer idReference;

    public Notification() {
    }

    public Notification(int utilisateurId, TypeNotification type, String message, Integer idReference) {
        this.utilisateurId = utilisateurId;
        this.type = type;
        this.message = message;
        this.lu = false;
        this.dateEnvoi = LocalDateTime.now();
        this.idReference = idReference;
    }

    public Notification(int id, int utilisateurId, TypeNotification type, String message,
                        boolean lu, LocalDateTime dateEnvoi, Integer idReference) {
        this.id = id;
        this.utilisateurId = utilisateurId;
        this.type = type;
        this.message = message;
        this.lu = lu;
        this.dateEnvoi = dateEnvoi;
        this.idReference = idReference;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUtilisateurId() {
        return utilisateurId;
    }

    public void setUtilisateurId(int utilisateurId) {
        this.utilisateurId = utilisateurId;
    }

    public TypeNotification getType() {
        return type;
    }

    public void setType(TypeNotification type) {
        this.type = type;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public boolean isLu() {
        return lu;
    }

    public void setLu(boolean lu) {
        this.lu = lu;
    }

    public LocalDateTime getDateEnvoi() {
        return dateEnvoi;
    }

    public void setDateEnvoi(LocalDateTime dateEnvoi) {
        this.dateEnvoi = dateEnvoi;
    }

    public Integer getIdReference() {
        return idReference;
    }

    public void setIdReference(Integer idReference) {
        this.idReference = idReference;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Notification autre)) {
            return false;
        }
        return id != 0 && id == autre.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        String prefix = type != null ? "[" + type.getLibelle() + "] " : "";
        return prefix + (message != null ? message : "");
    }
}
