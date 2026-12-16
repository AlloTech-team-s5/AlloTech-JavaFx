package com.allotech.controller;

import com.allotech.model.PlanAbonnement;
import com.allotech.service.PlanAbonnementService;
import com.allotech.util.AlertUtil;
import com.allotech.util.DataAccessException;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.util.Locale;

/**
 * Controleur des parametres systeme Admin : Categories (P1 inclus) + Plans d'abonnement (RF36, RF37, RG14).
 */
public class AdminParametresController {

    @FXML private TableView<PlanAbonnement> tablePlans;
    @FXML private TableColumn<PlanAbonnement, Integer> colPlanId;
    @FXML private TableColumn<PlanAbonnement, String> colPlanNom;
    @FXML private TableColumn<PlanAbonnement, String> colPlanPrix;
    @FXML private TableColumn<PlanAbonnement, Integer> colPlanDuree;
    @FXML private TableColumn<PlanAbonnement, String> colPlanStatut;

    @FXML private TextField txtNomPlan;
    @FXML private TextField txtPrixPlan;
    @FXML private TextField txtDureePlan;
    @FXML private CheckBox chkPlanActif;
    @FXML private Button btnAjouterPlan;
    @FXML private Button btnModifierPlan;
    @FXML private Button btnBasculerPlan;
    @FXML private Button btnSupprimerPlan;
    @FXML private Button btnCompteAdmin;
    @FXML private Label lblMessagePlan;

    private final PlanAbonnementService planService = new PlanAbonnementService();
    private Runnable onOuvrirParametresCompte;

    public void setOnOuvrirParametresCompte(Runnable callback) {
        this.onOuvrirParametresCompte = callback;
        if (btnCompteAdmin != null) {
            btnCompteAdmin.setVisible(callback != null);
            btnCompteAdmin.setManaged(callback != null);
        }
    }

    @FXML
    private void initialize() {
        colPlanId.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getId()));
        colPlanNom.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNom()));
        colPlanPrix.setCellValueFactory(c -> new SimpleStringProperty(String.format(Locale.US, "%.2f DH", c.getValue().getPrix())));
        colPlanDuree.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getDureeJours()));
        colPlanStatut.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().isActif() ? "Actif" : "Inactif"));

        tablePlans.getSelectionModel().selectedItemProperty()
                .addListener((obs, oldV, newV) -> afficherSelectionPlan(newV));

        if (btnCompteAdmin != null) {
            btnCompteAdmin.setVisible(onOuvrirParametresCompte != null);
            btnCompteAdmin.setManaged(onOuvrirParametresCompte != null);
        }

        afficherSelectionPlan(null);
        rafraichirPlans(null);
    }

    @FXML
    private void ajouterPlan() {
        try {
            double prix = Double.parseDouble(txtPrixPlan.getText().trim().replace(',', '.'));
            int duree = Integer.parseInt(txtDureePlan.getText().trim());
            PlanAbonnement p = planService.ajouter(txtNomPlan.getText(), prix, duree);
            rafraichirPlans(p.getId());
            succes("Plan « " + p.getNom() + " » ajouté.");
        } catch (NumberFormatException e) {
            AlertUtil.erreur("Veuillez saisir un prix et une durée numériques valides.");
        } catch (IllegalArgumentException e) {
            AlertUtil.erreur(e.getMessage());
        } catch (DataAccessException e) {
            AlertUtil.erreur(e);
        }
    }

    @FXML
    private void modifierPlan() {
        PlanAbonnement choisi = tablePlans.getSelectionModel().getSelectedItem();
        if (choisi == null) {
            return;
        }
        try {
            double prix = Double.parseDouble(txtPrixPlan.getText().trim().replace(',', '.'));
            int duree = Integer.parseInt(txtDureePlan.getText().trim());
            PlanAbonnement maj = planService.modifier(choisi.getId(), txtNomPlan.getText(), prix, duree, chkPlanActif.isSelected());
            rafraichirPlans(maj.getId());
            succes("Plan « " + maj.getNom() + " » modifié.");
        } catch (NumberFormatException e) {
            AlertUtil.erreur("Veuillez saisir un prix et une durée numériques valides.");
        } catch (IllegalArgumentException e) {
            AlertUtil.erreur(e.getMessage());
        } catch (DataAccessException e) {
            AlertUtil.erreur(e);
        }
    }

    @FXML
    private void basculerPlan() {
        PlanAbonnement choisi = tablePlans.getSelectionModel().getSelectedItem();
        if (choisi == null) {
            return;
        }
        try {
            if (choisi.isActif()) {
                planService.desactiver(choisi.getId());
                succes("Plan « " + choisi.getNom() + " » désactivé.");
            } else {
                planService.activer(choisi.getId());
                succes("Plan « " + choisi.getNom() + " » activé.");
            }
            rafraichirPlans(choisi.getId());
        } catch (IllegalArgumentException e) {
            AlertUtil.erreur(e.getMessage());
        } catch (DataAccessException e) {
            AlertUtil.erreur(e);
        }
    }

    @FXML
    private void supprimerPlan() {
        PlanAbonnement choisi = tablePlans.getSelectionModel().getSelectedItem();
        if (choisi == null || !AlertUtil.confirmer("Supprimer le plan « " + choisi.getNom() + " » ?")) {
            return;
        }
        try {
            boolean supprime = planService.supprimerOuDesactiver(choisi.getId());
            if (supprime) {
                rafraichirPlans(null);
                succes("Plan « " + choisi.getNom() + " » supprimé.");
            } else {
                rafraichirPlans(choisi.getId());
                succes("Plan utilisé dans l'historique : il a été désactivé au lieu d'être supprimé (RG14).");
            }
        } catch (IllegalArgumentException e) {
            AlertUtil.erreur(e.getMessage());
        } catch (DataAccessException e) {
            AlertUtil.erreur(e);
        }
    }

    @FXML
    private void nouveauPlan() {
        tablePlans.getSelectionModel().clearSelection();
        afficherSelectionPlan(null);
        lblMessagePlan.setText("");
    }

    @FXML
    private void ouvrirCompteAdmin() {
        if (onOuvrirParametresCompte != null) {
            onOuvrirParametresCompte.run();
        }
    }

    private void rafraichirPlans(Integer idASelectionner) {
        try {
            var plans = planService.lister();
            tablePlans.setItems(FXCollections.observableArrayList(plans));
            if (idASelectionner != null) {
                plans.stream()
                        .filter(p -> p.getId() == idASelectionner)
                        .findFirst()
                        .ifPresent(p -> tablePlans.getSelectionModel().select(p));
            }
        } catch (DataAccessException e) {
            AlertUtil.erreur(e);
        }
    }

    private void afficherSelectionPlan(PlanAbonnement plan) {
        boolean aucun = plan == null;
        txtNomPlan.setText(aucun ? "" : plan.getNom());
        txtPrixPlan.setText(aucun ? "" : String.valueOf(plan.getPrix()));
        txtDureePlan.setText(aucun ? "" : String.valueOf(plan.getDureeJours()));
        chkPlanActif.setSelected(aucun || plan.isActif());

        btnAjouterPlan.setDisable(!aucun);
        btnModifierPlan.setDisable(aucun);
        btnBasculerPlan.setDisable(aucun);
        btnSupprimerPlan.setDisable(aucun);
        btnBasculerPlan.setText(!aucun && !plan.isActif() ? "Activer" : "Désactiver");
    }

    private void succes(String msg) {
        lblMessagePlan.setStyle("-fx-text-fill: #16A34A; -fx-font-weight: bold;");
        lblMessagePlan.setText(msg);
    }
}
