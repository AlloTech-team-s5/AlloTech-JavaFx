package com.allotech.controller;

import com.allotech.model.StatutCompte;
import com.allotech.model.Technicien;
import com.allotech.model.Utilisateur;
import com.allotech.service.AuthService;
import com.allotech.service.Session;
import com.allotech.util.AlertUtil;
import com.allotech.util.AppConfig;
import com.allotech.util.DataAccessException;
import com.allotech.util.FileStorageUtil;
import com.allotech.util.UiIcons;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.FileChooser;

import java.io.File;

/**
 * Controleur de l'ecran Statut du compte Technicien (Figma 09, RF4, RF5, RG3, RG18).
 * N'affiche que la carte correspondant au statut reel du technicien connecte.
 */
public class StatutTechnicienController {

    @FXML private StackPane iconeNotifContainer;
    @FXML private Label lblBadgeNotif;

    @FXML private VBox cardEnAttente;
    @FXML private VBox cardRefuse;
    @FXML private VBox cardRefuseDefinitif;
    @FXML private VBox cardSuspendu;

    @FXML private Label lblMotifRefus;
    @FXML private Label lblSoumissions;
    @FXML private Button btnReuploadCv;
    @FXML private Button btnReuploadPhoto;
    @FXML private Button btnReuploadCin;
    @FXML private Button btnRenvoyerDossier;
    @FXML private Label lblMotifRefusDefinitif;
    @FXML private Label lblFeedback;

    private final AuthService authService = new AuthService();
    private String nouveauCv;
    private String nouvellePhoto;
    private String nouvelleCin;

    @FXML
    private void initialize() {
        if (iconeNotifContainer != null) {
            iconeNotifContainer.getChildren().setAll(UiIcons.icone(UiIcons.BELL, Color.web("#351C4D"), 15));
        }

        Utilisateur u = Session.getUtilisateur();
        if (u != null) {
            SceneNavigator.demarrerNotifications(u, null);
        }

        if (u instanceof Technicien tech) {
            afficherStatut(tech);
        }
    }

    private void afficherStatut(Technicien tech) {
        cacher(cardEnAttente);
        cacher(cardRefuse);
        cacher(cardRefuseDefinitif);
        cacher(cardSuspendu);

        StatutCompte st = tech.getStatutCompte();
        if (st == StatutCompte.EN_ATTENTE) {
            montrer(cardEnAttente);
        } else if (st == StatutCompte.REFUSE) {
            montrer(cardRefuse);
            String motif = tech.getMotifRefus() != null && !tech.getMotifRefus().isEmpty()
                    ? tech.getMotifRefus()
                    : "Merci de vérifier vos documents et de renvoyer votre dossier.";
            lblMotifRefus.setText("Motif du refus : " + motif);
            int max = AppConfig.getInt("technicien.soumissions.max", 3);
            lblSoumissions.setText("Soumission " + tech.getNombreSoumissions() + " / " + max + " maximum");
            btnRenvoyerDossier.setDisable(tech.getNombreSoumissions() >= max);
        } else if (st == StatutCompte.REFUSE_DEFINITIF) {
            montrer(cardRefuseDefinitif);
            String motif = tech.getMotifRefus() != null && !tech.getMotifRefus().isEmpty()
                    ? tech.getMotifRefus()
                    : "Dossier non conforme.";
            lblMotifRefusDefinitif.setText("Motif : " + motif);
        } else if (st == StatutCompte.SUSPENDU) {
            montrer(cardSuspendu);
        }
    }

    private void cacher(VBox box) {
        if (box != null) {
            box.setVisible(false);
            box.setManaged(false);
        }
    }

    private void montrer(VBox box) {
        if (box != null) {
            box.setVisible(true);
            box.setManaged(true);
        }
    }

    @FXML
    private void choisirNouveauCv() {
        File f = choisirFichier("Nouveau CV", "Documents", "*.pdf", "*.doc", "*.docx", "*.png", "*.jpg");
        if (f != null) {
            nouveauCv = FileStorageUtil.sauvegarderFichier(f, "cv");
            btnReuploadCv.setText("CV ✓");
        }
    }

    @FXML
    private void choisirNouvellePhoto() {
        File f = choisirFichier("Nouvelle photo de profil", "Images", "*.png", "*.jpg", "*.jpeg");
        if (f != null) {
            nouvellePhoto = FileStorageUtil.sauvegarderFichier(f, "photos");
            btnReuploadPhoto.setText("Photo ✓");
        }
    }

    @FXML
    private void choisirNouvelleCin() {
        File f = choisirFichier("Nouvelle photo CIN", "Images / PDF", "*.png", "*.jpg", "*.jpeg", "*.pdf");
        if (f != null) {
            nouvelleCin = FileStorageUtil.sauvegarderFichier(f, "cin");
            btnReuploadCin.setText("CIN ✓");
        }
    }

    @FXML
    private void renvoyerDossier() {
        lblFeedback.setText("");
        if (!(Session.getUtilisateur() instanceof Technicien tech)) {
            return;
        }
        try {
            Technicien misAJour = authService.renvoyerDossierTechnicien(
                    tech.getId(), nouveauCv, nouvellePhoto, nouvelleCin);
            Session.connecter(misAJour);
            AlertUtil.succes("Votre dossier a été renvoyé pour vérification.");
            afficherStatut(misAJour);
        } catch (IllegalArgumentException e) {
            lblFeedback.setText(e.getMessage());
        } catch (DataAccessException e) {
            lblFeedback.setText(e.getUserMessage());
        }
    }

    @FXML
    private void ouvrirNotifications() {
        SceneNavigator.afficherFenetreNotifications(Session.getUtilisateur());
    }

    @FXML
    private void seDeconnecter() {
        SceneNavigator.allerVersConnexion();
    }

    private File choisirFichier(String titre, String desc, String... exts) {
        FileChooser fc = new FileChooser();
        fc.setTitle(titre);
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter(desc, exts));
        return fc.showOpenDialog(SceneNavigator.getPrimaryStage());
    }
}
