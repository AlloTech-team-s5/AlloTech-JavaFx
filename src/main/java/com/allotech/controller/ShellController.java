package com.allotech.controller;

import com.allotech.model.Role;
import com.allotech.model.Utilisateur;
import com.allotech.service.Session;
import com.allotech.util.AlertUtil;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader; 
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.io.IOException;

/**
 * Controleur commun des fenetres principales (Client, Technicien, Admin).
 */
public class ShellController {

    @FXML private Label lblUtilisateur;
    @FXML private Label lblRole;
    @FXML private Label lblTitrePage;
    @FXML private StackPane zoneContenu;

    @FXML
    private void initialize() {
        Utilisateur u = Session.getUtilisateur();
        if (u == null) {
            SceneNavigator.allerVersConnexion();
            return;
        }
        lblUtilisateur.setText(u.getNomComplet());
        lblRole.setText(u.getRole().getLibelle().toUpperCase());

        if (u.getRole() == Role.ADMIN) {
            ouvrirCategoriesAdmin();
        } else {
            ouvrirParametres();
        }
    }

    @FXML
    private void ouvrirParametres() {
        chargerDansZone("Paramètres du compte", "/fxml/common/parametres.fxml");
    }

    @FXML
    private void ouvrirCategoriesAdmin() {
        chargerDansZone("Paramètres — Catégories", "/fxml/admin/categories_panel.fxml");
    }

    @FXML
    private void ouvrirPlaceholderClientRecherche() {
        afficherEnCours("Trouver un technicien", "Module P3 — Recherche par catégorie et ville (en cours d'intégration).");
    }

    @FXML
    private void ouvrirPlaceholderClientMessagerie() {
           ouvrirMessagerie("Messagerie et offres");
    }

    @FXML
    private void ouvrirPlaceholderClientAvis() {
        afficherEnCours("Mes avis et signalements", "Module P5 / P6 — Avis et réclamations (en cours d'intégration).");
    }

    @FXML
    private void ouvrirPlaceholderTechProfil() {
        afficherEnCours("Mon profil professionnel", "Module P4 — Profil, horaires et galerie de travaux (en cours d'intégration).");
    }

    @FXML
    private void ouvrirPlaceholderTechMessages() {
        ouvrirMessagerie("Messages et offres");
    }

    @FXML
    private void ouvrirPlaceholderTechAvis() {
        AvisTechnicienController avis = chargerDansZoneAvecControleur(
                "Avis et signalements reçus", "/fxml/technicien/avis_technicien.fxml");
        if (avis != null) {
            avis.initTechnicien(Session.getUtilisateur().getId());
        }
    }

    @FXML
    private void ouvrirPlaceholderTechAbonnement() {
        afficherEnCours("Mon abonnement", "Module P6 — Essai gratuit et plans d'abonnement (en cours d'intégration).");
    }

    @FXML
    private void ouvrirPlaceholderAdminDashboard() {
        afficherEnCours("Tableau de bord", "Module P6 — Statistiques de la plateforme (en cours d'intégration).");
    }

    @FXML
    private void ouvrirPlaceholderAdminValidation() {
        afficherEnCours("Techniciens à valider", "Module P6 — Validation des dossiers et CIN (en cours d'intégration).");
    }

    @FXML
    private void ouvrirPlaceholderAdminReclamations() {
        afficherEnCours("Réclamations", "Module P6 — Traitement des signalements (en cours d'intégration).");
    }

    @FXML
    private void ouvrirPlaceholderAdminUtilisateurs() {
        afficherEnCours("Gestion des utilisateurs", "Module P6 — Suspension et réactivation (en cours d'intégration).");
    }

    @FXML
    private void seDeconnecter() {
        SceneNavigator.allerVersConnexion();
    }

    private void chargerDansZone(String titre, String cheminFxml) {
        try {
            Parent vue = SceneNavigator.chargerPanneau(cheminFxml);
            lblTitrePage.setText(titre);
            zoneContenu.getChildren().setAll(vue);
        } catch (IOException e) {
            AlertUtil.erreur("Impossible de charger le panneau : " + e.getMessage());
        }
    }
        /** Messagerie et offres (P5) : meme ecran pour le client et le technicien. */
    private void ouvrirMessagerie(String titre) {
        MessagerieController messagerie = chargerDansZoneAvecControleur(titre, "/fxml/client/messagerie_client.fxml");
        if (messagerie != null) {
            messagerie.initUtilisateur(Session.getUtilisateur().getId());
        }
    }

    /**
     * Comme chargerDansZone, mais renvoie aussi le controleur du panneau, pour lui donner
     * l'identifiant de l'utilisateur connecte. Renvoie null si le chargement echoue.
     */
    private <T> T chargerDansZoneAvecControleur(String titre, String cheminFxml) {
        try {
            FXMLLoader chargeur = new FXMLLoader(getClass().getResource(cheminFxml));
            Parent vue = chargeur.load();
            lblTitrePage.setText(titre);
            zoneContenu.getChildren().setAll(vue);
            return chargeur.getController();
        } catch (IOException e) {
            AlertUtil.erreur("Impossible de charger le panneau : " + e.getMessage());
            return null;
        }
    }

    private void afficherEnCours(String titre, String description) {
        lblTitrePage.setText(titre);
        VBox carte = new VBox(10);
        carte.setAlignment(Pos.CENTER_LEFT);
        carte.setPadding(new Insets(24));
        carte.getStyleClass().add("carte");

        Label t = new Label(titre);
        t.getStyleClass().add("titre-carte");
        Label d = new Label(description);
        d.setWrapText(true);
        d.getStyleClass().add("texte-secondaire");

        carte.getChildren().addAll(t, d);
        zoneContenu.getChildren().setAll(carte);
    }
}
