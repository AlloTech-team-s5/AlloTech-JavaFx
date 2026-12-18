package com.allotech.controller;

import com.allotech.model.Reclamation;
import com.allotech.model.StatutReclamation;
import com.allotech.model.Utilisateur;
import com.allotech.service.ReclamationService;
import com.allotech.service.Session;
import com.allotech.util.AlertUtil;
import com.allotech.util.DataAccessException;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.List;

/**
 * Controleur de l'ecran "Traitement des Réclamations Clients" (Figma 15B, RF34).
 */
public class ReclamationsAdminController {

    @FXML private VBox listeReclamationsBox;
    @FXML private Label lblClientPlaignant;
    @FXML private Label lblTechnicienVise;
    @FXML private Label lblMotif;
    @FXML private Label lblDossierMeta;
    @FXML private VBox preuvesBox;
    @FXML private Button btnRejeter;
    @FXML private Button btnAvertir;
    @FXML private Button btnSuspendre;

    private final ReclamationService service = new ReclamationService();
    private Reclamation selectionnee;

    @FXML
    private void initialize() {
        rafraichir();
    }

    private void rafraichir() {
        try {
            List<Reclamation> toutes = service.listerToutes();
            listeReclamationsBox.getChildren().clear();

            if (toutes.isEmpty()) {
                Label l = new Label("Aucune réclamation enregistrée.");
                l.getStyleClass().add("texte-secondaire");
                listeReclamationsBox.getChildren().add(l);
                selectionnee = null;
                afficherDetail(null);
                return;
            }

            if (selectionnee != null) {
                int idSel = selectionnee.getId();
                selectionnee = toutes.stream().filter(r -> r.getId() == idSel).findFirst().orElse(toutes.get(0));
            } else {
                selectionnee = toutes.get(0);
            }

            for (Reclamation r : toutes) {
                listeReclamationsBox.getChildren().add(creerLigneReclamation(r));
            }
            afficherDetail(selectionnee);
        } catch (DataAccessException e) {
            AlertUtil.erreur(e);
        }
    }

    private HBox creerLigneReclamation(Reclamation r) {
        boolean sel = selectionnee != null && selectionnee.getId() == r.getId();
        HBox row = new HBox(12);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(12, 16, 12, 16));
        row.setStyle(sel
                ? "-fx-background-color: #F6D5F7; -fx-background-radius: 14px; -fx-cursor: hand;"
                : "-fx-background-color: #DFDFE4; -fx-background-radius: 14px; -fx-cursor: hand;");

        Label lblTitre = new Label("#" + r.getId() + " · " + r.getTechnicienNom());
        lblTitre.setStyle("-fx-font-weight: bold; -fx-font-size: 13px;");
        lblTitre.setPrefWidth(180);

        Label lblMotifLigne = new Label(r.getMotif());
        lblMotifLigne.setStyle("-fx-text-fill: #B91C1C; -fx-font-size: 12px;");
        HBox.setHgrow(lblMotifLigne, Priority.ALWAYS);
        lblMotifLigne.setMaxWidth(Double.MAX_VALUE);

        Label lblClient = new Label("Par : " + r.getClientNom());
        lblClient.getStyleClass().add("texte-secondaire");

        Label badge = new Label(r.getStatut().name());
        badge.getStyleClass().add(switch (r.getStatut()) {
            case EN_ATTENTE -> "badge-ambre";
            case TRAITEE -> "badge-vert";
            case REJETEE -> "badge-neutre";
        });

        row.getChildren().addAll(lblTitre, lblMotifLigne, lblClient, badge);
        row.setOnMouseClicked(e -> {
            selectionnee = r;
            rafraichir();
        });
        return row;
    }

    private void afficherDetail(Reclamation r) {
        boolean desactive = r == null || r.getStatut() != StatutReclamation.EN_ATTENTE;
        btnRejeter.setDisable(desactive);
        btnAvertir.setDisable(desactive);
        btnSuspendre.setDisable(desactive);

        preuvesBox.getChildren().clear();
        if (r == null) {
            lblClientPlaignant.setText("Client plaignant : -");
            lblTechnicienVise.setText("Technicien visé : -");
            lblMotif.setText("");
            lblDossierMeta.setText("");
            return;
        }

        lblClientPlaignant.setText("Client plaignant : " + r.getClientNom());
        lblTechnicienVise.setText("Technicien visé : " + r.getTechnicienNom());
        lblMotif.setText("Motif : " + r.getMotif());
        String dec = r.getDecision() != null ? " · Décision : " + r.getDecision() : "";
        lblDossierMeta.setText("Dossier #" + r.getId() + " · " + r.getStatut().name() + dec);

        List<String> preuves = service.chargerPreuvesChat(r.getClientId(), r.getTechnicienId());
        if (preuves.isEmpty()) {
            Label l = new Label(r.getDescription() != null && !r.getDescription().isEmpty()
                    ? r.getDescription()
                    : "Aucun échange de messagerie enregistré entre ces deux utilisateurs.");
            l.setWrapText(true);
            l.getStyleClass().add("texte-secondaire");
            preuvesBox.getChildren().add(l);
        } else {
            for (int i = 0; i < preuves.size(); i++) {
                Label bulle = new Label(preuves.get(i));
                bulle.setWrapText(true);
                bulle.setMaxWidth(Double.MAX_VALUE);
                bulle.setStyle(i % 2 == 0
                        ? "-fx-background-color: #F6D5F7; -fx-background-radius: 12px; -fx-padding: 8px 12px; -fx-font-size: 12px;"
                        : "-fx-background-color: #FFFFFF; -fx-background-radius: 12px; -fx-padding: 8px 12px; -fx-font-size: 12px;");
                preuvesBox.getChildren().add(bulle);
            }
        }
    }

    @FXML
    private void rejeterReclamation() {
        if (selectionnee == null) return;
        Utilisateur admin = Session.getUtilisateur();
        service.rejeter(selectionnee.getId(), admin != null ? admin.getId() : 1);
        AlertUtil.info("Réclamation rejetée.");
        rafraichir();
    }

    @FXML
    private void avertirTechnicien() {
        if (selectionnee == null) return;
        Utilisateur admin = Session.getUtilisateur();
        service.avertirTechnicien(selectionnee.getId(), admin != null ? admin.getId() : 1);
        AlertUtil.succes("Avertissement envoyé au technicien.");
        rafraichir();
    }

    @FXML
    private void suspendreTechnicien() {
        if (selectionnee == null) return;
        if (!AlertUtil.confirmer("Suspendre le compte de " + selectionnee.getTechnicienNom() + " ?")) {
            return;
        }
        Utilisateur admin = Session.getUtilisateur();
        service.suspendreTechnicien(selectionnee.getId(), admin != null ? admin.getId() : 1);
        AlertUtil.succes("Technicien suspendu (réversible depuis Gestion des Utilisateurs).");
        rafraichir();
    }
}
