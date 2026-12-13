package com.allotech.controller;

import com.allotech.model.Role;
import com.allotech.model.Utilisateur;
import com.allotech.service.Session;
import com.allotech.util.AlertUtil;
import javafx.fxml.FXML;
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
        afficherEnCours("Messagerie et demandes", "Module P3 / P5 — Suivi des demandes et messagerie (en cours d'intégration).");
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
        afficherEnCours("Messages et invitations", "Module P4 / P5 — Invitations reçues et messagerie (en cours d'intégration).");
    }

    @FXML
    private void ouvrirPlaceholderTechAvis() {
        afficherEnCours("Avis et signalements reçus", "Module P5 — Score moyen et retours clients (en cours d'intégration).");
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
