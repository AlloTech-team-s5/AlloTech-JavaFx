package com.allotech.controller;

import com.allotech.model.Abonnement;
import com.allotech.model.PlanAbonnement;
import com.allotech.model.StatutAbonnement;
import com.allotech.model.Utilisateur;
import com.allotech.service.AbonnementService;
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
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

/**
 * Controleur de l'ecran "Mon abonnement" du technicien (Figma 07, RF28, RF29, RG4).
 */
public class AbonnementTechnicienController {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.FRENCH);

    @FXML private Label lblStatutBanner;
    @FXML private HBox plansContainer;

    private final AbonnementService service = new AbonnementService();

    @FXML
    private void initialize() {
        rafraichir();
    }

    private void rafraichir() {
        Utilisateur u = Session.getUtilisateur();
        if (u == null) {
            return;
        }
        try {
            Abonnement actuel = service.getAbonnementActuel(u.getId()).orElse(null);
            if (actuel == null) {
                lblStatutBanner.setText("Aucun abonnement actif pour le moment. Choisissez un plan ci-dessous.");
            } else if (actuel.getStatut() == StatutAbonnement.ESSAI) {
                lblStatutBanner.setText("🎁  Essai gratuit (1 mois) : " + actuel.getJoursRestants()
                        + " jours restants · Plan actif : Essai · Date de fin : " + actuel.getDateFin().format(DATE_FMT));
            } else {
                String nomPlan = actuel.getPlanNom() != null ? actuel.getPlanNom() : "Plan actif";
                lblStatutBanner.setText("✓  Plan actif : " + nomPlan + " · " + actuel.getJoursRestants()
                        + " jours restants · Date de fin : " + actuel.getDateFin().format(DATE_FMT));
            }

            plansContainer.getChildren().clear();
            List<PlanAbonnement> plans = service.listerPlansActifs();
            for (int i = 0; i < plans.size(); i++) {
                boolean styleViolet = (i % 2 == 1) || plans.get(i).getNom().toLowerCase().contains("pro")
                        || plans.get(i).getNom().toLowerCase().contains("annuel");
                plansContainer.getChildren().add(creerCartePlan(plans.get(i), styleViolet, u.getId()));
            }
        } catch (DataAccessException e) {
            AlertUtil.erreur(e);
        }
    }

    private VBox creerCartePlan(PlanAbonnement plan, boolean sombre, int techId) {
        VBox card = new VBox(14);
        card.getStyleClass().add(sombre ? "carte-violette" : "carte");
        card.setPadding(new Insets(26, 28, 24, 28));
        HBox.setHgrow(card, Priority.ALWAYS);
        card.setMaxWidth(Double.MAX_VALUE);

        String subTxt = sombre ? "POUR FAIRE GRANDIR VOTRE ACTIVITÉ" : "POUR LES ESSENTIELS DU QUOTIDIEN";
        Label lblSub = new Label(subTxt);
        lblSub.setStyle("-fx-font-size: 10px; -fx-font-weight: bold; -fx-text-fill: "
                + (sombre ? "#F6D5F7;" : "#6B6472;"));

        Label lblNom = new Label(plan.getNom());
        lblNom.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: "
                + (sombre ? "#FFFFFF;" : "#351C4D;"));

        HBox prixRow = new HBox(8);
        prixRow.setAlignment(Pos.BASELINE_LEFT);
        Label lblPrix = new Label(String.format("%.0f DH", plan.getPrix()));
        lblPrix.setStyle("-fx-font-size: 32px; -fx-font-weight: bold; -fx-text-fill: "
                + (sombre ? "#FFFFFF;" : "#351C4D;"));
        Label lblDuree = new Label("/ " + plan.getDureeJours() + " jours");
        lblDuree.setStyle("-fx-font-size: 13px; -fx-text-fill: " + (sombre ? "#F6D5F7;" : "#6B6472;"));
        prixRow.getChildren().addAll(lblPrix, lblDuree);

        VBox avantages = new VBox(8);
        String[] points = sombre
                ? new String[]{
                        "Visibilité prioritaire dans les recherches clients",
                        "Galerie photos HD illimitée de projets passés",
                        "Badge Technicien agréé + mise en avant",
                        "Messagerie & validation d'offres en DH"
                }
                : new String[]{
                        "Badge Technicien agréé CIN vérifiée",
                        "Profil professionnel complet & horaires",
                        "Boîte de demandes & Chat client",
                        "Suivi des avis et du score moyen"
                };
        for (String pt : points) {
            Label l = new Label("✓  " + pt);
            l.setStyle("-fx-font-size: 12.5px; -fx-text-fill: " + (sombre ? "#FFFFFF;" : "#24192C;"));
            avantages.getChildren().add(l);
        }

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Button btnPayer = new Button("Payer (Paiement simulé)");
        btnPayer.getStyleClass().add(sombre ? "bouton-secondaire" : "bouton-principal");
        btnPayer.setMaxWidth(Double.MAX_VALUE);
        btnPayer.setOnAction(e -> {
            if (!AlertUtil.confirmer(String.format(
                    "Confirmer la souscription simulée au « %s » (%.0f DH / %d jours) ?",
                    plan.getNom(), plan.getPrix(), plan.getDureeJours()))) {
                return;
            }
            try {
                service.souscrirePlanSimule(techId, plan.getId());
                AlertUtil.succes("Abonnement « " + plan.getNom() + " » activé (paiement simulé) !");
                rafraichir();
            } catch (IllegalArgumentException | DataAccessException ex) {
                AlertUtil.erreur(ex.getMessage());
            }
        });

        Label note = new Label("Activation après validation du paiement simulé");
        note.setAlignment(Pos.CENTER);
        note.setMaxWidth(Double.MAX_VALUE);
        note.setStyle("-fx-font-size: 10.5px; -fx-text-fill: " + (sombre ? "#E6CCE8;" : "#6B6472;"));

        card.getChildren().addAll(lblSub, lblNom, prixRow, avantages, spacer, btnPayer, note);
        return card;
    }
}
