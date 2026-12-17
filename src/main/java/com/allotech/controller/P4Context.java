package com.allotech.controller;

import com.allotech.util.AlertUtil;
import com.allotech.util.FileStorageUtil;
import javafx.application.HostServices;

import java.awt.Desktop;
import java.net.URI;
import java.nio.file.Path;
import java.util.function.IntSupplier;

/**
 * Point d'adaptation de P4 : autonome en mode module P4 (technicien test id=4),
 * et branche sur Session / SceneNavigator lors de l'integration complete.
 */
public final class P4Context {

    private static HostServices hostServices;
    private static IntSupplier technicienIdProvider = () -> 4; // Hassan Idrissi dans data.sql

    private P4Context() {
    }

    public static void setHostServices(HostServices hs) {
        hostServices = hs;
    }

    public static void setTechnicienIdProvider(IntSupplier provider) {
        if (provider != null) {
            technicienIdProvider = provider;
        }
    }

    public static int technicienId() {
        return technicienIdProvider.getAsInt();
    }

    public static void ouvrirLien(String url) {
        if (url == null || url.isBlank()) {
            AlertUtil.erreur("Aucun lien Google Maps renseigné.");
            return;
        }
        try {
            if (hostServices != null) {
                hostServices.showDocument(url.trim());
                return;
            }
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().browse(URI.create(url.trim()));
                return;
            }
            AlertUtil.info("Lien : " + url);
        } catch (Exception e) {
            AlertUtil.erreur("Impossible d'ouvrir le lien : " + e.getMessage());
        }
    }

    public static void ouvrirFichier(String chemin) {
        if (!FileStorageUtil.existe(chemin)) {
            AlertUtil.info("Fichier enregistré : " + (chemin != null ? chemin : "aucun"));
            return;
        }
        Path p = FileStorageUtil.resoudre(chemin);
        try {
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(p.toFile());
                return;
            }
            if (hostServices != null) {
                hostServices.showDocument(p.toUri().toString());
            }
        } catch (Exception e) {
            AlertUtil.erreur("Impossible d'ouvrir le fichier : " + e.getMessage());
        }
    }
}
