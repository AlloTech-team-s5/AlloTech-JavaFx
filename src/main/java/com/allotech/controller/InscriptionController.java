package com.allotech.controller;

import com.allotech.model.Categorie;
import com.allotech.service.AuthService;
import com.allotech.service.CategorieService;
import com.allotech.util.AlertUtil;
import com.allotech.util.AppConfig;
import com.allotech.util.DataAccessException;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

/**
 * Controleur de l'ecran d'inscription (Client ou Technicien, RF2 et RF3).
 */
public class InscriptionController {

    @FXML private ToggleButton btnRoleClient;
    @FXML private ToggleButton btnRoleTechnicien;

    @FXML private TextField txtNomComplet;
    @FXML private TextField txtEmail;
    @FXML private TextField txtTelephone;
    @FXML private TextField txtVille;
    @FXML private PasswordField txtMotDePasse;
    @FXML private PasswordField txtConfirmation;

    @FXML private VBox blocClient;
    @FXML private TextField txtAdresse;

    @FXML private VBox blocTechnicien;
    @FXML private ComboBox<Categorie> cmbCategorie;
    @FXML private TextField txtCin;
    @FXML private TextArea txtExperience;
    @FXML private Label lblPhotoCin;
    @FXML private Label lblCv;
    @FXML private Label lblPhotoProfil;

    @FXML private Label lblErreur;

    private final AuthService authService = new AuthService();
    private final CategorieService categorieService = new CategorieService();

    private String cheminPhotoCin;
    private String cheminCv;
    private String cheminPhotoProfil;

    @FXML
    private void initialize() {
        lblErreur.setText("");
        try {
            cmbCategorie.getItems().setAll(categorieService.listerActives());
        } catch (DataAccessException e) {
            lblErreur.setText(e.getUserMessage());
        }
        selectionnerClient();
    }

    @FXML
    private void selectionnerClient() {
        btnRoleClient.setSelected(true);
        btnRoleTechnicien.setSelected(false);
        blocClient.setVisible(true);
        blocClient.setManaged(true);
        blocTechnicien.setVisible(false);
        blocTechnicien.setManaged(false);
        lblErreur.setText("");
    }

    @FXML
    private void selectionnerTechnicien() {
        btnRoleClient.setSelected(false);
        btnRoleTechnicien.setSelected(true);
        blocClient.setVisible(false);
        blocClient.setManaged(false);
        blocTechnicien.setVisible(true);
        blocTechnicien.setManaged(true);
        lblErreur.setText("");
    }

    @FXML
    private void choisirPhotoCin() {
        String copie = choisirEtCopierFichier("Sélectionner la photo de la CIN", "cin",
                "Images", "*.png", "*.jpg", "*.jpeg");
        if (copie != null) {
            cheminPhotoCin = copie;
            lblPhotoCin.setText(Paths.get(copie).getFileName().toString());
        }
    }

    @FXML
    private void choisirCv() {
        String copie = choisirEtCopierFichier("Sélectionner votre CV", "cv",
                "Documents PDF / Images", "*.pdf", "*.png", "*.jpg", "*.jpeg");
        if (copie != null) {
            cheminCv = copie;
            lblCv.setText(Paths.get(copie).getFileName().toString());
        }
    }

    @FXML
    private void choisirPhotoProfil() {
        String copie = choisirEtCopierFichier("Sélectionner une photo de profil", "photos",
                "Images", "*.png", "*.jpg", "*.jpeg");
        if (copie != null) {
            cheminPhotoProfil = copie;
            lblPhotoProfil.setText(Paths.get(copie).getFileName().toString());
        }
    }

    @FXML
    private void creerCompte() {
        lblErreur.setText("");
        try {
            if (btnRoleClient.isSelected()) {
                authService.inscrireClient(
                        txtNomComplet.getText(),
                        txtEmail.getText(),
                        txtTelephone.getText(),
                        txtVille.getText(),
                        txtAdresse.getText(),
                        txtMotDePasse.getText(),
                        txtConfirmation.getText());
                AlertUtil.succes("Votre compte client a été créé. Vous pouvez maintenant vous connecter.");
            } else {
                Categorie cat = cmbCategorie.getValue();
                int categorieId = cat != null ? cat.getId() : 0;
                authService.inscrireTechnicien(
                        txtNomComplet.getText(),
                        txtEmail.getText(),
                        txtTelephone.getText(),
                        txtVille.getText(),
                        categorieId,
                        txtCin.getText(),
                        cheminPhotoCin,
                        cheminCv,
                        cheminPhotoProfil,
                        txtExperience.getText(),
                        txtMotDePasse.getText(),
                        txtConfirmation.getText());
                AlertUtil.succes("Votre dossier technicien a été envoyé. Il est en attente de validation par l'administrateur.");
            }
            SceneNavigator.allerVersConnexion();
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

    private String choisirEtCopierFichier(String titre, String sousDossier, String descFiltre, String... extensions) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle(titre);
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter(descFiltre, extensions));
        File fichier = chooser.showOpenDialog(SceneNavigator.getFenetrePrincipale());
        if (fichier == null) {
            return null;
        }
        try {
            String dossierBase = AppConfig.get("stockage.dossier", "uploads");
            Path destinationDir = Paths.get(dossierBase, sousDossier);
            Files.createDirectories(destinationDir);
            String nomUnique = System.currentTimeMillis() + "_" + fichier.getName().replaceAll("\\s+", "_");
            Path destination = destinationDir.resolve(nomUnique);
            Files.copy(fichier.toPath(), destination, StandardCopyOption.REPLACE_EXISTING);
            return dossierBase + "/" + sousDossier + "/" + nomUnique;
        } catch (IOException | IllegalStateException e) {
            AlertUtil.erreur("Impossible d'enregistrer le fichier : " + e.getMessage());
            return null;
        }
    }
}
