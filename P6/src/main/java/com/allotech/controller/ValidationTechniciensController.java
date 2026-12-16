package com.allotech.controller;

import com.allotech.model.DossierTechnicien;
import com.allotech.model.StatutCompte;
import com.allotech.service.ValidationTechnicienService;
import com.allotech.util.AlertUtil;
import com.allotech.util.DataAccessException;
import com.allotech.util.FileStorageUtil;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;

import java.nio.file.Path;
import java.util.List;

/**
 * Controleur de validation des dossiers techniciens et consultation CIN/CV (RF31, RF32, RF33, RG2, RG3, RG18).
 */
public class ValidationTechniciensController {

    @FXML private ListView<DossierTechnicien> listDossiers;
    @FXML private VBox blocDetail;
    @FXML private Label lblNomTech;
    @FXML private Label lblContactTech;
    @FXML private Label lblMetierExpTech;
    @FXML private Label lblSoumissions;
    @FXML private Label lblCinNumero;
    @FXML private ImageView imgCin;
    @FXML private Label lblCinInfo;
    @FXML private Label lblCvNom;
    @FXML private Button btnOuvrirCv;
    @FXML private TextArea txtMotifRefus;

    private final ValidationTechnicienService service = new ValidationTechnicienService();
    private DossierTechnicien selectionne;

    @FXML
    private void initialize() {
        listDossiers.setPlaceholder(new Label("Aucun dossier en attente de vérification."));
        listDossiers.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(DossierTechnicien d, boolean empty) {
                super.updateItem(d, empty);
                if (empty || d == null) {
                    setGraphic(null);
                    setText(null);
                    return;
                }
                Label n = new Label(d.getNomComplet());
                n.setStyle("-fx-font-weight: bold; -fx-text-fill: #351C4D;");
                Label m = new Label(d.getCategorieNom() + " • " + (d.getVille() != null ? d.getVille() : "—")
                        + " (" + d.getNombreSoumissions() + "/3)");
                m.setStyle("-fx-text-fill: #6B6472; -fx-font-size: 11.5px;");
                setGraphic(new VBox(2, n, m));
            }
        });

        listDossiers.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> afficherDetail(newV));
        rafraichir();
    }

    @FXML
    public void rafraichir() {
        try {
            List<DossierTechnicien> dossiers = service.listerDossiersEnAttente();
            listDossiers.getItems().setAll(dossiers);
            if (!dossiers.isEmpty()) {
                listDossiers.getSelectionModel().selectFirst();
            } else {
                afficherDetail(null);
            }
        } catch (DataAccessException e) {
            AlertUtil.erreur(e);
        }
    }

    private void afficherDetail(DossierTechnicien d) {
        this.selectionne = d;
        boolean visible = d != null;
        blocDetail.setVisible(visible);
        blocDetail.setManaged(visible);
        if (d == null) {
            return;
        }

        lblNomTech.setText(d.getNomComplet());
        lblContactTech.setText("Contact : " + d.getEmail()
                + (d.getTelephone() != null ? " • " + d.getTelephone() : ""));
        lblMetierExpTech.setText("Catégorie : " + d.getCategorieNom()
                + " • Ville : " + (d.getVille() != null ? d.getVille() : "—")
                + (d.getExperience() != null ? "\nExpérience : " + d.getExperience() : ""));
        lblSoumissions.setText("Soumission " + d.getNombreSoumissions() + " / " + service.getMaxSoumissions());
        lblCinNumero.setText("CIN : " + d.getCin() + " (Visible uniquement par l'administrateur)");

        if (FileStorageUtil.existe(d.getPhotoCin())) {
            Path p = FileStorageUtil.resoudre(d.getPhotoCin());
            imgCin.setImage(new Image(p.toUri().toString(), 280, 150, true, true));
            lblCinInfo.setText("Aperçu CIN chargé : " + FileStorageUtil.nomFichier(d.getPhotoCin(), ""));
        } else {
            imgCin.setImage(null);
            lblCinInfo.setText("Fichier CIN référencé : " + (d.getPhotoCin() != null ? d.getPhotoCin() : "non joint"));
        }

        lblCvNom.setText(FileStorageUtil.nomFichier(d.getCv(), "Aucun CV joint"));
        btnOuvrirCv.setDisable(d.getCv() == null || d.getCv().isBlank());
        txtMotifRefus.clear();
    }

    @FXML
    private void ouvrirCv() {
        if (selectionne != null) {
            P6Context.ouvrirFichier(selectionne.getCv());
        }
    }

    @FXML
    private void valider() {
        if (selectionne == null) {
            return;
        }
        try {
            service.validerTechnicien(selectionne.getId());
            AlertUtil.succes("Dossier de " + selectionne.getNomComplet()
                    + " validé ! Son essai gratuit de " + new com.allotech.service.AbonnementService().getDureeEssaiJours()
                    + " jours a démarré.");
            rafraichir();
        } catch (IllegalArgumentException | IllegalStateException e) {
            AlertUtil.erreur(e.getMessage());
        } catch (DataAccessException e) {
            AlertUtil.erreur(e);
        }
    }

    @FXML
    private void refuserPourModification() {
        if (selectionne == null) {
            return;
        }
        try {
            StatutCompte statutApplique = service.refuserPourModification(selectionne.getId(), txtMotifRefus.getText());
            if (statutApplique == StatutCompte.REFUSE_DEFINITIF) {
                AlertUtil.info("Nombre maximal de soumissions atteint : le refus est devenu définitif.");
            } else {
                AlertUtil.succes("Dossier refusé pour modification. Le technicien verra votre motif à sa prochaine connexion.");
            }
            rafraichir();
        } catch (IllegalArgumentException | IllegalStateException e) {
            AlertUtil.erreur(e.getMessage());
        } catch (DataAccessException e) {
            AlertUtil.erreur(e);
        }
    }

    @FXML
    private void refuserDefinitivement() {
        if (selectionne == null) {
            return;
        }
        if (!AlertUtil.confirmer("Refuser définitivement " + selectionne.getNomComplet()
                + " ? Son e-mail et sa CIN seront bloqués définitivement.")) {
            return;
        }
        try {
            service.refuserDefinitivement(selectionne.getId(), txtMotifRefus.getText());
            AlertUtil.info("Dossier refusé définitivement.");
            rafraichir();
        } catch (IllegalArgumentException | IllegalStateException e) {
            AlertUtil.erreur(e.getMessage());
        } catch (DataAccessException e) {
            AlertUtil.erreur(e);
        }
    }
}
