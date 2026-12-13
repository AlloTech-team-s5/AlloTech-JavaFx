package com.allotech.controller;

import com.allotech.model.Utilisateur;
import com.allotech.service.AuthService;
import com.allotech.util.DataAccessException;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

/**
 * Controleur de l'ecran de connexion commun (RF1).
 */
public class ConnexionController {

    @FXML private TextField txtEmail;
    @FXML private PasswordField txtMotDePasse;
    @FXML private Label lblErreur;

    private final AuthService authService = new AuthService();

    @FXML
    private void initialize() {
        lblErreur.setText("");
        txtMotDePasse.setOnAction(e -> seConnecter());
    }

    @FXML
    private void seConnecter() {
        lblErreur.setText("");
        try {
            Utilisateur utilisateur = authService.connecter(txtEmail.getText(), txtMotDePasse.getText());
            SceneNavigator.ouvrirApresConnexion(utilisateur);
        } catch (IllegalArgumentException e) {
            lblErreur.setText(e.getMessage());
        } catch (DataAccessException e) {
            lblErreur.setText(e.getUserMessage());
        }
    }

    @FXML
    private void ouvrirInscription() {
        SceneNavigator.allerVersInscription();
    }
}
