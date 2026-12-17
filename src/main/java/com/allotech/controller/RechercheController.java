package com.allotech.controller;

import com.allotech.model.Categorie;
import com.allotech.model.TechnicienApercu;
import com.allotech.model.Utilisateur;
import com.allotech.service.CategorieService;
import com.allotech.service.DemandeService;
import com.allotech.service.RechercheService;
import com.allotech.service.Session;
import com.allotech.util.AlertUtil;
import com.allotech.util.DataAccessException;
import com.allotech.util.UiIcons;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Controleur de l'ecran client "Trouver un technicien" + panneau "Demander un service" (Figma 03).
 */
public class RechercheController {

    @FXML private ComboBox<Categorie> cmbCategorie;
    @FXML private ComboBox<String> cmbVille;
    @FXML private TextField txtMotCle;
    @FXML private ComboBox<String> cmbNoteMin;
    @FXML private Label lblVilleClient;
    @FXML private VBox listeTechniciensBox;

    // Panneau droit : Demander un service
    @FXML private Label lblTechSelectionne;
    @FXML private TextField txtTitreProbleme;
    @FXML private TextArea txtDescriptionProbleme;
    @FXML private Label lblQuotaDemandes;
    @FXML private Button btnEnvoyerDemande;

    private final RechercheService rechercheService = new RechercheService();
    private final CategorieService categorieService = new CategorieService();
    private final DemandeService demandeService = new DemandeService();

    private TechnicienApercu technicienSelectionne;

    @FXML
    private void initialize() {
        Utilisateur u = Session.getUtilisateur();
        String villeClient = (u != null && u.getVille() != null && !u.getVille().isEmpty())
                ? u.getVille()
                : "Agadir";
        lblVilleClient.setText(villeClient + " en premier · Votre ville");

        chargerFiltres();

        cmbCategorie.valueProperty().addListener((o, a, b) -> rafraichirResultats());
        cmbVille.valueProperty().addListener((o, a, b) -> rafraichirResultats());
        cmbNoteMin.valueProperty().addListener((o, a, b) -> rafraichirResultats());
        txtMotCle.textProperty().addListener((o, a, b) -> rafraichirResultats());
        txtTitreProbleme.textProperty().addListener((o, a, b) -> mettreAJourQuota());

        rafraichirResultats();
        mettreAJourQuota();
    }

    private void chargerFiltres() {
        try {
            List<Categorie> cats = new ArrayList<>();
            cats.add(new Categorie(0, "Tous", true));
            cats.addAll(categorieService.listerActives());
            cmbCategorie.setItems(FXCollections.observableArrayList(cats));
            cmbCategorie.getSelectionModel().selectFirst();

            List<String> villes = new ArrayList<>();
            villes.add("Toutes");
            villes.addAll(rechercheService.listerVillesDisponibles());
            cmbVille.setItems(FXCollections.observableArrayList(villes));
            cmbVille.getSelectionModel().selectFirst();

            cmbNoteMin.setItems(FXCollections.observableArrayList("Toutes notes", "3.0 ★ et +", "4.0 ★ et +", "4.5 ★ et +"));
            cmbNoteMin.getSelectionModel().selectFirst();
        } catch (DataAccessException e) {
            AlertUtil.erreur(e);
        }
    }

    @FXML
    private void rafraichirResultats() {
        listeTechniciensBox.getChildren().clear();
        Utilisateur u = Session.getUtilisateur();
        String villeClient = u != null ? u.getVille() : "";

        Categorie cat = cmbCategorie.getValue();
        Integer catId = (cat != null && cat.getId() > 0) ? cat.getId() : null;
        String ville = cmbVille.getValue();
        String motCle = txtMotCle.getText();
        double noteMin = parseNoteMin(cmbNoteMin.getValue());

        try {
            List<TechnicienApercu> resultats = rechercheService.rechercher(catId, ville, motCle, noteMin, villeClient);
            if (resultats.isEmpty()) {
                VBox vide = new VBox(8);
                vide.getStyleClass().add("carte");
                vide.setPadding(new Insets(28));
                vide.setAlignment(Pos.CENTER);
                Label l = new Label("Aucun technicien vérifié ne correspond à ces critères.");
                l.getStyleClass().add("texte-secondaire");
                vide.getChildren().add(l);
                listeTechniciensBox.getChildren().add(vide);
                return;
            }

            for (TechnicienApercu t : resultats) {
                listeTechniciensBox.getChildren().add(creerCarteTechnicien(t));
            }

            if (technicienSelectionne == null) {
                selectionnerTechnicien(resultats.get(0));
            }
        } catch (DataAccessException e) {
            AlertUtil.erreur(e);
        }
    }

    private VBox creerCarteTechnicien(TechnicienApercu t) {
        VBox carte = new VBox(12);
        carte.getStyleClass().add("carte");
        carte.setPadding(new Insets(18, 22, 18, 22));

        HBox topRow = new HBox(16);
        topRow.setAlignment(Pos.TOP_LEFT);

        var avatar = UiIcons.createAvatarNode(t.getPhoto(), t.getNomComplet(), 34);

        VBox infos = new VBox(5);
        HBox.setHgrow(infos, Priority.ALWAYS);

        HBox badges = new HBox(8);
        Label badgeAgree = new Label("Technicien agréé");
        badgeAgree.getStyleClass().add("badge-violet");
        badges.getChildren().add(badgeAgree);
        if (t.isAbonnementPro()) {
            Label badgePro = new Label("PRO");
            badgePro.getStyleClass().add("badge-rouge");
            badgePro.setStyle("-fx-background-color: #351C4D; -fx-text-fill: #F6D5F7;");
            badges.getChildren().add(badgePro);
        }

        Label lblNom = new Label(t.getNomComplet() + " — " + t.getCategorieNom());
        lblNom.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #24192C;");

        Label lblVille = new Label("Ville : " + (t.getVille() != null ? t.getVille() : "Non précisée"));
        lblVille.getStyleClass().add("texte-secondaire");

        String scoreTexte = t.getNombreAvis() > 0
                ? String.format(Locale.US, "★ %.1f/5 · %d avis vérifiés", t.getScoreMoyenne(), t.getNombreAvis())
                : "★ Nouveau · Aucun avis pour le moment";
        Label lblScore = new Label(scoreTexte);
        lblScore.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #351C4D;");

        infos.getChildren().addAll(badges, lblNom, lblVille, lblScore);

        Label badgeDispo = new Label(t.isDisponible() ? "Disponible" : "Occupé");
        badgeDispo.getStyleClass().add(t.isDisponible() ? "badge-vert" : "badge-ambre");

        topRow.getChildren().addAll(avatar, infos, badgeDispo);

        HBox actions = new HBox(12);
        actions.setAlignment(Pos.CENTER_RIGHT);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button btnProfil = new Button("Voir le profil");
        btnProfil.getStyleClass().add("bouton-contour");
        btnProfil.setPrefWidth(140);
        btnProfil.setOnAction(e -> ouvrirProfilPublic(t.getId()));

        Button btnDemande = new Button("Envoyer une demande");
        btnDemande.getStyleClass().add("bouton-principal");
        btnDemande.setPrefWidth(185);
        btnDemande.setOnAction(e -> selectionnerTechnicien(t));

        actions.getChildren().addAll(spacer, btnProfil, btnDemande);

        // Menu contextuel (clic droit)
        ContextMenu menu = new ContextMenu();
        MenuItem miProfil = new MenuItem("Voir le profil complet");
        miProfil.setOnAction(e -> ouvrirProfilPublic(t.getId()));
        MenuItem miSelect = new MenuItem("Sélectionner pour envoyer une demande");
        miSelect.setOnAction(e -> selectionnerTechnicien(t));
        menu.getItems().addAll(miProfil, miSelect);
        carte.setOnContextMenuRequested(e -> menu.show(carte, e.getScreenX(), e.getScreenY()));

        carte.getChildren().addAll(topRow, actions);
        return carte;
    }

    private void selectionnerTechnicien(TechnicienApercu t) {
        this.technicienSelectionne = t;
        lblTechSelectionne.setText(t.getNomComplet() + " · " + t.getCategorieNom());
    }

    private void ouvrirProfilPublic(int technicienId) {
        Session.setParam("profilPublicTechnicienId", technicienId);
        SceneNavigator.naviguerContenu("/fxml/client/profil_technicien_public.fxml", "recherche");
    }

    private void mettreAJourQuota() {
        Utilisateur u = Session.getUtilisateur();
        int clientId = u != null ? u.getId() : 0;
        int max = demandeService.getLimiteParProblemeParJour();
        int restant = demandeService.getDemandesRestantesAujourdHui(clientId, txtTitreProbleme.getText());
        lblQuotaDemandes.setText(restant + "/" + max + " demandes restantes aujourd'hui\npour ce problème");
    }

    @FXML
    private void confirmerEnvoiDemande() {
        if (technicienSelectionne == null) {
            AlertUtil.info("Sélectionnez d'abord un technicien dans la liste.");
            return;
        }
        Utilisateur u = Session.getUtilisateur();
        if (u == null) {
            return;
        }
        try {
            demandeService.envoyerDemande(
                    u.getId(),
                    technicienSelectionne.getId(),
                    txtTitreProbleme.getText(),
                    txtDescriptionProbleme.getText());
            AlertUtil.succes("Votre demande a été envoyée à " + technicienSelectionne.getNomComplet() + " !");
            mettreAJourQuota();
        } catch (IllegalArgumentException e) {
            AlertUtil.erreur(e.getMessage());
        } catch (DataAccessException e) {
            AlertUtil.erreur(e);
        }
    }

    private static double parseNoteMin(String libelle) {
        if (libelle == null) return 0;
        if (libelle.startsWith("4.5")) return 4.5;
        if (libelle.startsWith("4.0")) return 4.0;
        if (libelle.startsWith("3.0")) return 3.0;
        return 0;
    }
}
