package com.allotech.controller;

import com.allotech.util.AlertUtil;
import com.allotech.util.FileStorageUtil;
import javafx.application.HostServices;

import java.awt.Desktop;
import java.nio.file.Path;
import java.util.function.IntSupplier;

/**
 * Point d'adaptation de P6 : autonome en mode module P6 (admin=1, technicien=4),
 * et branche sur Session / SceneNavigator lors de l'integration complete.
 */
public final class P6Context {

    private static HostServices hostServices;
    private static IntSupplier adminIdProvider = () -> 1;
    private static IntSupplier technicienIdProvider = () -> 4;

    private P6Context() {
    }

    public static void setHostServices(HostServices hs) {
        hostServices = hs;
    }

    public static void setProviders(IntSupplier adminProvider, IntSupplier techProvider) {
        if (adminProvider != null) {
            adminIdProvider = adminProvider;
        }
        if (techProvider != null) {
            technicienIdProvider = techProvider;
        }
    }

    public static int adminId() {
        return adminIdProvider.getAsInt();
    }

    public static int technicienId() {
        return technicienIdProvider.getAsInt();
    }

    public static void ouvrirFichier(String chemin) {
        if (!FileStorageUtil.existe(chemin)) {
            AlertUtil.info("Chemin enregistré : " + (chemin != null && !chemin.isBlank() ? chemin : "aucun fichier"));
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
