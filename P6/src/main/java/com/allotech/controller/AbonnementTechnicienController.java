package com.allotech.controller;

import com.allotech.model.Abonnement;
import com.allotech.model.PlanAbonnement;
import com.allotech.model.StatutAbonnement;
import com.allotech.service.AbonnementService;
import com.allotech.util.AlertUtil;
import com.allotech.util.DataAccessException;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Controleur de la page « Mon abonnement » du technicien (RF28, RF29, RG4, Maquette p.19).
 */
public class AbonnementTechnicienController {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @FXML private Label lblStatutBandeau;
    @FXML private FlowPane containerPlans;

    private final AbonnementService service = new AbonnementService();
    private int technicienId;

    @FXML
    private void initialize() {
        initTechnicien(P6Context.technicienId());
    }

    public void initTechnicien(int technicienId) {
        this.technicienId = technicienId;
        rafraichir();
    }

    @FXML
    public void rafraichir() {
        if (technicienId <= 0) {
            return;
        }
        try {
            Optional<Abonnement> actifOpt = service.consulterAbonnementActif(technicienId);
            if (actifOpt.isPresent()) {
                Abonnement ab = actifOpt.get();
                String libellePlan = ab.getStatut() == StatutAbonnement.ESSAI
                        ? "Essai gratuit (" + service.getDureeEssaiJours() + " jours)"
                        : ("Plan " + (ab.getNomPlan() != null ? ab.getNomPlan() : "Actif"));
                lblStatutBandeau.setText(libellePlan
                        + "  •  " + ab.getJoursRestants() + " jour(s) restant(s)"
                        + "  •  Statut : " + ab.getStatut().getLibelle()
                        + "  •  Date de fin : " + ab.getDateFin().format(FMT));
                lblStatutBandeau.setStyle("-fx-text-fill: #351C4D; -fx-font-weight: bold; -fx-font-size: 13.5px;");
            } else {
                lblStatutBandeau.setText("Aucun abonnement actif : votre profil n'apparaît plus dans les recherches clients. Choisissez un plan ci-dessous.");
                lblStatutBandeau.setStyle("-fx-text-fill: #B91C1C; -fx-font-weight: bold; -fx-font-size: 13.5px;");
            }

            containerPlans.getChildren().clear();
            List<PlanAbonnement> plans = service.listerPlansActifs();
            if (plans.isEmpty()) {
                containerPlans.getChildren().add(new Label("Aucun plan d'abonnement actif n'est configuré par l'administrateur."));
                return;
            }
            for (int i = 0; i < plans.size(); i++) {
                containerPlans.getChildren().add(creerCartePlan(plans.get(i), i % 2 == 1));
            }
        } catch (DataAccessException e) {
            AlertUtil.erreur(e);
        }
    }

    private VBox creerCartePlan(PlanAbonnement plan, boolean styleFonce) {
        VBox carte = new VBox(12);
        carte.setPrefWidth(340);
        carte.setPadding(new Insets(22));
        carte.setStyle(styleFonce
                ? "-fx-background-color: #351C4D; -fx-background-radius: 16;"
                : "-fx-background-color: #FFFFFF; -fx-background-radius: 16; -fx-border-color: #E5E5E5; -fx-border-radius: 16;");

        Label badge = new Label(styleFonce ? "VISIBILITÉ PRIORITAIRE" : "ESSENTIELS DU QUOTIDIEN");
        badge.setStyle(styleFonce
                ? "-fx-text-fill: #F6D5F7; -fx-font-size: 11px; -fx-font-weight: bold;"
                : "-fx-text-fill: #6B6472; -fx-font-size: 11px; -fx-font-weight: bold;");

        Label nom = new Label(plan.getNom());
        nom.setStyle(styleFonce
                ? "-fx-text-fill: #FFFFFF; -fx-font-size: 20px; -fx-font-weight: bold;"
                : "-fx-text-fill: #351C4D; -fx-font-size: 20px; -fx-font-weight: bold;");

        Label prix = new Label(String.format(Locale.US, "%.0f DH", plan.getPrix()));
        prix.setStyle(styleFonce
                ? "-fx-text-fill: #FFFFFF; -fx-font-size: 28px; -fx-font-weight: bold;"
                : "-fx-text-fill: #351C4D; -fx-font-size: 28px; -fx-font-weight: bold;");

        Label duree = new Label("Durée : " + plan.getDureeJours() + " jours");
        duree.setStyle(styleFonce ? "-fx-text-fill: #E5DCEB;" : "-fx-text-fill: #6B6472;");

        Label avantage1 = new Label("✓ Profil visible dans les recherches clients");
        Label avantage2 = new Label("✓ Réception des demandes et messagerie active");
        Label avantage3 = new Label("✓ Badge Technicien agréé CIN vérifiée");
        for (Label l : List.of(avantage1, avantage2, avantage3)) {
            l.setStyle(styleFonce ? "-fx-text-fill: #F4F4F6; -fx-font-size: 12.5px;" : "-fx-text-fill: #24192C; -fx-font-size: 12.5px;");
            l.setWrapText(true);
        }

        Button btnPayer = new Button("Payer (Paiement simulé)");
        btnPayer.setMaxWidth(Double.MAX_VALUE);
        btnPayer.setStyle(styleFonce
                ? "-fx-background-color: #F6D5F7; -fx-text-fill: #351C4D; -fx-font-weight: bold; -fx-background-radius: 10; -fx-padding: 10 16; -fx-cursor: hand;"
                : "-fx-background-color: #351C4D; -fx-text-fill: #FFFFFF; -fx-font-weight: bold; -fx-background-radius: 10; -fx-padding: 10 16; -fx-cursor: hand;");
        btnPayer.setOnAction(e -> {
            if (!AlertUtil.confirmer("Confirmer le paiement simulé de "
                    + String.format(Locale.US, "%.0f DH", plan.getPrix())
                    + " pour le plan « " + plan.getNom() + " » (" + plan.getDureeJours() + " jours) ?")) {
                return;
            }
            try {
                service.souscrirePlan(technicienId, plan.getId());
                AlertUtil.succes("Abonnement « " + plan.getNom() + " » activé (paiement simulé) !");
                rafraichir();
            } catch (RuntimeException ex) {
                AlertUtil.erreur(ex.getMessage());
            }
        });

        HBox prixRow = new HBox(8, prix, duree);
        prixRow.setAlignment(javafx.geometry.Pos.BASELINE_LEFT);

        carte.getChildren().addAll(badge, nom, prixRow, avantage1, avantage2, avantage3, btnPayer);
        return carte;
    }
}
