package com.allotech.util;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

/**
 * Utilitaire centralise pour la copie et la lecture des fichiers deposes localement
 * (photos de profil, CIN, CV, photos de travaux) dans {@code stockage.dossier}.
 */
public final class FileStorageUtil {

    private FileStorageUtil() {
    }

    /**
     * Copie un fichier selectionne vers {@code <stockage.dossier>/<sousDossier>/}
     * avec un nom unique et renvoie le chemin relatif stocke en base.
     */
    public static String copierVersStockage(File fichierSource, String sousDossier) throws IOException {
        if (fichierSource == null || !fichierSource.isFile()) {
            throw new IllegalArgumentException("Le fichier source est introuvable.");
        }
        String dossierBase;
        try {
            dossierBase = AppConfig.get("stockage.dossier", "uploads");
        } catch (IllegalStateException e) {
            dossierBase = "uploads";
        }
        String sous = Validator.estNonVide(sousDossier) ? sousDossier.trim() : "divers";
        Path destinationDir = Paths.get(dossierBase, sous);
        Files.createDirectories(destinationDir);

        String nomPropre = fichierSource.getName().replaceAll("[^A-Za-z0-9._-]", "_");
        String nomUnique = System.currentTimeMillis() + "_" + nomPropre;
        Path destination = destinationDir.resolve(nomUnique);
        Files.copy(fichierSource.toPath(), destination, StandardCopyOption.REPLACE_EXISTING);

        return dossierBase + "/" + sous + "/" + nomUnique;
    }

    /** Resout un chemin relatif ou absolu en {@link Path}, ou null si vide. */
    public static Path resoudre(String chemin) {
        if (!Validator.estNonVide(chemin)) {
            return null;
        }
        return Paths.get(chemin.trim());
    }

    /** Vrai si le chemin correspond a un fichier reel existant sur le disque. */
    public static boolean existe(String chemin) {
        Path p = resoudre(chemin);
        return p != null && Files.isRegularFile(p);
    }

    /** Renvoie le nom du fichier seul, ou {@code defaut} si le chemin est vide. */
    public static String nomFichier(String chemin, String defaut) {
        Path p = resoudre(chemin);
        if (p == null || p.getFileName() == null) {
            return defaut;
        }
        return p.getFileName().toString();
    }
}
