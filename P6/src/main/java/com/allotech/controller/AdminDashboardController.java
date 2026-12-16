package com.allotech.controller;

import com.allotech.model.DossierTechnicien;
import com.allotech.model.Reclamation;
import com.allotech.model.StatistiquesPlateforme;
import com.allotech.model.StatutCompte;
import com.allotech.model.StatutReclamation;
import com.allotech.service.ReclamationService;
import com.allotech.service.StatistiqueService;
import com.allotech.service.StatistiqueService.Periode;
import com.allotech.service.ValidationTechnicienService;
import com.allotech.util.AlertUtil;
import com.allotech.util.DataAccessException;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextInputDialog;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.Locale;

/**
 * Controleur du tableau de bord administrateur (RF30, Maquette p.18).
 */
public class AdminDashboardController {

    @FXML private ToggleButton btnJour;
    @FXML private ToggleButton btnSemaine;
    @FXML private ToggleButton btnMois;
    @FXML private ToggleButton btnAnnee;
    @FXML private ToggleButton btnTout;

    @FXML private Label lblKpiUsers;
    @FXML private Label lblKpiUsersDetail;
    @FXML private Label lblKpiVerifies;
    @FXML private Label lblKpiRevenus;
    @FXML private Label lblKpiSignalements;
    @FXML private Label lblKpiDemandes;
    @FXML private Label lblKpiDemandesDetail;

    @FXML private ListView<DossierTechnicien> listEnAttente;
    @FXML private ListView<Reclamation> listSignalements;

    private final StatistiqueService statService = new StatistiqueService();
    private final ValidationTechnicienService validationService = new ValidationTechnicienService();
    private final ReclamationService reclamationService = new ReclamationService();

    private Periode periodeActive = Periode.MOIS;
    private Runnable onOuvrirValidation;
    private Runnable onOuvrirReclamations;

    public void setCallbacks(Runnable onOuvrirValidation, Runnable onOuvrirReclamations) {
        this.onOuvrirValidation = onOuvrirValidation;
        this.onOuvrirReclamations = onOuvrirReclamations;
    }

    @FXML
    private void initialize() {
        listEnAttente.setPlaceholder(new Label("Aucun dossier technicien en attente."));
        listSignalements.setPlaceholder(new Label("Aucun signalement en attente."));

        listEnAttente.setCellFactory(lv -> new QuickDossierCell());
        listSignalements.setCellFactory(lv -> new QuickReclamationCell());

        selectionnerMois();
    }

    @FXML private void selectionnerJour() { appliquerPeriode(Periode.JOUR, btnJour); }
    @FXML private void selectionnerSemaine() { appliquerPeriode(Periode.SEMAINE, btnSemaine); }
    @FXML private void selectionnerMois() { appliquerPeriode(Periode.MOIS, btnMois); }
    @FXML private void selectionnerAnnee() { appliquerPeriode(Periode.ANNEE, btnAnnee); }
    @FXML private void selectionnerTout() { appliquerPeriode(Periode.TOUT, btnTout); }

    private void appliquerPeriode(Periode p, ToggleButton actif) {
        this.periodeActive = p;
        for (ToggleButton b : List.of(btnJour, btnSemaine, btnMois, btnAnnee, btnTout)) {
            if (b != null) {
                b.setSelected(b == actif);
            }
        }
        rafraichir();
    }

    @FXML
    public void rafraichir() {
        try {
            StatistiquesPlateforme s = statService.calculer(periodeActive);
            lblKpiUsers.setText(String.valueOf(s.totalUtilisateurs()));
            lblKpiUsersDetail.setText(s.totalClients() + " Clients · " + s.totalTechniciens() + " Techniciens");
            lblKpiVerifies.setText(String.valueOf(s.artisansVerifies()));
            lblKpiRevenus.setText(String.format(Locale.US, "%.0f DH", s.revenusAbonnements()));
            lblKpiSignalements.setText(String.valueOf(s.signalementsATraiter()));
            lblKpiDemandes.setText(String.valueOf(s.demandesPeriode()));
            lblKpiDemandesDetail.setText("Aujourd'hui : " + s.demandesAujourdhui() + " demande(s)");

            listEnAttente.getItems().setAll(validationService.listerDossiersEnAttente());
            listSignalements.getItems().setAll(reclamationService.listerParStatut(StatutReclamation.EN_ATTENTE));
        } catch (DataAccessException e) {
            AlertUtil.erreur(e);
        }
    }

    @FXML
    private void ouvrirValidationComplete() {
        if (onOuvrirValidation != null) {
            onOuvrirValidation.run();
        }
    }

    @FXML
    private void ouvrirReclamationsComplete() {
        if (onOuvrirReclamations != null) {
            onOuvrirReclamations.run();
        }
    }

    private class QuickDossierCell extends ListCell<DossierTechnicien> {
        @Override
        protected void updateItem(DossierTechnicien d, boolean empty) {
            super.updateItem(d, empty);
            if (empty || d == null) {
                setGraphic(null);
                return;
            }
            Label nom = new Label(d.getNomComplet());
            nom.setStyle("-fx-font-weight: bold; -fx-text-fill: #351C4D;");
            Label meta = new Label(d.getCategorieNom() + " • " + (d.getVille() != null ? d.getVille() : "—")
                    + " • Soumission " + d.getNombreSoumissions() + "/3");
            meta.setStyle("-fx-text-fill: #6B6472; -fx-font-size: 11.5px;");

            Region sp = new Region();
            HBox.setHgrow(sp, Priority.ALWAYS);

            Button btnValider = new Button("✓ Valider (1 mois d'essai)");
            btnValider.setStyle("-fx-background-color: #DCFCE7; -fx-text-fill: #166534; -fx-font-weight: bold; -fx-background-radius: 8; -fx-padding: 6 10;");
            btnValider.setOnAction(e -> {
                try {
                    validationService.validerTechnicien(d.getId());
                    AlertUtil.succes("Technicien approuvé ! Son mois d'essai gratuit a démarré.");
                    rafraichir();
                } catch (RuntimeException ex) {
                    AlertUtil.erreur(ex.getMessage());
                }
            });

            Button btnRefuserModif = new Button("↩ Refuser (modif)");
            btnRefuserModif.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #D8CEDE; -fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 6 10;");
            btnRefuserModif.setOnAction(e -> demanderMotifEtRefuser(d, false));

            Button btnRefuserDef = new Button("✕ Refus définitif");
            btnRefuserDef.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #FCA5A5; -fx-border-radius: 8; -fx-background-radius: 8; -fx-text-fill: #B91C1C; -fx-padding: 6 10;");
            btnRefuserDef.setOnAction(e -> demanderMotifEtRefuser(d, true));

            HBox row = new HBox(10, new VBox(2, nom, meta), sp, btnValider, btnRefuserModif, btnRefuserDef);
            row.setAlignment(Pos.CENTER_LEFT);
            row.setPadding(new Insets(6));
            setGraphic(row);
        }
    }

    private void demanderMotifEtRefuser(DossierTechnicien d, boolean definitif) {
        TextInputDialog dlg = new TextInputDialog();
        dlg.setTitle(definitif ? "Refus définitif" : "Refus pour modification");
        dlg.setHeaderText("Dossier de " + d.getNomComplet());
        dlg.setContentText("Motif du refus (obligatoire) :");
        dlg.showAndWait().ifPresent(motif -> {
            try {
                if (definitif) {
                    validationService.refuserDefinitivement(d.getId(), motif);
                    AlertUtil.info("Dossier refusé définitivement.");
                } else {
                    StatutCompte res = validationService.refuserPourModification(d.getId(), motif);
                    AlertUtil.info(res == StatutCompte.REFUSE_DEFINITIF
                            ? "Limite de 3 soumissions atteinte : refus passé en définitif."
                            : "Dossier refusé pour modification.");
                }
                rafraichir();
            } catch (RuntimeException ex) {
                AlertUtil.erreur(ex.getMessage());
            }
        });
    }

    private class QuickReclamationCell extends ListCell<Reclamation> {
        @Override
        protected void updateItem(Reclamation r, boolean empty) {
            super.updateItem(r, empty);
            if (empty || r == null) {
                setGraphic(null);
                return;
            }
            Label tech = new Label(r.getTechnicienNom() + " (signalé par " + r.getClientNom() + ")");
            tech.setStyle("-fx-font-weight: bold; -fx-text-fill: #351C4D;");
            Label motif = new Label("Motif : " + r.getMotif());
            motif.setStyle("-fx-text-fill: #B91C1C; -fx-font-size: 12px;");

            Region sp = new Region();
            HBox.setHgrow(sp, Priority.ALWAYS);

            Button btnRejeter = new Button("Rejeter");
            btnRejeter.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #D8CEDE; -fx-border-radius: 8; -fx-padding: 5 10;");
            btnRejeter.setOnAction(e -> {
                reclamationService.rejeter(r.getId(), P6Context.adminId());
                rafraichir();
            });

            Button btnAvertir = new Button("⚠ Avertir");
            btnAvertir.setStyle("-fx-background-color: #FEF3C7; -fx-text-fill: #92400E; -fx-font-weight: bold; -fx-background-radius: 8; -fx-padding: 5 10;");
            btnAvertir.setOnAction(e -> {
                reclamationService.avertir(r.getId(), P6Context.adminId(), null);
                rafraichir();
            });

            Button btnSuspendre = new Button("Suspendre");
            btnSuspendre.setStyle("-fx-background-color: #351C4D; -fx-text-fill: #FFFFFF; -fx-font-weight: bold; -fx-background-radius: 8; -fx-padding: 5 10;");
            btnSuspendre.setOnAction(e -> {
                if (AlertUtil.confirmer("Suspendre le compte de " + r.getTechnicienNom() + " ?")) {
                    reclamationService.suspendreTechnicien(r.getId(), P6Context.adminId(), null);
                    rafraichir();
                }
            });

            HBox row = new HBox(10, new VBox(2, tech, motif), sp, btnRejeter, btnAvertir, btnSuspendre);
            row.setAlignment(Pos.CENTER_LEFT);
            row.setPadding(new Insets(6));
            setGraphic(row);
        }
    }
}
