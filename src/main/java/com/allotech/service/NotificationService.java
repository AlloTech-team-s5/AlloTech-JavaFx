package com.allotech.service;

import com.allotech.dao.NotificationDAO;
import com.allotech.model.Notification;
import com.allotech.model.TypeNotification;
import com.allotech.util.AppConfig;
import javafx.application.Platform;

import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.function.LongConsumer;

/**
 * Service des notifications et scrutation multithread periodique (RF39).
 */
public class NotificationService {

    private final NotificationDAO dao;
    private ScheduledExecutorService scheduler;

    public NotificationService() {
        this(new NotificationDAO());
    }

    public NotificationService(NotificationDAO dao) {
        this.dao = dao;
    }

    public Notification envoyer(int utilisateurId, TypeNotification type, String message, Integer idReference) {
        if (utilisateurId <= 0 || type == null || message == null || message.trim().isEmpty()) {
            return null;
        }
        return dao.insert(new Notification(utilisateurId, type, message.trim(), idReference));
    }

    public List<Notification> lister(int utilisateurId) {
        return dao.findByUtilisateur(utilisateurId);
    }

    public long compterNonLues(int utilisateurId) {
        return dao.countNonLues(utilisateurId);
    }

    public void marquerLue(int notificationId) {
        dao.marquerLue(notificationId);
    }

    public void marquerToutesLues(int utilisateurId) {
        dao.marquerToutesLues(utilisateurId);
    }

    /**
     * Demarre le thread daemon qui verifie les notifications non lues toutes les N secondes.
     */
    public synchronized void demarrerPolling(int utilisateurId, LongConsumer onCountUpdate) {
        arreterPolling();
        int intervalle = 5;
        try {
            intervalle = Math.max(2, AppConfig.getInt("notification.intervalle.secondes", 5));
        } catch (IllegalStateException ignored) {
        }

        scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "allotech-notif-poller");
            t.setDaemon(true);
            return t;
        });

        scheduler.scheduleAtFixedRate(() -> {
            try {
                long nb = dao.countNonLues(utilisateurId);
                if (onCountUpdate != null) {
                    Platform.runLater(() -> onCountUpdate.accept(nb));
                }
            } catch (RuntimeException ignored) {
                // Evite l'arret du scheduler si la DB est momentanement occupee
            }
        }, 0, intervalle, TimeUnit.SECONDS);
    }

    public synchronized void arreterPolling() {
        if (scheduler != null) {
            scheduler.shutdownNow();
            scheduler = null;
        }
    }
}
