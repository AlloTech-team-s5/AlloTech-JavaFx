package com.allotech.service;

import com.allotech.model.Utilisateur;

/**
 * Conserve l'utilisateur connecte pendant toute la session JavaFX.
 */
public final class Session {

    private static Utilisateur utilisateurConnecte;

    private Session() {
    }

    public static void setUtilisateur(Utilisateur utilisateur) {
        utilisateurConnecte = utilisateur;
    }

    public static Utilisateur getUtilisateur() {
        return utilisateurConnecte;
    }

    public static boolean estConnecte() {
        return utilisateurConnecte != null;
    }

    public static void deconnecter() {
        utilisateurConnecte = null;
    }
}
