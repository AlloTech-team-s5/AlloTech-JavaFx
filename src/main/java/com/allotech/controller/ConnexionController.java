package com.allotech.controller;

import com.allotech.model.Utilisateur;
import com.allotech.service.AuthService;
import com.allotech.util.AlertUtil;
import com.allotech.util.DataAccessException;
import com.allotech.util.UiIcons;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;

/**
 * Controleur de l'ecran de connexion (Figma 01).
 */
public class ConnexionController {

    @FXML private StackPane illustrationContainer;
    @FXML private StackPane iconMail;
    @FXML private StackPane iconLock;
    @FXML private TextField txtEmail;
    @FXML private PasswordField txtMotDePasse;
    @FXML private TextField txtMotDePasseVisible;
    @FXML private Button btnAfficherMdp;
    @FXML private Label lblErreur;

    private final AuthService authService = new AuthService();
    private boolean mdpVisible = false;

    @FXML
    private void initialize() {
        if (illustrationContainer != null) {
            illustrationContainer.getChildren().setAll(UiIcons.createAuthIllustration());
        }
        if (iconMail != null) {
            iconMail.getChildren().setAll(UiIcons.icone(UiIcons.USER, Color.web("#6B6472"), 15));
        }
        if (iconLock != null) {
            iconLock.getChildren().setAll(UiIcons.icone(UiIcons.LOCK, Color.web("#6B6472"), 15));
        }
        if (btnAfficherMdp != null) {
            btnAfficherMdp.setGraphic(UiIcons.icone(UiIcons.EYE, Color.web("#4A4453"), 15));
        }
        txtMotDePasseVisible.textProperty().bindBidirectional(txtMotDePasse.textProperty());
    }

    @FXML
    private void basculerVisibiliteMdp() {
        mdpVisible = !mdpVisible;
        txtMotDePasseVisible.setVisible(mdpVisible);
        txtMotDePasseVisible.setManaged(mdpVisible);
        txtMotDePasse.setVisible(!mdpVisible);
        txtMotDePasse.setManaged(!mdpVisible);
    }

    @FXML
    private void motDePasseOublie() {
        AlertUtil.info("Réinitialisation du mot de passe\n\n"
                + "En environnement local, contactez l'administrateur AlloTech (admin@allotech.ma) "
                + "pour réinitialiser votre accès.");
    }

    @FXML
    private void seConnecter() {
        lblErreur.setText("");
        try {
            Utilisateur u = authService.connecter(txtEmail.getText(), txtMotDePasse.getText());
            SceneNavigator.redirigerApresConnexion(u);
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
