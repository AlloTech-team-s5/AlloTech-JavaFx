package com.allotech.util;

import javafx.scene.image.Image;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

/**
 * Gestion du stockage local des fichiers deposes (photos, CV, CIN, travaux) dans {@code uploads/}.
 */
public final class FileStorageUtil {

    private FileStorageUtil() {
    }

    /** Retourne le dossier racine des fichiers locaux (ex : {@code uploads}). */
    public static Path getDossierStockage() {
        String nom = "uploads";
        try {
            nom = AppConfig.get("stockage.dossier", "uploads");
        } catch (IllegalStateException ignored) {
            // utilise la valeur par defaut si config.properties absent en test unitaire
        }
        return Paths.get(nom);
    }

    /**
     * Copie un fichier selectionne par l'utilisateur vers {@code uploads/<sousDossier>/}
     * et retourne le chemin relatif normalise (ex : {@code uploads/photos/uuid_photo.png}).
     */
    public static String sauvegarderFichier(File fichierSource, String sousDossier) {
        if (fichierSource == null || !fichierSource.exists()) {
            throw new IllegalArgumentException("Le fichier sélectionné est introuvable.");
        }
        try {
            Path cibleDir = getDossierStockage().resolve(sousDossier);
            Files.createDirectories(cibleDir);
            String nomOriginal = fichierSource.getName().replaceAll("[^A-Za-z0-9._-]", "_");
            String nomUnique = UUID.randomUUID().toString().substring(0, 8) + "_" + nomOriginal;
            Path destination = cibleDir.resolve(nomUnique);
            Files.copy(fichierSource.toPath(), destination, StandardCopyOption.REPLACE_EXISTING);
            return destination.toString().replace('\\', '/');
        } catch (IOException e) {
            throw new IllegalStateException("Impossible d'enregistrer le fichier : " + e.getMessage(), e);
        }
    }

    /** Resout un chemin stocke en base vers un {@link Path} local s'il existe. */
    public static Path resoudreChemin(String cheminStocke) {
        if (cheminStocke == null || cheminStocke.trim().isEmpty()) {
            return null;
        }
        Path p = Paths.get(cheminStocke.trim());
        if (Files.exists(p)) {
            return p;
        }
        return null;
    }

    /** Charge une {@link Image} JavaFX depuis un chemin local, ou null si absente. */
    public static Image chargerImage(String cheminStocke) {
        Path p = resoudreChemin(cheminStocke);
        if (p == null) {
            return null;
        }
        try {
            return new Image(p.toUri().toString(), true);
        } catch (Exception e) {
            return null;
        }
    }

    /** Charge une {@link Image} JavaFX de maniere synchrone avec dimensions maximales. */
    public static Image chargerImage(String cheminStocke, double largeur, double hauteur) {
        Path p = resoudreChemin(cheminStocke);
        if (p == null) {
            return null;
        }
        try {
            return new Image(p.toUri().toString(), largeur, hauteur, true, true);
        } catch (Exception e) {
            return null;
        }
    }

    /** Supprime un fichier local stocke (ignore silencieusement s'il n'existe pas). */
    public static void supprimerFichier(String cheminStocke) {
        Path p = resoudreChemin(cheminStocke);
        if (p != null) {
            try {
                Files.deleteIfExists(p);
            } catch (IOException ignored) {
            }
        }
    }
}
