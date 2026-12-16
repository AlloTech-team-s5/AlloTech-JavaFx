package com.allotech.controller;

import com.allotech.model.Reclamation;
import com.allotech.model.StatutReclamation;
import com.allotech.service.ReclamationService;
import com.allotech.util.AlertUtil;
import com.allotech.util.DataAccessException;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Controleur de traitement des reclamations clients par l'administrateur (RF34, RG12).
 */
public class ReclamationsAdminController {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @FXML private ComboBox<StatutReclamation> cmbFiltreStatut;
    @FXML private ListView<Reclamation> listReclamations;
    @FXML private VBox blocDetail;
    @FXML private Label lblClient;
    @FXML private Label lblTechnicien;
    @FXML private Label lblStatut;
    @FXML private Label lblMotif;
    @FXML private Label lblDescription;
    @FXML private Label lblDecision;
    @FXML private ListView<String> listPreuves;
    @FXML private TextField txtCommentaireAdmin;
    @FXML private Button btnRejeter;
    @FXML private Button btnAvertir;
    @FXML private Button btnSuspendre;

    private final ReclamationService service = new ReclamationService();
    private Reclamation selectionnee;

    @FXML
    private void initialize() {
        cmbFiltreStatut.getItems().add(null);
        cmbFiltreStatut.getItems().addAll(StatutReclamation.values());
        cmbFiltreStatut.setPromptText("Tous les statuts");
        cmbFiltreStatut.valueProperty().addListener((obs, o, n) -> rafraichir());

        listReclamations.setPlaceholder(new Label("Aucune réclamation enregistrée."));
        listPreuves.setPlaceholder(new Label("Aucun message ou devis enregistré entre ces deux comptes."));

        listReclamations.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Reclamation r, boolean empty) {
                super.updateItem(r, empty);
                if (empty || r == null) {
                    setGraphic(null);
                    return;
                }
                Label titre = new Label("#" + r.getId() + " • " + r.getTechnicienNom() + " (" + r.getStatut().name() + ")");
                titre.setStyle("-fx-font-weight: bold; -fx-text-fill: #351C4D;");
                Label sub = new Label("Plaignant : " + r.getClientNom() + " — " + r.getMotif());
                sub.setStyle("-fx-text-fill: #6B6472; -fx-font-size: 11.5px;");
                setGraphic(new VBox(3, titre, sub));
            }
        });

        listReclamations.getSelectionModel().selectedItemProperty().addListener((obs, o, n) -> afficherDetail(n));
        rafraichir();
    }

    @FXML
    public void rafraichir() {
        try {
            List<Reclamation> liste = service.listerParStatut(cmbFiltreStatut.getValue());
            listReclamations.getItems().setAll(liste);
            if (!liste.isEmpty()) {
                listReclamations.getSelectionModel().selectFirst();
            } else {
                afficherDetail(null);
            }
        } catch (DataAccessException e) {
            AlertUtil.erreur(e);
        }
    }

    private void afficherDetail(Reclamation r) {
        this.selectionnee = r;
        boolean visible = r != null;
        blocDetail.setVisible(visible);
        blocDetail.setManaged(visible);
        if (r == null) {
            return;
        }

        lblClient.setText("Client plaignant : " + r.getClientNom());
        lblTechnicien.setText("Technicien visé : " + r.getTechnicienNom());
        String dateStr = r.getDateReclamation() != null ? " • " + r.getDateReclamation().format(FMT) : "";
        lblStatut.setText("Statut : " + r.getStatut().getLibelle() + dateStr);
        lblMotif.setText("Motif : " + r.getMotif());
        lblDescription.setText(r.getDescription() != null && !r.getDescription().isBlank()
                ? r.getDescription()
                : "Aucune description complémentaire.");
        lblDecision.setText(r.getDecision() != null ? "Décision : " + r.getDecision() : "En attente de décision");

        listPreuves.getItems().setAll(service.chargerPreuvesChatEtDevis(r.getClientId(), r.getTechnicienId()));

        boolean enAttente = r.getStatut() == StatutReclamation.EN_ATTENTE;
        btnRejeter.setDisable(!enAttente);
        btnAvertir.setDisable(!enAttente);
        btnSuspendre.setDisable(!enAttente);
        txtCommentaireAdmin.clear();
    }

    @FXML
    private void rejeter() {
        if (selectionnee == null) {
            return;
        }
        try {
            service.rejeter(selectionnee.getId(), P6Context.adminId());
            AlertUtil.info("Réclamation rejetée.");
            rafraichir();
        } catch (RuntimeException e) {
            AlertUtil.erreur(e.getMessage());
        }
    }

    @FXML
    private void avertir() {
        if (selectionnee == null) {
            return;
        }
        try {
            service.avertir(selectionnee.getId(), P6Context.adminId(), txtCommentaireAdmin.getText());
            AlertUtil.succes("Un avertissement a été enregistré et notifié au technicien.");
            rafraichir();
        } catch (RuntimeException e) {
            AlertUtil.erreur(e.getMessage());
        }
    }

    @FXML
    private void suspendre() {
        if (selectionnee == null) {
            return;
        }
        if (!AlertUtil.confirmer("Suspendre le compte de " + selectionnee.getTechnicienNom()
                + " ? La suspension reste réversible depuis la gestion des utilisateurs.")) {
            return;
        }
        try {
            service.suspendreTechnicien(selectionnee.getId(), P6Context.adminId(), txtCommentaireAdmin.getText());
            AlertUtil.succes("Le technicien a été suspendu et la réclamation marquée comme traitée.");
            rafraichir();
        } catch (RuntimeException e) {
            AlertUtil.erreur(e.getMessage());
        }
    }
}
