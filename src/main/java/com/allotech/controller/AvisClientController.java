package com.allotech.controller;

import com.allotech.dao.BaseDAO;
import com.allotech.model.Avis;
import com.allotech.model.Demande;
import com.allotech.model.StatutReclamation;
import com.allotech.model.TypeNotification;
import com.allotech.model.Utilisateur;
import com.allotech.service.AvisService;
import com.allotech.service.DemandeService;
import com.allotech.service.NotificationService;
import com.allotech.service.Session;
import com.allotech.util.AlertUtil;
import com.allotech.util.DataAccessException;
import com.allotech.util.Validator;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.List;

/**
 * Controleur de l'ecran "Mes avis et signalements" du client (Figma 11, RF17-RF19).
 */
public class AvisClientController {

    @FXML private ComboBox<DemandeChoix> cmbDemandeAvis;
    @FXML private HBox starsBox;
    @FXML private Label lblNoteSelectionnee;
    @FXML private TextArea txtCommentaireAvis;

    @FXML private ComboBox<DemandeChoix> cmbDemandeSignalement;
    @FXML private TextArea txtMotifSignalement;

    @FXML private VBox historiqueBox;

    private final AvisService avisService = new AvisService();
    private final DemandeService demandeService = new DemandeService();
    private final NotificationService notificationService = new NotificationService();
    private final ClientReclamationDAO reclamationDAO = new ClientReclamationDAO();

    private int noteChoisie = 5;
    private final Button[] starButtons = new Button[5];

    @FXML
    private void initialize() {
        construireEtoiles();
        rafraichir();
    }

    private void construireEtoiles() {
        starsBox.getChildren().clear();
        for (int i = 0; i < 5; i++) {
            final int valeur = i + 1;
            Button btn = new Button("★");
            btn.setOnAction(e -> {
                noteChoisie = valeur;
                mettreAJourEtoiles();
            });
            starButtons[i] = btn;
            starsBox.getChildren().add(btn);
        }
        mettreAJourEtoiles();
    }

    private void mettreAJourEtoiles() {
        for (int i = 0; i < 5; i++) {
            boolean active = (i + 1) <= noteChoisie;
            starButtons[i].setStyle(active
                    ? "-fx-background-color: #FFFFFF; -fx-text-fill: #351C4D; -fx-font-size: 18px; -fx-background-radius: 20px; -fx-min-width: 38px; -fx-min-height: 38px; -fx-cursor: hand;"
                    : "-fx-background-color: #FFFFFF; -fx-text-fill: #C7C3CE; -fx-font-size: 18px; -fx-background-radius: 20px; -fx-min-width: 38px; -fx-min-height: 38px; -fx-cursor: hand;");
        }
        lblNoteSelectionnee.setText(noteChoisie + "/5");
    }

    private void rafraichir() {
        Utilisateur u = Session.getUtilisateur();
        if (u == null) {
            return;
        }
        try {
            List<Demande> sansAvis = demandeService.listerDemandesAccepteesSansAvis(u.getId());
            cmbDemandeAvis.setItems(FXCollections.observableArrayList(
                    sansAvis.stream().map(DemandeChoix::new).toList()));
            if (!cmbDemandeAvis.getItems().isEmpty()) {
                cmbDemandeAvis.getSelectionModel().selectFirst();
            }

            List<Demande> acceptees = demandeService.listerDemandesAccepteesClient(u.getId());
            cmbDemandeSignalement.setItems(FXCollections.observableArrayList(
                    acceptees.stream().map(DemandeChoix::new).toList()));
            if (!cmbDemandeSignalement.getItems().isEmpty()) {
                cmbDemandeSignalement.getSelectionModel().selectFirst();
            }

            chargerHistorique(u.getId());
        } catch (DataAccessException e) {
            AlertUtil.erreur(e);
        }
    }

    private void chargerHistorique(int clientId) {
        historiqueBox.getChildren().clear();

        List<Avis> avisList = avisService.listerAvisClient(clientId);
        for (Avis a : avisList) {
            VBox box = new VBox(6);
            box.getStyleClass().add("carte-grise");
            box.setPadding(new Insets(12, 14, 12, 14));

            Label titre = new Label("Avis · " + a.getTechnicienNom() + " (#D-" + a.getDemandeId() + ")");
            titre.setStyle("-fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: #24192C;");

            String prix = a.getPrixConvenu() != null ? String.format(" · %.0f DH", a.getPrixConvenu()) : "";
            Label details = new Label("★".repeat(a.getNote()) + " · " + a.getProblemeTitre() + prix);
            details.getStyleClass().add("texte-secondaire");

            Label badge = new Label("PUBLIÉ");
            badge.getStyleClass().add("badge-violet");
            badge.setMaxWidth(Double.MAX_VALUE);

            box.getChildren().addAll(titre, details, badge);
            historiqueBox.getChildren().add(box);
        }

        List<ReclamationItem> recs = reclamationDAO.findByClient(clientId);
        for (ReclamationItem r : recs) {
            VBox box = new VBox(6);
            box.getStyleClass().add("carte-grise");
            box.setPadding(new Insets(12, 14, 12, 14));

            Label titre = new Label("Signalement · " + r.technicienNom + " (#" + r.id + ")");
            titre.setStyle("-fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: #24192C;");

            Label motif = new Label(r.motif);
            motif.getStyleClass().add("texte-secondaire");
            motif.setWrapText(true);

            String texteStatut = r.statut.name();
            if (r.statut == StatutReclamation.TRAITEE && r.decision != null && !r.decision.isEmpty()) {
                texteStatut += " · " + r.decision;
            }
            Label badge = new Label(texteStatut);
            badge.setMaxWidth(Double.MAX_VALUE);
            badge.getStyleClass().add(switch (r.statut) {
                case EN_ATTENTE -> "badge-ambre";
                case TRAITEE -> "badge-vert";
                case REJETEE -> "badge-neutre";
            });

            box.getChildren().addAll(titre, motif, badge);
            historiqueBox.getChildren().add(box);
        }

        if (historiqueBox.getChildren().isEmpty()) {
            Label l = new Label("Aucun avis ni signalement enregistré pour le moment.");
            l.getStyleClass().add("texte-secondaire");
            historiqueBox.getChildren().add(l);
        }
    }

    @FXML
    private void publierAvis() {
        DemandeChoix choix = cmbDemandeAvis.getValue();
        if (choix == null) {
            AlertUtil.info("Aucune demande acceptée disponible pour un nouvel avis.");
            return;
        }
        Utilisateur u = Session.getUtilisateur();
        if (u == null) {
            return;
        }
        try {
            avisService.publierAvis(choix.demande.getId(), u.getId(), noteChoisie, txtCommentaireAvis.getText());
            txtCommentaireAvis.clear();
            AlertUtil.succes("Merci ! Votre avis a été publié et le score du technicien a été recalculé.");
            rafraichir();
        } catch (IllegalArgumentException e) {
            AlertUtil.erreur(e.getMessage());
        } catch (DataAccessException e) {
            AlertUtil.erreur(e);
        }
    }

    @FXML
    private void envoyerSignalement() {
        DemandeChoix choix = cmbDemandeSignalement.getValue();
        if (choix == null) {
            AlertUtil.info("Sélectionnez une demande acceptée avec le technicien concerné.");
            return;
        }
        if (!Validator.estNonVide(txtMotifSignalement.getText())) {
            AlertUtil.erreur("Un motif est obligatoire pour envoyer le signalement.");
            return;
        }
        Utilisateur u = Session.getUtilisateur();
        if (u == null) {
            return;
        }
        try {
            int techId = choix.demande.getTechnicienId();
            String motif = txtMotifSignalement.getText().trim();
            reclamationDAO.inserer(u.getId(), techId, motif,
                    "Demande #" + choix.demande.getId() + " (" + choix.demande.getProblemeTitre() + ")");
            notificationService.envoyer(techId, TypeNotification.SIGNALEMENT,
                    "Un client a déposé un signalement concernant votre intervention.", null);
            txtMotifSignalement.clear();
            AlertUtil.succes("Signalement envoyé à l'administrateur.");
            rafraichir();
        } catch (DataAccessException e) {
            AlertUtil.erreur(e);
        }
    }

    private static class DemandeChoix {
        final Demande demande;

        DemandeChoix(Demande demande) {
            this.demande = demande;
        }

        @Override
        public String toString() {
            return "ACCEPTEE · #D-" + demande.getId() + " · "
                    + demande.getTechnicienNom() + " · " + demande.getProblemeTitre();
        }
    }

    private static class ClientReclamationDAO extends BaseDAO {
        ClientReclamationDAO() {
            super("les signalements client");
        }

        List<ReclamationItem> findByClient(int clientId) {
            return queryList(
                    "SELECT r.id, r.motif, r.statut, r.decision, ut.nom_complet AS tech_nom "
                            + "FROM reclamation r JOIN utilisateur ut ON r.technicien_id = ut.id "
                            + "WHERE r.client_id = ? ORDER BY r.date_reclamation DESC, r.id DESC",
                    rs -> new ReclamationItem(
                            rs.getInt("id"),
                            rs.getString("tech_nom"),
                            rs.getString("motif"),
                            getEnum(rs, "statut", StatutReclamation.class),
                            rs.getString("decision")
                    ), clientId);
        }

        void inserer(int clientId, int technicienId, String motif, String description) {
            executeInsert(
                    "INSERT INTO reclamation (client_id, technicien_id, motif, description, statut) "
                            + "VALUES (?, ?, ?, ?, 'EN_ATTENTE')",
                    clientId, technicienId, motif, description);
        }
    }

    private record ReclamationItem(int id, String technicienNom, String motif,
                                   StatutReclamation statut, String decision) {}
}
