package com.allotech.controller;

import com.allotech.MainApp;
import com.allotech.model.Role;
import com.allotech.model.StatutCompte;
import com.allotech.model.Utilisateur;
import com.allotech.service.Session;
import com.allotech.util.AlertUtil;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

/**
 * Centralise la navigation entre les ecrans JavaFX.
 */
public final class SceneNavigator {

    private static final String CSS_GLOBAL = "/css/allotech.css";
    private static Stage fenetrePrincipale;

    private SceneNavigator() {
    }

    public static void init(Stage stage) {
        fenetrePrincipale = stage;
    }

    public static Stage getFenetrePrincipale() {
        return fenetrePrincipale;
    }

    public static void allerVersConnexion() {
        Session.deconnecter();
        chargerScene("/fxml/common/connexion.fxml", "AlloTech — Connexion", 980, 620);
    }

    public static void allerVersInscription() {
        chargerScene("/fxml/common/inscription.fxml", "AlloTech — Inscription", 1040, 720);
    }

    public static void ouvrirApresConnexion(Utilisateur utilisateur) {
        if (utilisateur == null) {
            allerVersConnexion();
            return;
        }
        if (utilisateur.getStatutCompte() == StatutCompte.SUSPENDU) {
            chargerScene("/fxml/common/statut_technicien.fxml", "AlloTech — Compte suspendu", 920, 620);
            return;
        }
        if (utilisateur.getRole() == Role.TECHNICIEN && utilisateur.getStatutCompte() != StatutCompte.APPROUVE) {
            chargerScene("/fxml/common/statut_technicien.fxml", "AlloTech — Statut du dossier", 960, 680);
            return;
        }
        switch (utilisateur.getRole()) {
            case CLIENT -> chargerScene("/fxml/client/client_shell.fxml", "AlloTech — Espace Client", 1180, 740);
            case TECHNICIEN -> chargerScene("/fxml/technicien/technicien_shell.fxml", "AlloTech — Espace Technicien", 1180, 740);
            case ADMIN -> chargerScene("/fxml/admin/admin_shell.fxml", "AlloTech — Administration", 1180, 740);
        }
    }

    public static Parent chargerPanneau(String cheminFxml) throws IOException {
        URL url = MainApp.class.getResource(cheminFxml);
        if (url == null) {
            throw new IOException("Fichier FXML introuvable : " + cheminFxml);
        }
        return FXMLLoader.load(url);
    }

    private static void chargerScene(String cheminFxml, String titre, double largeur, double hauteur) {
        if (fenetrePrincipale == null) {
            throw new IllegalStateException("SceneNavigator n'est pas initialise.");
        }
        try {
            Parent racine = chargerPanneau(cheminFxml);
            Scene scene = new Scene(racine, largeur, hauteur);
            URL css = MainApp.class.getResource(CSS_GLOBAL);
            if (css != null) {
                scene.getStylesheets().add(css.toExternalForm());
            }
            fenetrePrincipale.setTitle(titre);
            fenetrePrincipale.setScene(scene);
            fenetrePrincipale.centerOnScreen();
            fenetrePrincipale.show();
        } catch (IOException e) {
            AlertUtil.erreur("Impossible de charger l'écran : " + e.getMessage());
        }
    }
}
