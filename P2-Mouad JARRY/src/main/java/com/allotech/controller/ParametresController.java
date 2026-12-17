package com.allotech.controller;

import com.allotech.model.Client;
import com.allotech.model.Role;
import com.allotech.model.Utilisateur;
import com.allotech.service.AuthService;
import com.allotech.service.Session;
import com.allotech.util.AlertUtil;
import com.allotech.util.DataAccessException;
import com.allotech.util.FileStorageUtil;
import com.allotech.util.UiIcons;
import com.allotech.util.Validator;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import javafx.stage.FileChooser;

import java.io.File;

/**
 * Controleur commun des ecrans Parametres Client (Figma 12) et Parametres Technicien (Figma 08).
 */
public class ParametresController {

    @FXML private StackPane avatarPreviewContainer;
    @FXML private TextField txtNomComplet;
    @FXML private TextField txtTelephone;
    @FXML private TextField txtAdresse;
    @FXML private TextField txtVille;

    @FXML private PasswordField txtAncienMdp;
    @FXML private PasswordField txtNouveauMdp;
    @FXML private Label lblFeedback;
    @FXML private Button btnSupprimerCompte;

    private final AuthService authService = new AuthService();
    private String nouvellePhoto;

    @FXML
    private void initialize() {
        Utilisateur u = Session.getUtilisateur();
        if (u == null) {
            return;
        }
        nouvellePhoto = u.getPhoto();
        if (txtNomComplet != null) txtNomComplet.setText(u.getNomComplet());
        if (txtTelephone != null) txtTelephone.setText(u.getTelephone());
        if (txtVille != null) txtVille.setText(u.getVille());
        if (txtAdresse != null && u instanceof Client c) {
            txtAdresse.setText(c.getAdresse() != null ? c.getAdresse() : "");
        }
        if (btnSupprimerCompte != null) {
            boolean estClient = u.getRole() == Role.CLIENT;
            btnSupprimerCompte.setVisible(estClient);
            btnSupprimerCompte.setManaged(estClient);
        }
        rafraichirAvatar();
    }

    private void rafraichirAvatar() {
        Utilisateur u = Session.getUtilisateur();
        if (avatarPreviewContainer != null && u != null) {
            avatarPreviewContainer.getChildren().setAll(
                    UiIcons.createAvatarNode(nouvellePhoto, u.getNomComplet(), 42));
        }
    }

    @FXML
    private void modifierPhoto() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Choisir une nouvelle photo de profil");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg"));
        File f = fc.showOpenDialog(SceneNavigator.getPrimaryStage());
        if (f != null) {
            nouvellePhoto = FileStorageUtil.sauvegarderFichier(f, "photos");
            rafraichirAvatar();
        }
    }

    @FXML
    private void enregistrer() {
        if (lblFeedback != null) {
            lblFeedback.setText("");
        }
        Utilisateur u = Session.getUtilisateur();
        if (u == null) {
            return;
        }
        try {
            Utilisateur misAJour;
            if (u.getRole() == Role.CLIENT) {
                misAJour = authService.modifierCompteClient(
                        u.getId(),
                        txtNomComplet.getText(),
                        txtTelephone.getText(),
                        txtVille.getText(),
                        txtAdresse != null ? txtAdresse.getText() : "",
                        nouvellePhoto
                );
            } else {
                String ville = txtVille != null ? txtVille.getText() : u.getVille();
                misAJour = authService.modifierCompteBase(
                        u.getId(),
                        txtNomComplet.getText(),
                        txtTelephone.getText(),
                        ville,
                        nouvellePhoto
                );
            }

            if (Validator.estNonVide(txtAncienMdp.getText()) || Validator.estNonVide(txtNouveauMdp.getText())) {
                authService.changerMotDePasse(u.getId(), txtAncienMdp.getText(), txtNouveauMdp.getText());
                txtAncienMdp.clear();
                txtNouveauMdp.clear();
            }

            Session.connecter(misAJour);
            SceneNavigator.rafraichirShellUtilisateur();
            AlertUtil.succes("Vos paramètres ont été enregistrés.");
        } catch (IllegalArgumentException e) {
            AlertUtil.erreur(e.getMessage());
        } catch (DataAccessException e) {
            AlertUtil.erreur(e);
        }
    }

    @FXML
    private void supprimerMonCompte() {
        Utilisateur u = Session.getUtilisateur();
        if (u == null || u.getRole() != Role.CLIENT) {
            return;
        }
        if (!AlertUtil.confirmer("Voulez-vous vraiment supprimer définitivement votre compte Client ? "
                + "Toutes vos demandes et avis seront supprimés.")) {
            return;
        }
        try {
            authService.supprimerCompteClient(u.getId());
            AlertUtil.info("Votre compte a été supprimé.");
            SceneNavigator.allerVersConnexion();
        } catch (IllegalArgumentException e) {
            AlertUtil.erreur(e.getMessage());
        } catch (DataAccessException e) {
            AlertUtil.erreur(e);
        }
    }
}
