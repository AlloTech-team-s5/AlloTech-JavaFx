package com.allotech.controller;

import com.allotech.model.StatutCompte;
import com.allotech.model.Technicien;
import com.allotech.service.ValidationTechnicienService;
import com.allotech.util.AlertUtil;
import com.allotech.util.DataAccessException;
import com.allotech.util.FileStorageUtil;
import com.allotech.util.UiIcons;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.nio.file.Path;
import java.util.List;

/**
 * Controleur de l'ecran "Techniciens a valider" (Figma 15A, RF31-RF33).
 */
public class ValidationTechniciensController {

    @FXML private VBox listeDossiersBox;
    @FXML private StackPane avatarDetailContainer;
    @FXML private Label lblNomDetail;
    @FXML private Label lblContactDetail;
    @FXML private Label lblMetaDetail;
    @FXML private Label lblSoumission;
    @FXML private Label lblCinTexte;
    @FXML private StackPane cinPreviewContainer;
    @FXML private TextArea txtMotifRefus;
    @FXML private Button btnTelechargerCv;
    @FXML private Button btnValider;
    @FXML private Button btnRefuserModif;
    @FXML private Button btnRefuserDef;

    private final ValidationTechnicienService service = new ValidationTechnicienService();
    private List<Technicien> dossiers;
    private Technicien selectionne;

    @FXML
    private void initialize() {
        rafraichir();
    }

    private void rafraichir() {
        try {
            dossiers = service.listerTechniciensAValider();
            listeDossiersBox.getChildren().clear();

            if (dossiers.isEmpty()) {
                Label l = new Label("Aucun dossier en attente de validation.");
                l.getStyleClass().add("texte-secondaire");
                listeDossiersBox.getChildren().add(l);
                selectionne = null;
                afficherDetail(null);
                return;
            }

            if (selectionne != null) {
                int idSel = selectionne.getId();
                selectionne = dossiers.stream().filter(t -> t.getId() == idSel).findFirst().orElse(dossiers.get(0));
            } else {
                selectionne = dossiers.get(0);
            }

            for (Technicien t : dossiers) {
                listeDossiersBox.getChildren().add(creerCarteDossier(t));
            }
            afficherDetail(selectionne);
        } catch (DataAccessException e) {
            AlertUtil.erreur(e);
        }
    }

    private VBox creerCarteDossier(Technicien t) {
        boolean actif = selectionne != null && selectionne.getId() == t.getId();
        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER_LEFT);
        var av = UiIcons.createAvatarNode(t.getPhoto(), t.getNomComplet(), 18);

        VBox txt = new VBox(2);
        Label nom = new Label(t.getNomComplet());
        nom.setStyle("-fx-font-weight: bold; -fx-font-size: 13px;");
        Label meta = new Label(t.getCategorieNom() + " · " + (t.getVille() != null ? t.getVille() : ""));
        meta.getStyleClass().add("texte-secondaire");
        Label st = new Label("EN_ATTENTE");
        st.getStyleClass().add("texte-secondaire");
        txt.getChildren().addAll(nom, meta, st);

        row.getChildren().addAll(av, txt);

        VBox card = new VBox(row);
        card.setPadding(new Insets(12));
        card.setStyle(actif
                ? "-fx-background-color: #F6D5F7; -fx-background-radius: 14px; -fx-cursor: hand;"
                : "-fx-background-color: #DFDFE4; -fx-background-radius: 14px; -fx-cursor: hand;");
        card.setOnMouseClicked(e -> {
            selectionne = t;
            rafraichir();
        });
        return card;
    }

    private void afficherDetail(Technicien t) {
        boolean vide = t == null;
        btnTelechargerCv.setDisable(vide);
        btnValider.setDisable(vide);
        btnRefuserModif.setDisable(vide);
        btnRefuserDef.setDisable(vide);

        if (vide) {
            avatarDetailContainer.getChildren().clear();
            lblNomDetail.setText("Aucun dossier sélectionné");
            lblContactDetail.setText("");
            lblMetaDetail.setText("");
            lblSoumission.setText("");
            lblCinTexte.setText("");
            cinPreviewContainer.getChildren().clear();
            return;
        }

        avatarDetailContainer.getChildren().setAll(UiIcons.createAvatarNode(t.getPhoto(), t.getNomComplet(), 26));
        lblNomDetail.setText(t.getNomComplet());
        lblContactDetail.setText("Contact : " + t.getEmail() + " · " + (t.getTelephone() != null ? t.getTelephone() : ""));
        lblMetaDetail.setText("Catégorie : " + t.getCategorieNom()
                + " · Expérience : " + (t.getExperience() != null ? t.getExperience() : "-")
                + " · Ville : " + (t.getVille() != null ? t.getVille() : "-"));
        lblSoumission.setText("Soumission " + t.getNombreSoumissions() + "/3");
        lblCinTexte.setText(t.getNomComplet() + "\nCIN : " + t.getCin());

        cinPreviewContainer.getChildren().clear();
        Image imgCin = FileStorageUtil.chargerImage(t.getPhotoCin(), 220, 86);
        if (imgCin != null && !imgCin.isError()) {
            ImageView iv = new ImageView(imgCin);
            iv.setFitWidth(220);
            iv.setFitHeight(86);
            iv.setPreserveRatio(true);
            cinPreviewContainer.getChildren().add(iv);
        } else {
            Label l = new Label("Fichier CIN : " + (t.getPhotoCin() != null ? t.getPhotoCin() : "non joint"));
            l.getStyleClass().add("texte-secondaire");
            l.setWrapText(true);
            cinPreviewContainer.getChildren().add(l);
        }
    }

    @FXML
    private void consulterCv() {
        if (selectionne == null) {
            return;
        }
        Path p = FileStorageUtil.resoudreChemin(selectionne.getCv());
        if (p != null) {
            SceneNavigator.ouvrirLienExterne(p.toUri().toString());
        } else {
            AlertUtil.info("Chemin du CV enregistré : " + selectionne.getCv());
        }
    }

    @FXML
    private void validerDossier() {
        if (selectionne == null) {
            return;
        }
        try {
            service.validerTechnicien(selectionne.getId());
            AlertUtil.succes("Technicien " + selectionne.getNomComplet()
                    + " approuvé ! Son mois d'essai gratuit a démarré.");
            txtMotifRefus.clear();
            selectionne = null;
            rafraichir();
        } catch (IllegalArgumentException e) {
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
            StatutCompte resultat = service.refuserPourModification(selectionne.getId(), txtMotifRefus.getText());
            AlertUtil.info("Dossier refusé (" + resultat.getLibelle() + ").");
            txtMotifRefus.clear();
            selectionne = null;
            rafraichir();
        } catch (IllegalArgumentException e) {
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
        try {
            service.refuserDefinitivement(selectionne.getId(), txtMotifRefus.getText());
            AlertUtil.info("Dossier refusé définitivement. E-mail et CIN bloqués.");
            txtMotifRefus.clear();
            selectionne = null;
            rafraichir();
        } catch (IllegalArgumentException e) {
            AlertUtil.erreur(e.getMessage());
        } catch (DataAccessException e) {
            AlertUtil.erreur(e);
        }
    }
}
