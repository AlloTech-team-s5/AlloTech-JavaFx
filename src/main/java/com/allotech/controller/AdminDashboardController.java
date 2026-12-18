package com.allotech.controller;

import com.allotech.model.DashboardStats;
import com.allotech.model.Reclamation;
import com.allotech.model.StatutCompte;
import com.allotech.model.Technicien;
import com.allotech.model.Utilisateur;
import com.allotech.service.ReclamationService;
import com.allotech.service.Session;
import com.allotech.service.StatistiqueService;
import com.allotech.service.StatistiqueService.Periode;
import com.allotech.service.ValidationTechnicienService;
import com.allotech.util.AlertUtil;
import com.allotech.util.DataAccessException;
import com.allotech.util.UiIcons;
import com.allotech.util.Validator;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * Controleur du Tableau de bord Administrateur (Figma 05 + Graphiques JavaFX & Export rapport).
 */
public class AdminDashboardController {

    @FXML private Button btnJour;
    @FXML private Button btnSemaine;
    @FXML private Button btnMois;
    @FXML private Button btnAnnee;

    @FXML private Label lblKpiUsers;
    @FXML private Label lblKpiUsersDetail;
    @FXML private Label lblKpiArtisans;
    @FXML private Label lblKpiRevenus;
    @FXML private Label lblKpiSignalements;
    @FXML private Label lblKpiDemandes;
    @FXML private Label lblKpiDemandesSub;

    @FXML private VBox listeVerificationBox;
    @FXML private VBox listeSignalementsBox;
    @FXML private BarChart<String, Number> barChartCategories;
    @FXML private PieChart pieChartDemandes;

    private final StatistiqueService statsService = new StatistiqueService();
    private final ValidationTechnicienService validationService = new ValidationTechnicienService();
    private final ReclamationService reclamationService = new ReclamationService();

    private Periode periodeActive = Periode.MOIS;
    private DashboardStats statsCourantes;

    @FXML
    private void initialize() {
        appliquerPeriode(Periode.MOIS);
    }

    @FXML private void choisirJour() { appliquerPeriode(Periode.JOUR); }
    @FXML private void choisirSemaine() { appliquerPeriode(Periode.SEMAINE); }
    @FXML private void choisirMois() { appliquerPeriode(Periode.MOIS); }
    @FXML private void choisirAnnee() { appliquerPeriode(Periode.ANNEE); }

    private void appliquerPeriode(Periode p) {
        this.periodeActive = p;
        setSegment(btnJour, p == Periode.JOUR);
        setSegment(btnSemaine, p == Periode.SEMAINE);
        setSegment(btnMois, p == Periode.MOIS);
        setSegment(btnAnnee, p == Periode.ANNEE);
        rafraichir();
    }

    private void setSegment(Button b, boolean actif) {
        b.getStyleClass().removeAll("segment-actif", "segment-inactif");
        b.getStyleClass().add(actif ? "segment-actif" : "segment-inactif");
    }

    private void rafraichir() {
        try {
            statsCourantes = statsService.chargerStatistiques(periodeActive);
            lblKpiUsers.setText(String.valueOf(statsCourantes.getTotalUtilisateurs()));
            lblKpiUsersDetail.setText(statsCourantes.getTotalClients() + " Clients · "
                    + statsCourantes.getTotalTechniciens() + " Techniciens");
            lblKpiArtisans.setText(String.valueOf(statsCourantes.getArtisansVerifies()));
            lblKpiRevenus.setText(String.format("%.0f DH", statsCourantes.getRevenusAbonnements()));
            lblKpiSignalements.setText(String.valueOf(statsCourantes.getSignalementsATraiter()));
            lblKpiDemandes.setText(String.valueOf(statsCourantes.getDemandesPeriode()));
            lblKpiDemandesSub.setText(periodeActive.getLibelle());

            remplirGraphiques(statsCourantes);
            remplirVerifications();
            remplirSignalements();
        } catch (DataAccessException e) {
            AlertUtil.erreur(e);
        }
    }

    private void remplirGraphiques(DashboardStats stats) {
        barChartCategories.getData().clear();
        XYChart.Series<String, Number> serie = new XYChart.Series<>();
        serie.setName("Techniciens");
        for (Map.Entry<String, Long> e : stats.getTechniciensParCategorie().entrySet()) {
            serie.getData().add(new XYChart.Data<>(e.getKey(), e.getValue()));
        }
        barChartCategories.getData().add(serie);

        var pieData = FXCollections.<PieChart.Data>observableArrayList();
        for (Map.Entry<String, Long> e : stats.getDemandesParStatut().entrySet()) {
            if (e.getValue() > 0) {
                pieData.add(new PieChart.Data(e.getKey() + " (" + e.getValue() + ")", e.getValue()));
            }
        }
        pieChartDemandes.setData(pieData);
    }

    private void remplirVerifications() {
        listeVerificationBox.getChildren().clear();
        List<Technicien> enAttente = validationService.listerTechniciensAValider();
        if (enAttente.isEmpty()) {
            Label l = new Label("Aucun dossier technicien en attente de vérification.");
            l.getStyleClass().add("texte-secondaire");
            listeVerificationBox.getChildren().add(l);
            return;
        }
        for (Technicien t : enAttente.stream().limit(3).toList()) {
            HBox row = new HBox(12);
            row.setAlignment(Pos.CENTER_LEFT);
            row.getStyleClass().add("carte-grise");
            row.setPadding(new Insets(10, 14, 10, 14));

            var av = UiIcons.createAvatarNode(t.getPhoto(), t.getNomComplet(), 18);
            VBox info = new VBox(2);
            HBox.setHgrow(info, Priority.ALWAYS);
            Label nom = new Label(t.getNomComplet());
            nom.setStyle("-fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: #24192C;");
            Label sub = new Label(t.getCategorieNom() + " · " + (t.getVille() != null ? t.getVille() : ""));
            sub.getStyleClass().add("texte-secondaire");
            info.getChildren().addAll(nom, sub);

            Button btnValider = new Button("✓ Valider (Démarre 1 mois d'essai)");
            btnValider.getStyleClass().add("bouton-succes");
            btnValider.setOnAction(e -> {
                try {
                    validationService.validerTechnicien(t.getId());
                    AlertUtil.succes(t.getNomComplet() + " est validé ! Son essai gratuit de 30 jours a démarré.");
                    rafraichir();
                } catch (IllegalArgumentException ex) {
                    AlertUtil.erreur(ex.getMessage());
                } catch (DataAccessException ex) {
                    AlertUtil.erreur(ex);
                }
            });

            Button btnRefusModif = new Button("Refuser pour modification");
            btnRefusModif.setStyle("-fx-background-color: #FFFFFF; -fx-text-fill: #24192C; -fx-font-weight: bold; -fx-font-size: 11.5px; -fx-background-radius: 20px; -fx-padding: 8px 14px; -fx-cursor: hand;");
            btnRefusModif.setOnAction(e -> demanderMotifEtRefuser(t, false));

            Button btnRefusDef = new Button("✕ Refuser définitivement");
            btnRefusDef.setStyle("-fx-background-color: #FFFFFF; -fx-text-fill: #B91C1C; -fx-font-weight: bold; -fx-font-size: 11.5px; -fx-background-radius: 20px; -fx-padding: 8px 14px; -fx-cursor: hand;");
            btnRefusDef.setOnAction(e -> demanderMotifEtRefuser(t, true));

            row.getChildren().addAll(av, info, btnValider, btnRefusModif, btnRefusDef);
            listeVerificationBox.getChildren().add(row);
        }
    }

    private void demanderMotifEtRefuser(Technicien t, boolean definitif) {
        TextInputDialog dlg = new TextInputDialog();
        dlg.setTitle(definitif ? "Refus définitif" : "Refus pour modification");
        dlg.setHeaderText("Technicien : " + t.getNomComplet());
        dlg.setContentText("Motif obligatoire :");
        String motif = dlg.showAndWait().orElse("");
        if (!Validator.estNonVide(motif)) {
            return;
        }
        try {
            if (definitif) {
                validationService.refuserDefinitivement(t.getId(), motif);
                AlertUtil.info("Dossier refusé définitivement.");
            } else {
                StatutCompte res = validationService.refuserPourModification(t.getId(), motif);
                AlertUtil.info("Décision enregistrée (" + res.getLibelle() + ").");
            }
            rafraichir();
        } catch (IllegalArgumentException e) {
            AlertUtil.erreur(e.getMessage());
        } catch (DataAccessException e) {
            AlertUtil.erreur(e);
        }
    }

    private void remplirSignalements() {
        listeSignalementsBox.getChildren().clear();
        List<Reclamation> enAttente = reclamationService.listerEnAttente();
        if (enAttente.isEmpty()) {
            Label l = new Label("Aucun signalement en attente de traitement.");
            l.getStyleClass().add("texte-secondaire");
            listeSignalementsBox.getChildren().add(l);
            return;
        }
        Utilisateur admin = Session.getUtilisateur();
        int adminId = admin != null ? admin.getId() : 1;

        for (Reclamation r : enAttente.stream().limit(4).toList()) {
            HBox row = new HBox(12);
            row.setAlignment(Pos.CENTER_LEFT);
            row.getStyleClass().add("carte-grise");
            row.setPadding(new Insets(10, 14, 10, 14));

            var av = UiIcons.createAvatarNode(null, r.getTechnicienNom(), 16);
            Label tech = new Label(r.getTechnicienNom());
            tech.setPrefWidth(160);
            tech.setStyle("-fx-font-weight: bold; -fx-font-size: 13px;");

            Label motif = new Label(r.getMotif());
            motif.setStyle("-fx-text-fill: #B91C1C; -fx-font-size: 12px;");
            HBox.setHgrow(motif, Priority.ALWAYS);
            motif.setMaxWidth(Double.MAX_VALUE);

            Label client = new Label(r.getClientNom());
            client.setPrefWidth(140);

            Button btnRej = new Button("Rejeter");
            btnRej.setStyle("-fx-background-color: #FFFFFF; -fx-text-fill: #24192C; -fx-font-weight: bold; -fx-background-radius: 18px; -fx-padding: 6px 14px; -fx-cursor: hand;");
            btnRej.setOnAction(e -> {
                reclamationService.rejeter(r.getId(), adminId);
                rafraichir();
            });

            Button btnAvert = new Button("⚠ Avertir");
            btnAvert.getStyleClass().add("bouton-avertissement");
            btnAvert.setOnAction(e -> {
                reclamationService.avertirTechnicien(r.getId(), adminId);
                rafraichir();
            });

            Button btnSusp = new Button("Suspendre");
            btnSusp.getStyleClass().add("bouton-principal");
            btnSusp.setOnAction(e -> {
                if (AlertUtil.confirmer("Suspendre le technicien " + r.getTechnicienNom() + " ?")) {
                    reclamationService.suspendreTechnicien(r.getId(), adminId);
                    rafraichir();
                }
            });

            row.getChildren().addAll(av, tech, motif, client, btnRej, btnAvert, btnSusp);
            listeSignalementsBox.getChildren().add(row);
        }
    }

    @FXML
    private void ouvrirValidationDossiers() {
        SceneNavigator.naviguerContenu("/fxml/admin/validation_techniciens.fxml", "admin_validation");
    }

    @FXML
    private void ouvrirReclamations() {
        SceneNavigator.naviguerContenu("/fxml/admin/reclamations_admin.fxml", "admin_reclamations");
    }

    @FXML
    private void exporterRapport() {
        if (statsCourantes == null) {
            return;
        }
        FileChooser fc = new FileChooser();
        fc.setTitle("Exporter le rapport d'activité AlloTech");
        fc.setInitialFileName("rapport_allotech.html");
        fc.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Rapport HTML (*.html)", "*.html"),
                new FileChooser.ExtensionFilter("Fichier CSV (*.csv)", "*.csv"));
        File f = fc.showSaveDialog(SceneNavigator.getPrimaryStage());
        if (f == null) {
            return;
        }
        try {
            statsService.exporterRapport(f, periodeActive, statsCourantes);
            AlertUtil.succes("Rapport exporté avec succès :\n" + f.getAbsolutePath());
        } catch (IOException e) {
            AlertUtil.erreur("Impossible d'exporter le rapport : " + e.getMessage());
        }
    }
}
