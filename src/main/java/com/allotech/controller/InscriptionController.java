package com.allotech.controller;

import com.allotech.model.Categorie;
import com.allotech.model.Client;
import com.allotech.model.Technicien;
import com.allotech.service.AuthService;
import com.allotech.service.CategorieService;
import com.allotech.util.AlertUtil;
import com.allotech.util.DataAccessException;
import com.allotech.util.FileStorageUtil;
import com.allotech.util.UiIcons;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

import java.io.File;

/**
 * Controleur de l'ecran d'inscription Client / Technicien (Figma 02A & 02B).
 */
public class InscriptionController {

    @FXML private StackPane illustrationContainer;
    @FXML private Button btnTabClient;
    @FXML private Button btnTabTechnicien;
    @FXML private TextField txtNomComplet;
    @FXML private TextField txtEmail;
    @FXML private TextField txtTelephone;
    @FXML private TextField txtVille;
    @FXML private PasswordField txtMotDePasse;

    // Champs specifiques Client
    @FXML private VBox boxClient;
    @FXML private TextField txtAdresse;

    // Champs specifiques Technicien
    @FXML private VBox boxTechnicien;
    @FXML private ComboBox<Categorie> cmbCategorie;
    @FXML private TextField txtExperience;
    @FXML private TextField txtCin;
    @FXML private HBox boxUploads;
    @FXML private Button btnUploadCv;
    @FXML private Button btnUploadPhoto;
    @FXML private Button btnUploadCin;
    @FXML private Label lblNoteCin;

    @FXML private Label lblErreur;
    @FXML private Button btnValider;

    private final AuthService authService = new AuthService();
    private final CategorieService categorieService = new CategorieService();

    private boolean modeTechnicien = true;
    private String cheminCv;
    private String cheminPhoto;
    private String cheminCin;

    @FXML
    private void initialize() {
        if (illustrationContainer != null) {
            illustrationContainer.getChildren().setAll(UiIcons.createAuthIllustration());
        }
        try {
            cmbCategorie.setItems(FXCollections.observableArrayList(categorieService.listerActives()));
        } catch (DataAccessException e) {
            lblErreur.setText(e.getUserMessage());
        }
        activerModeTechnicien();
    }

    @FXML
    private void activerModeClient() {
        modeTechnicien = false;
        btnTabClient.getStyleClass().remove("segment-inactif");
        btnTabClient.getStyleClass().add("segment-actif");
        btnTabTechnicien.getStyleClass().remove("segment-actif");
        btnTabTechnicien.getStyleClass().add("segment-inactif");

        boxClient.setVisible(true);
        boxClient.setManaged(true);
        boxTechnicien.setVisible(false);
        boxTechnicien.setManaged(false);
        btnValider.setText("Créer mon compte Client");
        lblErreur.setText("");
    }

    @FXML
    private void activerModeTechnicien() {
        modeTechnicien = true;
        btnTabTechnicien.getStyleClass().remove("segment-inactif");
        btnTabTechnicien.getStyleClass().add("segment-actif");
        btnTabClient.getStyleClass().remove("segment-actif");
        btnTabClient.getStyleClass().add("segment-inactif");

        boxClient.setVisible(false);
        boxClient.setManaged(false);
        boxTechnicien.setVisible(true);
        boxTechnicien.setManaged(true);
        btnValider.setText("Créer mon dossier Technicien");
        lblErreur.setText("");
    }

    @FXML
    private void choisirCv() {
        File f = choisirFichier("Sélectionner votre CV", "Documents", "*.pdf", "*.doc", "*.docx", "*.png", "*.jpg");
        if (f != null) {
            cheminCv = FileStorageUtil.sauvegarderFichier(f, "cv");
            btnUploadCv.setText("CV ✓");
        }
    }

    @FXML
    private void choisirPhoto() {
        File f = choisirFichier("Sélectionner votre photo de profil", "Images", "*.png", "*.jpg", "*.jpeg");
        if (f != null) {
            cheminPhoto = FileStorageUtil.sauvegarderFichier(f, "photos");
            btnUploadPhoto.setText("Photo ✓");
        }
    }

    @FXML
    private void choisirCin() {
        File f = choisirFichier("Sélectionner la photo de la CIN", "Images / PDF", "*.png", "*.jpg", "*.jpeg", "*.pdf");
        if (f != null) {
            cheminCin = FileStorageUtil.sauvegarderFichier(f, "cin");
            btnUploadCin.setText("CIN ✓");
        }
    }

    @FXML
    private void creerCompte() {
        lblErreur.setText("");
        try {
            if (!modeTechnicien) {
                Client c = authService.inscrireClient(
                        txtNomComplet.getText(),
                        txtEmail.getText(),
                        txtTelephone.getText(),
                        txtVille.getText(),
                        txtAdresse.getText(),
                        txtMotDePasse.getText(),
                        cheminPhoto
                );
                AlertUtil.succes("Compte client créé avec succès ! Bienvenue " + c.getNomComplet() + ".");
                SceneNavigator.redirigerApresConnexion(c);
            } else {
                Categorie cat = cmbCategorie.getSelectionModel().getSelectedItem();
                int catId = cat != null ? cat.getId() : 0;
                Technicien t = authService.inscrireTechnicien(
                        txtNomComplet.getText(),
                        txtEmail.getText(),
                        txtTelephone.getText(),
                        txtVille.getText(),
                        catId,
                        txtExperience.getText(),
                        txtCin.getText(),
                        cheminCin,
                        cheminCv,
                        cheminPhoto,
                        txtMotDePasse.getText()
                );
                AlertUtil.succes("Dossier technicien déposé !\nVotre compte est en attente de vérification par l'administrateur.");
                SceneNavigator.redirigerApresConnexion(t);
            }
        } catch (IllegalArgumentException e) {
            lblErreur.setText(e.getMessage());
        } catch (DataAccessException e) {
            lblErreur.setText(e.getUserMessage());
        }
    }

    @FXML
    private void retourConnexion() {
        SceneNavigator.allerVersConnexion();
    }

    private File choisirFichier(String titre, String desc, String... exts) {
        FileChooser fc = new FileChooser();
        fc.setTitle(titre);
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter(desc, exts));
        return fc.showOpenDialog(SceneNavigator.getPrimaryStage());
    }
}
