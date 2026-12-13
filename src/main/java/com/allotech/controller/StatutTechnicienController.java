package com.allotech.controller;

import com.allotech.model.Categorie;
import com.allotech.model.StatutCompte;
import com.allotech.model.Technicien;
import com.allotech.model.Utilisateur;
import com.allotech.service.AuthService;
import com.allotech.service.CategorieService;
import com.allotech.service.Session;
import com.allotech.util.AlertUtil;
import com.allotech.util.AppConfig;
import com.allotech.util.DataAccessException;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

/**
 * Controleur des ecrans de statut technicien / compte bloque (RF4, RF5, RG3, RG13, RG18).
 */
public class StatutTechnicienController {

    @FXML private Label lblBadgeStatut;
    @FXML private Label lblTitreStatut;
    @FXML private Label lblDescription;

    @FXML private VBox blocMotifRefus;
    @FXML private Label lblMotifRefus;

    @FXML private VBox blocResoumission;
    @FXML private Label lblSoumissions;
    @FXML private ComboBox<Categorie> cmbCategorie;
    @FXML private TextArea txtExperience;
    @FXML private Label lblPhotoCin;
    @FXML private Label lblCv;
    @FXML private Label lblPhotoProfil;
    @FXML private Button btnRenvoyer;
    @FXML private Label lblErreur;

    private final AuthService authService = new AuthService();
    private final CategorieService categorieService = new CategorieService();

    private Technicien technicien;
    private String cheminPhotoCin;
    private String cheminCv;
    private String cheminPhotoProfil;

    @FXML
    private void initialize() {
        lblErreur.setText("");
        Utilisateur u = Session.getUtilisateur();
        if (u == null) {
            SceneNavigator.allerVersConnexion();
            return;
        }

        if (u.getStatutCompte() == StatutCompte.SUSPENDU) {
            afficherSuspendu();
            return;
        }

        if (!(u instanceof Technicien t)) {
            SceneNavigator.allerVersConnexion();
            return;
        }

        this.technicien = t;
        switch (t.getStatutCompte()) {
            case EN_ATTENTE -> afficherEnAttente();
            case REFUSE -> afficherRefuse();
            case REFUSE_DEFINITIF -> afficherRefuseDefinitif();
            default -> SceneNavigator.ouvrirApresConnexion(t);
        }
    }

    private void afficherEnAttente() {
        lblBadgeStatut.setText("EN_ATTENTE");
        lblBadgeStatut.getStyleClass().setAll("badge-statut", "badge-attente");
        lblTitreStatut.setText("Votre dossier est en cours de vérification par l'administrateur.");
        lblDescription.setText("Vous aurez accès à votre espace technicien dès que votre CV, votre photo et votre CIN auront été validés. Aucune autre page n'est accessible pour le moment.");
        masquerBloc(blocMotifRefus);
        masquerBloc(blocResoumission);
    }

    private void afficherRefuse() {
        lblBadgeStatut.setText("REFUSE — À MODIFIER");
        lblBadgeStatut.getStyleClass().setAll("badge-statut", "badge-attente");
        lblTitreStatut.setText("Votre dossier a été refusé pour modification.");
        lblDescription.setText("Corrigez les éléments demandés puis renvoyez votre dossier pour une nouvelle vérification.");

        afficherBloc(blocMotifRefus);
        lblMotifRefus.setText(technicien.getMotifRefus() != null
                ? technicien.getMotifRefus()
                : "Aucun motif précisé.");

        int max = authService.getMaxSoumissions();
        lblSoumissions.setText("Soumission " + technicien.getNombreSoumissions() + " / " + max + " maximum");

        if (technicien.getNombreSoumissions() >= max) {
            masquerBloc(blocResoumission);
            lblErreur.setText("Vous avez atteint le nombre maximal de soumissions (" + max + ").");
            return;
        }

        afficherBloc(blocResoumission);
        try {
            cmbCategorie.getItems().setAll(categorieService.listerActives());
            cmbCategorie.getItems().stream()
                    .filter(c -> c.getId() == technicien.getCategorieId())
                    .findFirst()
                    .ifPresent(cmbCategorie::setValue);
        } catch (DataAccessException e) {
            lblErreur.setText(e.getUserMessage());
        }

        cheminPhotoCin = technicien.getPhotoCin();
        cheminCv = technicien.getCv();
        cheminPhotoProfil = technicien.getPhoto();
        txtExperience.setText(technicien.getExperience() != null ? technicien.getExperience() : "");
        lblPhotoCin.setText(nomFichier(cheminPhotoCin, "Aucun fichier"));
        lblCv.setText(nomFichier(cheminCv, "Aucun fichier"));
        lblPhotoProfil.setText(nomFichier(cheminPhotoProfil, "Aucun fichier"));
    }

    private void afficherRefuseDefinitif() {
        lblBadgeStatut.setText("REFUSE_DEFINITIF");
        lblBadgeStatut.getStyleClass().setAll("badge-statut", "badge-refuse");
        lblTitreStatut.setText("Votre dossier a été refusé définitivement.");
        lblDescription.setText("Aucun renvoi n'est possible. Votre adresse e-mail et votre CIN restent bloquées pour toute nouvelle inscription.");
        afficherBloc(blocMotifRefus);
        lblMotifRefus.setText(technicien.getMotifRefus() != null
                ? technicien.getMotifRefus()
                : "Dossier non conforme.");
        masquerBloc(blocResoumission);
    }

    private void afficherSuspendu() {
        lblBadgeStatut.setText("SUSPENDU");
        lblBadgeStatut.getStyleClass().setAll("badge-statut", "badge-refuse");
        lblTitreStatut.setText("Compte suspendu");
        lblDescription.setText("Votre compte a été suspendu par l'administrateur. L'accès aux autres pages est bloqué jusqu'à réactivation.");
        masquerBloc(blocMotifRefus);
        masquerBloc(blocResoumission);
    }

    @FXML
    private void choisirPhotoCin() {
        String copie = choisirEtCopierFichier("Nouvelle photo de la CIN", "cin",
                "Images", "*.png", "*.jpg", "*.jpeg");
        if (copie != null) {
            cheminPhotoCin = copie;
            lblPhotoCin.setText(Paths.get(copie).getFileName().toString());
        }
    }

    @FXML
    private void choisirCv() {
        String copie = choisirEtCopierFichier("Nouveau CV", "cv",
                "Documents PDF / Images", "*.pdf", "*.png", "*.jpg", "*.jpeg");
        if (copie != null) {
            cheminCv = copie;
            lblCv.setText(Paths.get(copie).getFileName().toString());
        }
    }

    @FXML
    private void choisirPhotoProfil() {
        String copie = choisirEtCopierFichier("Nouvelle photo de profil", "photos",
                "Images", "*.png", "*.jpg", "*.jpeg");
        if (copie != null) {
            cheminPhotoProfil = copie;
            lblPhotoProfil.setText(Paths.get(copie).getFileName().toString());
        }
    }

    @FXML
    private void renvoyerDossier() {
        lblErreur.setText("");
        if (technicien == null) {
            return;
        }
        try {
            Categorie cat = cmbCategorie.getValue();
            int categorieId = cat != null ? cat.getId() : 0;
            Technicien maj = authService.renvoyerDossierTechnicien(
                    technicien.getId(),
                    categorieId,
                    cheminPhotoCin,
                    cheminCv,
                    cheminPhotoProfil,
                    txtExperience.getText());
            AlertUtil.succes("Votre dossier a été renvoyé pour vérification.");
            SceneNavigator.ouvrirApresConnexion(maj);
        } catch (IllegalArgumentException e) {
            lblErreur.setText(e.getMessage());
        } catch (DataAccessException e) {
            lblErreur.setText(e.getUserMessage());
        }
    }

    @FXML
    private void seDeconnecter() {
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

    private static String nomFichier(String chemin, String defaut) {
        if (chemin == null || chemin.isBlank()) {
            return defaut;
        }
        return Paths.get(chemin).getFileName().toString();
    }

    private static void afficherBloc(VBox bloc) {
        bloc.setVisible(true);
        bloc.setManaged(true);
    }

    private static void masquerBloc(VBox bloc) {
        bloc.setVisible(false);
        bloc.setManaged(false);
    }
}
