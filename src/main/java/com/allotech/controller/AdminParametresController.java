package com.allotech.controller;

import com.allotech.model.Categorie;
import com.allotech.model.PlanAbonnement;
import com.allotech.model.Utilisateur;
import com.allotech.service.AbonnementService;
import com.allotech.service.AuthService;
import com.allotech.service.CategorieService;
import com.allotech.service.Session;
import com.allotech.util.AlertUtil;
import com.allotech.util.DataAccessException;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**
 * Controleur de l'ecran "Paramètres Admin" : Categories (P1), Plans (P6) et mot de passe Admin (Figma 16B).
 */
public class AdminParametresController {

    @FXML private VBox listeCategoriesBox;
    @FXML private VBox listePlansBox;

    private final CategorieService categorieService = new CategorieService();
    private final AbonnementService abonnementService = new AbonnementService();
    private final AuthService authService = new AuthService();

    @FXML
    private void initialize() {
        rafraichirCategories();
        rafraichirPlans();
    }

    private void rafraichirCategories() {
        listeCategoriesBox.getChildren().clear();
        try {
            for (Categorie c : categorieService.lister()) {
                HBox row = new HBox(10);
                row.setAlignment(Pos.CENTER_LEFT);
                row.setStyle("-fx-background-color: #ECECEE; -fx-background-radius: 14px; -fx-padding: 10px 14px;");

                Label nom = new Label(c.getNom() + (c.isActif() ? "" : " (Désactivée)"));
                nom.setStyle("-fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: "
                        + (c.isActif() ? "#24192C;" : "#7B7485;"));
                HBox.setHgrow(nom, Priority.ALWAYS);
                nom.setMaxWidth(Double.MAX_VALUE);

                Button btnModif = new Button("Modifier");
                btnModif.setStyle("-fx-background-color: #FFFFFF; -fx-text-fill: #24192C; -fx-font-weight: bold; -fx-background-radius: 16px; -fx-padding: 6px 14px; -fx-cursor: hand;");
                btnModif.setOnAction(e -> {
                    TextInputDialog dlg = new TextInputDialog(c.getNom());
                    dlg.setTitle("Modifier la catégorie");
                    dlg.setHeaderText(null);
                    dlg.setContentText("Nom de la catégorie :");
                    dlg.showAndWait().ifPresent(nouveau -> {
                        try {
                            categorieService.modifier(c.getId(), nouveau, c.isActif());
                            rafraichirCategories();
                        } catch (IllegalArgumentException ex) {
                            AlertUtil.erreur(ex.getMessage());
                        } catch (DataAccessException ex) {
                            AlertUtil.erreur(ex);
                        }
                    });
                });

                Button btnToggle = new Button(c.isActif() ? "Désactiver" : "Activer");
                btnToggle.setStyle("-fx-background-color: #FFFFFF; -fx-text-fill: #351C4D; -fx-font-weight: bold; -fx-background-radius: 16px; -fx-padding: 6px 14px; -fx-cursor: hand;");
                btnToggle.setOnAction(e -> {
                    try {
                        if (c.isActif()) {
                            categorieService.desactiver(c.getId());
                        } else {
                            categorieService.activer(c.getId());
                        }
                        rafraichirCategories();
                    } catch (DataAccessException ex) {
                        AlertUtil.erreur(ex);
                    }
                });

                row.getChildren().addAll(nom, btnModif, btnToggle);
                listeCategoriesBox.getChildren().add(row);
            }
        } catch (DataAccessException e) {
            AlertUtil.erreur(e);
        }
    }

    private void rafraichirPlans() {
        listePlansBox.getChildren().clear();
        try {
            for (PlanAbonnement p : abonnementService.listerTousLesPlans()) {
                VBox card = new VBox(10);
                card.getStyleClass().add("carte-grise");
                card.setPadding(new Insets(14));

                Label titre = new Label(String.format("%s · %.0f DH / %d jours %s",
                        p.getNom(), p.getPrix(), p.getDureeJours(), p.isActif() ? "" : "(Désactivé)"));
                titre.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: #24192C;");

                HBox actions = new HBox(10);
                Button btnPrix = new Button("Modifier le prix");
                btnPrix.setStyle("-fx-background-color: #FFFFFF; -fx-text-fill: #24192C; -fx-font-weight: bold; -fx-background-radius: 18px; -fx-padding: 7px 16px; -fx-cursor: hand;");
                btnPrix.setMaxWidth(Double.MAX_VALUE);
                HBox.setHgrow(btnPrix, Priority.ALWAYS);
                btnPrix.setOnAction(e -> {
                    TextInputDialog dlg = new TextInputDialog(String.format("%.0f", p.getPrix()));
                    dlg.setTitle("Modifier le prix — " + p.getNom());
                    dlg.setHeaderText(null);
                    dlg.setContentText("Nouveau prix (DH) :");
                    dlg.showAndWait().ifPresent(val -> {
                        try {
                            double nouveauPrix = Double.parseDouble(val.trim().replace(',', '.'));
                            abonnementService.modifierPlan(p.getId(), p.getNom(), nouveauPrix, p.getDureeJours(), p.isActif());
                            rafraichirPlans();
                        } catch (NumberFormatException ex) {
                            AlertUtil.erreur("Prix invalide.");
                        } catch (IllegalArgumentException ex) {
                            AlertUtil.erreur(ex.getMessage());
                        } catch (DataAccessException ex) {
                            AlertUtil.erreur(ex);
                        }
                    });
                });

                Button btnToggle = new Button(p.isActif() ? "Désactiver" : "Activer");
                btnToggle.setStyle("-fx-background-color: #FFFFFF; -fx-text-fill: #351C4D; -fx-font-weight: bold; -fx-background-radius: 18px; -fx-padding: 7px 16px; -fx-cursor: hand;");
                btnToggle.setMaxWidth(Double.MAX_VALUE);
                HBox.setHgrow(btnToggle, Priority.ALWAYS);
                btnToggle.setOnAction(e -> {
                    abonnementService.basculerActif(p.getId(), !p.isActif());
                    rafraichirPlans();
                });

                actions.getChildren().addAll(btnPrix, btnToggle);
                card.getChildren().addAll(titre, actions);
                listePlansBox.getChildren().add(card);
            }
        } catch (DataAccessException e) {
            AlertUtil.erreur(e);
        }
    }

    @FXML
    private void ajouterCategorie() {
        TextInputDialog dlg = new TextInputDialog();
        dlg.setTitle("Nouvelle catégorie");
        dlg.setHeaderText(null);
        dlg.setContentText("Nom du métier :");
        dlg.showAndWait().ifPresent(nom -> {
            try {
                categorieService.ajouter(nom);
                rafraichirCategories();
            } catch (IllegalArgumentException e) {
                AlertUtil.erreur(e.getMessage());
            } catch (DataAccessException e) {
                AlertUtil.erreur(e);
            }
        });
    }

    @FXML
    private void ajouterPlan() {
        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.initOwner(SceneNavigator.getPrimaryStage());
        dialog.setTitle("Nouveau plan d'abonnement");

        TextField txtNom = new TextField();
        txtNom.setPromptText("Ex : Plan PRO");
        txtNom.getStyleClass().add("champ-pilule");

        TextField txtPrix = new TextField();
        txtPrix.setPromptText("Prix en DH (ex : 400)");
        txtPrix.getStyleClass().add("champ-pilule");

        TextField txtDuree = new TextField("30");
        txtDuree.setPromptText("Durée en jours");
        txtDuree.getStyleClass().add("champ-pilule");

        Button btnSave = new Button("Ajouter le plan");
        btnSave.getStyleClass().add("bouton-principal");
        btnSave.setMaxWidth(Double.MAX_VALUE);
        btnSave.setOnAction(e -> {
            try {
                double prix = Double.parseDouble(txtPrix.getText().trim().replace(',', '.'));
                int duree = Integer.parseInt(txtDuree.getText().trim());
                abonnementService.ajouterPlan(txtNom.getText(), prix, duree);
                rafraichirPlans();
                dialog.close();
            } catch (NumberFormatException ex) {
                AlertUtil.erreur("Saisissez un prix et une durée numériques valides.");
            } catch (IllegalArgumentException ex) {
                AlertUtil.erreur(ex.getMessage());
            } catch (DataAccessException ex) {
                AlertUtil.erreur(ex);
            }
        });

        VBox root = new VBox(12,
                new Label("Nom du plan"), txtNom,
                new Label("Prix (DH)"), txtPrix,
                new Label("Durée (jours)"), txtDuree,
                btnSave);
        root.setPadding(new Insets(20));
        root.setPrefWidth(360);
        root.setStyle("-fx-background-color: #FFFFFF;");
        Scene scene = new Scene(root);
        SceneNavigator.appliquerCss(scene);
        dialog.setScene(scene);
        dialog.showAndWait();
    }

    @FXML
    private void modifierMotDePasseAdmin() {
        Utilisateur admin = Session.getUtilisateur();
        if (admin == null) {
            return;
        }
        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.initOwner(SceneNavigator.getPrimaryStage());
        dialog.setTitle("Modifier le mot de passe Admin");

        PasswordField pfAncien = new PasswordField();
        pfAncien.setPromptText("Mot de passe actuel");
        pfAncien.getStyleClass().add("champ-pilule");

        PasswordField pfNouveau = new PasswordField();
        pfNouveau.setPromptText("Nouveau mot de passe (min. 8 caractères)");
        pfNouveau.getStyleClass().add("champ-pilule");

        Button btnSave = new Button("Enregistrer");
        btnSave.getStyleClass().add("bouton-principal");
        btnSave.setMaxWidth(Double.MAX_VALUE);
        btnSave.setOnAction(e -> {
            try {
                authService.changerMotDePasse(admin.getId(), pfAncien.getText(), pfNouveau.getText());
                AlertUtil.succes("Mot de passe administrateur mis à jour.");
                dialog.close();
            } catch (IllegalArgumentException ex) {
                AlertUtil.erreur(ex.getMessage());
            } catch (DataAccessException ex) {
                AlertUtil.erreur(ex);
            }
        });

        VBox root = new VBox(12,
                new Label("Mot de passe actuel"), pfAncien,
                new Label("Nouveau mot de passe"), pfNouveau,
                btnSave);
        root.setPadding(new Insets(20));
        root.setPrefWidth(360);
        root.setStyle("-fx-background-color: #FFFFFF;");
        Scene scene = new Scene(root);
        SceneNavigator.appliquerCss(scene);
        dialog.setScene(scene);
        dialog.showAndWait();
    }
}
