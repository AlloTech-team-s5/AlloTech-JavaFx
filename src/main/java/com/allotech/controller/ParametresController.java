package com.allotech.controller;

import com.allotech.model.Client;
import com.allotech.model.Role;
import com.allotech.model.Utilisateur;
import com.allotech.service.AuthService;
import com.allotech.service.Session;
import com.allotech.util.AlertUtil;
import com.allotech.util.AppConfig;
import com.allotech.util.DataAccessException;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

/**
 * Controleur de la page Parametres du compte (RF6, RF7).
 */
public class ParametresController {

    @FXML private TextField txtNomComplet;
    @FXML private TextField txtEmail;
    @FXML private TextField txtTelephone;
    @FXML private TextField txtVille;
    @FXML private VBox blocAdresse;
    @FXML private TextField txtAdresse;
    @FXML private Label lblPhotoProfil;

    @FXML private PasswordField pwdAncien;
    @FXML private PasswordField pwdNouveau;
    @FXML private PasswordField pwdConfirmation;

    @FXML private VBox blocSuppression;
    @FXML private PasswordField pwdSuppression;
    @FXML private Label lblMessage;

    private final AuthService authService = new AuthService();
    private String cheminPhoto;

    @FXML
    private void initialize() {
        lblMessage.setText("");
        Utilisateur u = Session.getUtilisateur();
        if (u == null) {
            return;
        }

        txtNomComplet.setText(u.getNomComplet());
        txtEmail.setText(u.getEmail());
        txtTelephone.setText(u.getTelephone() != null ? u.getTelephone() : "");
        txtVille.setText(u.getVille() != null ? u.getVille() : "");
        cheminPhoto = u.getPhoto();
        lblPhotoProfil.setText(cheminPhoto != null && !cheminPhoto.isBlank()
                ? Paths.get(cheminPhoto).getFileName().toString()
                : "Aucune photo");

        boolean estClient = u.getRole() == Role.CLIENT;
        blocAdresse.setVisible(estClient);
        blocAdresse.setManaged(estClient);
        blocSuppression.setVisible(estClient);
        blocSuppression.setManaged(estClient);

        if (u instanceof Client c) {
            txtAdresse.setText(c.getAdresse() != null ? c.getAdresse() : "");
        }
    }

    @FXML
    private void choisirPhotoProfil() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Choisir une photo de profil");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg"));
        File fichier = chooser.showOpenDialog(SceneNavigator.getFenetrePrincipale());
        if (fichier == null) {
            return;
        }
        try {
            String dossierBase = AppConfig.get("stockage.dossier", "uploads");
            Path destinationDir = Paths.get(dossierBase, "photos");
            Files.createDirectories(destinationDir);
            String nomUnique = System.currentTimeMillis() + "_" + fichier.getName().replaceAll("\\s+", "_");
            Path destination = destinationDir.resolve(nomUnique);
            Files.copy(fichier.toPath(), destination, StandardCopyOption.REPLACE_EXISTING);
            cheminPhoto = dossierBase + "/photos/" + nomUnique;
            lblPhotoProfil.setText(nomUnique);
        } catch (IOException | IllegalStateException e) {
            AlertUtil.erreur("Impossible d'enregistrer la photo : " + e.getMessage());
        }
    }

    @FXML
    private void enregistrerProfil() {
        Utilisateur u = Session.getUtilisateur();
        if (u == null) {
            return;
        }
        try {
            authService.modifierProfil(
                    u.getId(),
                    txtNomComplet.getText(),
                    txtTelephone.getText(),
                    txtVille.getText(),
                    txtAdresse.getText(),
                    cheminPhoto);
            afficherSucces("Informations personnelles mises à jour.");
        } catch (IllegalArgumentException e) {
            AlertUtil.erreur(e.getMessage());
        } catch (DataAccessException e) {
            AlertUtil.erreur(e);
        }
    }

    @FXML
    private void changerMotDePasse() {
        Utilisateur u = Session.getUtilisateur();
        if (u == null) {
            return;
        }
        try {
            authService.changerMotDePasse(
                    u.getId(),
                    pwdAncien.getText(),
                    pwdNouveau.getText(),
                    pwdConfirmation.getText());
            pwdAncien.clear();
            pwdNouveau.clear();
            pwdConfirmation.clear();
            afficherSucces("Mot de passe modifié avec succès.");
        } catch (IllegalArgumentException e) {
            AlertUtil.erreur(e.getMessage());
        } catch (DataAccessException e) {
            AlertUtil.erreur(e);
        }
    }

    @FXML
    private void supprimerCompte() {
        Utilisateur u = Session.getUtilisateur();
        if (u == null) {
            return;
        }
        if (!AlertUtil.confirmer("Voulez-vous vraiment supprimer définitivement votre compte client ?")) {
            return;
        }
        try {
            authService.supprimerCompteClient(u.getId(), pwdSuppression.getText());
            AlertUtil.info("Votre compte a été supprimé.");
            SceneNavigator.allerVersConnexion();
        } catch (IllegalArgumentException e) {
            AlertUtil.erreur(e.getMessage());
        } catch (DataAccessException e) {
            AlertUtil.erreur(e);
        }
    }

    private void afficherSucces(String message) {
        lblMessage.setStyle("-fx-text-fill: #16A34A; -fx-font-weight: bold;");
        lblMessage.setText(message);
    }
}
