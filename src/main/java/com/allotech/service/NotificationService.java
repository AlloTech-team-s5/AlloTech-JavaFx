package com.allotech.service;

import com.allotech.dao.NotificationDAO;
import com.allotech.model.Notification;
import com.allotech.model.TypeNotification;
import com.allotech.util.Validator;

import java.util.List;

/**
 * Gestion des notifications applicatives (exigence RF39).
 */
public class NotificationService {

    private final NotificationDAO dao;

    public NotificationService() {
        this(new NotificationDAO());
    }

    public NotificationService(NotificationDAO dao) {
        this.dao = dao;
    }

    public Notification creer(int utilisateurId, TypeNotification type, String message, Integer idReference) {
        if (utilisateurId <= 0) {
            throw new IllegalArgumentException("Identifiant utilisateur invalide.");
        }
        if (type == null) {
            throw new IllegalArgumentException("Le type de notification est obligatoire.");
        }
        if (!Validator.estNonVide(message)) {
            throw new IllegalArgumentException("Le message de la notification est obligatoire.");
        }
        String texte = message.trim();
        if (texte.length() > 500) {
            texte = texte.substring(0, 497) + "...";
        }
        return dao.insert(new Notification(utilisateurId, type, texte, idReference));
    }

    public void notifierAdmins(TypeNotification type, String message, Integer idReference) {
        if (type == null || !Validator.estNonVide(message)) {
            return;
        }
        for (int adminId : dao.findAdminIds()) {
            creer(adminId, type, message, idReference);
        }
    }

    public List<Notification> listerPourUtilisateur(int utilisateurId) {
        if (utilisateurId <= 0) {
            return List.of();
        }
        return dao.findByUtilisateurId(utilisateurId);
    }

    public List<Notification> listerNonLues(int utilisateurId) {
        if (utilisateurId <= 0) {
            return List.of();
        }
        return dao.findNonLuesByUtilisateurId(utilisateurId);
    }

    public long compterNonLues(int utilisateurId) {
        if (utilisateurId <= 0) {
            return 0L;
        }
        return dao.countNonLues(utilisateurId);
    }

    public boolean marquerCommeLue(int notificationId) {
        if (notificationId <= 0) {
            return false;
        }
        return dao.marquerCommeLue(notificationId);
    }

    public int marquerToutesCommeLues(int utilisateurId) {
        if (utilisateurId <= 0) {
            return 0;
        }
        return dao.marquerToutesCommeLues(utilisateurId);
    }
}
