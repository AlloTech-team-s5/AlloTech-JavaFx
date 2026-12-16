package com.allotech.controller;

import com.allotech.model.Role;
import com.allotech.model.StatutCompte;
import com.allotech.model.UtilisateurAdminVue;
import com.allotech.service.AdminUtilisateurService;
import com.allotech.util.AlertUtil;
import com.allotech.util.DataAccessException;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * Controleur de gestion des utilisateurs par l'administrateur (RF35, RG13).
 */
public class UtilisateursAdminController {

    @FXML private TextField txtRecherche;
    @FXML private ToggleButton btnTous;
    @FXML private ToggleButton btnClients;
    @FXML private ToggleButton btnTechniciens;
    @FXML private ListView<UtilisateurAdminVue> listUtilisateurs;

    private final AdminUtilisateurService service = new AdminUtilisateurService();
    private Role filtreRole;

    @FXML
    private void initialize() {
        listUtilisateurs.setPlaceholder(new Label("Aucun utilisateur ne correspond à votre recherche."));
        listUtilisateurs.setCellFactory(lv -> new UtilisateurCell());
        txtRecherche.textProperty().addListener((obs, o, n) -> rafraichir());
        filtrerTous();
    }

    @FXML private void filtrerTous() { appliquerFiltre(null, btnTous); }
    @FXML private void filtrerClients() { appliquerFiltre(Role.CLIENT, btnClients); }
    @FXML private void filtrerTechniciens() { appliquerFiltre(Role.TECHNICIEN, btnTechniciens); }

    private void appliquerFiltre(Role role, ToggleButton actif) {
        this.filtreRole = role;
        btnTous.setSelected(actif == btnTous);
        btnClients.setSelected(actif == btnClients);
        btnTechniciens.setSelected(actif == btnTechniciens);
        rafraichir();
    }

    @FXML
    public void rafraichir() {
        try {
            listUtilisateurs.getItems().setAll(service.rechercher(txtRecherche.getText(), filtreRole));
        } catch (DataAccessException e) {
            AlertUtil.erreur(e);
        }
    }

    private class UtilisateurCell extends ListCell<UtilisateurAdminVue> {
        @Override
        protected void updateItem(UtilisateurAdminVue u, boolean empty) {
            super.updateItem(u, empty);
            if (empty || u == null) {
                setGraphic(null);
                return;
            }
            Label nom = new Label(u.getNomComplet() + "  (" + u.getEmail() + ")");
            nom.setStyle("-fx-font-weight: bold; -fx-text-fill: #351C4D; -fx-font-size: 13.5px;");

            String roleTxt = u.getRole().getLibelle()
                    + (u.getCategorieNom() != null ? " • " + u.getCategorieNom() : "")
                    + (u.getVille() != null ? " • " + u.getVille() : "");
            Label sub = new Label(roleTxt);
            sub.setStyle("-fx-text-fill: #6B6472; -fx-font-size: 12px;");

            String badgeColor = switch (u.getStatutCompte()) {
                case APPROUVE -> "#16A34A";
                case SUSPENDU, EN_ATTENTE, REFUSE -> "#EA580C";
                case REFUSE_DEFINITIF -> "#B91C1C";
            };
            Label badge = new Label(u.getStatutCompte().name());
            badge.setStyle("-fx-background-color: " + badgeColor + "; -fx-text-fill: #FFFFFF; -fx-padding: 3 10; -fx-background-radius: 999; -fx-font-size: 11px; -fx-font-weight: bold;");

            Region sp = new Region();
            HBox.setHgrow(sp, Priority.ALWAYS);

            boolean estAdmin = u.getRole() == Role.ADMIN;
            Button btnSuspendre = new Button("Suspendre");
            btnSuspendre.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #D8CEDE; -fx-border-radius: 8; -fx-padding: 5 10;");
            btnSuspendre.setDisable(estAdmin || u.getStatutCompte() == StatutCompte.SUSPENDU);
            btnSuspendre.setOnAction(e -> {
                try {
                    service.suspendre(u.getId(), P6Context.adminId());
                    rafraichir();
                } catch (RuntimeException ex) {
                    AlertUtil.erreur(ex.getMessage());
                }
            });

            Button btnReactiver = new Button("Réactiver");
            btnReactiver.setStyle("-fx-background-color: #DCFCE7; -fx-text-fill: #166534; -fx-font-weight: bold; -fx-background-radius: 8; -fx-padding: 5 10;");
            btnReactiver.setDisable(estAdmin || u.getStatutCompte() == StatutCompte.APPROUVE);
            btnReactiver.setOnAction(e -> {
                try {
                    service.reactiver(u.getId());
                    rafraichir();
                } catch (RuntimeException ex) {
                    AlertUtil.erreur(ex.getMessage());
                }
            });

            Button btnSupprimer = new Button("Supprimer");
            btnSupprimer.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #FCA5A5; -fx-border-radius: 8; -fx-text-fill: #B91C1C; -fx-padding: 5 10;");
            btnSupprimer.setDisable(estAdmin);
            btnSupprimer.setOnAction(e -> {
                if (AlertUtil.confirmer("Supprimer définitivement le compte de " + u.getNomComplet() + " ?")) {
                    try {
                        service.supprimer(u.getId(), P6Context.adminId());
                        rafraichir();
                    } catch (RuntimeException ex) {
                        AlertUtil.erreur(ex.getMessage());
                    }
                }
            });

            HBox row = new HBox(10, new VBox(2, nom, sub), sp, badge, btnSuspendre, btnReactiver, btnSupprimer);
            row.setAlignment(Pos.CENTER_LEFT);
            row.setPadding(new Insets(8));
            setGraphic(row);
        }
    }
}
