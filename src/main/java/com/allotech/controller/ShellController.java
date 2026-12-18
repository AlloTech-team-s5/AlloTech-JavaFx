package com.allotech.controller;

import com.allotech.model.Role;
import com.allotech.model.Utilisateur;
import com.allotech.service.Session;
import com.allotech.util.UiIcons;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Controleur commun des 3 coquilles (Client, Technicien, Administrateur).
 * Gere le menu lateral Figma, la barre utilisateur, la cloche de notifications et la zone centrale.
 */
public class ShellController {

    @FXML private StackPane zoneContenu;
    @FXML private StackPane avatarContainer;
    @FXML private Label lblNomUtilisateur;
    @FXML private Button btnNotifications;
    @FXML private Label lblBadgeNotif;
    @FXML private Button btnDeconnexion;
    @FXML private StackPane iconeNotifContainer;
    @FXML private StackPane iconeLogoutContainer;

    // Boutons de navigation (presents selon le role du shell)
    @FXML private Button navRecherche;
    @FXML private Button navMessagerie;
    @FXML private Button navAvisClient;
    @FXML private Button navParametresClient;

    @FXML private Button navProfilPro;
    @FXML private Button navInvitations;
    @FXML private Button navAvisTech;
    @FXML private Button navAbonnement;
    @FXML private Button navParametresTech;

    @FXML private Button navAdminDashboard;
    @FXML private Button navAdminValidation;
    @FXML private Button navAdminReclamations;
    @FXML private Button navAdminUtilisateurs;
    @FXML private Button navAdminParametres;

    private final Map<String, Button> navButtons = new LinkedHashMap<>();

    @FXML
    private void initialize() {
        SceneNavigator.setActiveShell(this);
        enregistrerBoutons();
        installerIcones();
        rafraichirEnteteUtilisateur();

        Utilisateur u = Session.getUtilisateur();
        if (u != null) {
            SceneNavigator.demarrerNotifications(u, null);
            if (u.getRole() == Role.CLIENT) {
                ouvrirRecherche();
            } else if (u.getRole() == Role.TECHNICIEN) {
                ouvrirProfilPro();
            } else if (u.getRole() == Role.ADMIN) {
                ouvrirAdminDashboard();
            }
        }
    }

    private void enregistrerBoutons() {
        ajouterNav("recherche", navRecherche, UiIcons.SEARCH);
        ajouterNav("messagerie", navMessagerie, UiIcons.CHAT);
        ajouterNav("avis_client", navAvisClient, UiIcons.STAR);
        ajouterNav("parametres_client", navParametresClient, UiIcons.SETTINGS);

        ajouterNav("profil_pro", navProfilPro, UiIcons.USER);
        ajouterNav("invitations", navInvitations, UiIcons.CHAT);
        ajouterNav("avis_tech", navAvisTech, UiIcons.STAR);
        ajouterNav("abonnement", navAbonnement, UiIcons.CARD);
        ajouterNav("parametres_tech", navParametresTech, UiIcons.SETTINGS);

        ajouterNav("admin_dashboard", navAdminDashboard, UiIcons.DASHBOARD);
        ajouterNav("admin_validation", navAdminValidation, UiIcons.SHIELD_CHECK);
        ajouterNav("admin_reclamations", navAdminReclamations, UiIcons.CHAT);
        ajouterNav("admin_utilisateurs", navAdminUtilisateurs, UiIcons.USER);
        ajouterNav("admin_parametres", navAdminParametres, UiIcons.SETTINGS);
    }

    private void ajouterNav(String key, Button btn, String svg) {
        if (btn == null) {
            return;
        }
        navButtons.put(key, btn);
        btn.setGraphic(UiIcons.icone(svg, Color.web("#24192C"), 16));
        btn.setUserData(svg);
    }

    private void installerIcones() {
        if (iconeNotifContainer != null) {
            iconeNotifContainer.getChildren().setAll(UiIcons.icone(UiIcons.BELL, Color.web("#351C4D"), 15));
        }
        if (iconeLogoutContainer != null) {
            iconeLogoutContainer.getChildren().setAll(UiIcons.icone(UiIcons.LOGOUT, Color.web("#351C4D"), 14));
        }
    }

    public void rafraichirEnteteUtilisateur() {
        Utilisateur u = Session.getUtilisateur();
        if (u == null) {
            return;
        }
        if (lblNomUtilisateur != null) {
            lblNomUtilisateur.setText(u.getNomComplet());
        }
        if (avatarContainer != null) {
            avatarContainer.getChildren().setAll(UiIcons.createAvatarNode(u.getPhoto(), u.getNomComplet(), 14));
        }
    }

    public void mettreAJourBadgeNotifications(long nonLues) {
        if (lblBadgeNotif == null) {
            return;
        }
        if (nonLues > 0) {
            lblBadgeNotif.setText(String.valueOf(nonLues));
            lblBadgeNotif.setVisible(true);
            lblBadgeNotif.setManaged(true);
        } else {
            lblBadgeNotif.setVisible(false);
            lblBadgeNotif.setManaged(false);
        }
    }

    public void chargerContenu(String fxmlPath, String activeKey) {
        Node page = SceneNavigator.chargerFxmlNoeud(fxmlPath);
        zoneContenu.getChildren().setAll(page);

        for (Map.Entry<String, Button> entry : navButtons.entrySet()) {
            Button btn = entry.getValue();
            boolean actif = entry.getKey().equals(activeKey);
            btn.getStyleClass().remove("nav-item-actif");
            if (actif) {
                btn.getStyleClass().add("nav-item-actif");
            }
            String svg = (String) btn.getUserData();
            if (svg != null) {
                btn.setGraphic(UiIcons.icone(svg, actif ? Color.WHITE : Color.web("#24192C"), 16));
            }
        }
    }

    // ------------------------------------------------------------------ NAVIGATION CLIENT

    @FXML private void ouvrirRecherche() {
        chargerContenu("/fxml/client/recherche.fxml", "recherche");
    }

    @FXML private void ouvrirMessagerieClient() {
        chargerContenu("/fxml/client/messagerie_client.fxml", "messagerie");
    }

    @FXML private void ouvrirAvisClient() {
        chargerContenu("/fxml/client/avis_client.fxml", "avis_client");
    }

    @FXML private void ouvrirParametresClient() {
        chargerContenu("/fxml/common/parametres_client.fxml", "parametres_client");
    }

    // ------------------------------------------------------------------ NAVIGATION TECHNICIEN

    @FXML private void ouvrirProfilPro() {
        chargerContenu("/fxml/technicien/profil_technicien_pro.fxml", "profil_pro");
    }

    @FXML private void ouvrirInvitations() {
        chargerContenu("/fxml/technicien/invitations_technicien.fxml", "invitations");
    }

    @FXML private void ouvrirAvisTech() {
        chargerContenu("/fxml/technicien/avis_technicien.fxml", "avis_tech");
    }

    @FXML private void ouvrirAbonnement() {
        chargerContenu("/fxml/technicien/abonnement_technicien.fxml", "abonnement");
    }

    @FXML private void ouvrirParametresTech() {
        chargerContenu("/fxml/common/parametres_technicien.fxml", "parametres_tech");
    }

    // ------------------------------------------------------------------ NAVIGATION ADMIN

    @FXML private void ouvrirAdminDashboard() {
        chargerContenu("/fxml/admin/admin_dashboard.fxml", "admin_dashboard");
    }

    @FXML private void ouvrirAdminValidation() {
        chargerContenu("/fxml/admin/validation_techniciens.fxml", "admin_validation");
    }

    @FXML private void ouvrirAdminReclamations() {
        chargerContenu("/fxml/admin/reclamations_admin.fxml", "admin_reclamations");
    }

    @FXML private void ouvrirAdminUtilisateurs() {
        chargerContenu("/fxml/admin/utilisateurs_admin.fxml", "admin_utilisateurs");
    }

    @FXML private void ouvrirAdminParametres() {
        chargerContenu("/fxml/admin/admin_parametres.fxml", "admin_parametres");
    }

    // ------------------------------------------------------------------ ACTIONS COMMUNES

    @FXML private void ouvrirNotifications() {
        SceneNavigator.afficherFenetreNotifications(Session.getUtilisateur());
    }

    @FXML private void contacterSupport() {
        SceneNavigator.afficherSupportDialog();
    }

    @FXML private void seDeconnecter() {
        SceneNavigator.allerVersConnexion();
    }
}
