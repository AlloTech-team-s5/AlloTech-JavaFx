package com.allotech.service;

import com.allotech.model.Utilisateur;

import java.util.HashMap;
import java.util.Map;

/**
 * Etat de session de l'utilisateur connecte et passage de parametres entre ecrans.
 */
public final class Session {

    private static Utilisateur utilisateurCourant;
    private static final Map<String, Object> PARAMETRES = new HashMap<>();

    private Session() {
    }

    public static synchronized void connecter(Utilisateur utilisateur) {
        utilisateurCourant = utilisateur;
        PARAMETRES.clear();
    }

    public static synchronized void deconnecter() {
        utilisateurCourant = null;
        PARAMETRES.clear();
    }

    public static synchronized Utilisateur getUtilisateur() {
        return utilisateurCourant;
    }

    public static synchronized boolean estConnecte() {
        return utilisateurCourant != null;
    }

    public static synchronized void setParam(String cle, Object valeur) {
        if (valeur == null) {
            PARAMETRES.remove(cle);
        } else {
            PARAMETRES.put(cle, valeur);
        }
    }

    @SuppressWarnings("unchecked")
    public static synchronized <T> T getParam(String cle) {
        return (T) PARAMETRES.get(cle);
    }

    @SuppressWarnings("unchecked")
    public static synchronized <T> T consumeParam(String cle) {
        return (T) PARAMETRES.remove(cle);
    }
}
