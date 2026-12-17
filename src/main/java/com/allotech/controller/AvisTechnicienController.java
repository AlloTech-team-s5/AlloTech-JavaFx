package com.allotech.controller;

import com.allotech.dao.BaseDAO;
import com.allotech.model.Avis;
import com.allotech.model.StatutReclamation;
import com.allotech.model.Utilisateur;
import com.allotech.service.AvisService;
import com.allotech.service.Session;
import com.allotech.util.AlertUtil;
import com.allotech.util.DataAccessException;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

/**
 * Controleur de l'ecran "Avis & Signalements Reçus" du technicien (Figma 14, RF27).
 */
public class AvisTechnicienController {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd MMMM yyyy", Locale.FRENCH);

    @FXML private Label lblNbAvisBadge;
    @FXML private Label lblScoreMoyenBanner;
    @FXML private Label lblSousTitreAvis;
    @FXML private VBox listeAvisBox;
    @FXML private VBox listeSignalementsBox;

    private final AvisService avisService = new AvisService();
    private final TechAvisSignalDAO dao = new TechAvisSignalDAO();

    @FXML
    private void initialize() {
        Utilisateur u = Session.getUtilisateur();
        if (u == null) {
            return;
        }
        try {
            List<Avis> avisList = avisService.listerAvisTechnicien(u.getId());
            double score = dao.getScoreTechnicien(u.getId());

            lblNbAvisBadge.setText(avisList.size() + (avisList.size() > 1 ? " avis reçus" : " avis reçu"));
            lblScoreMoyenBanner.setText(String.format(Locale.US, "Score Moyen : %.1f ★ / 5", score));
            lblSousTitreAvis.setText(avisList.size() + " avis vérifiés · Le score est recalculé après chaque nouvel avis.");

            listeAvisBox.getChildren().clear();
            if (avisList.isEmpty()) {
                Label l = new Label("Vous n'avez pas encore reçu d'avis.");
                l.getStyleClass().add("texte-secondaire");
                listeAvisBox.getChildren().add(l);
            } else {
                for (Avis a : avisList) {
                    listeAvisBox.getChildren().add(creerCarteAvis(a));
                }
            }

            List<SignalRecu> signaux = dao.findSignalementsRecus(u.getId());
            listeSignalementsBox.getChildren().clear();
            if (signaux.isEmpty()) {
                Label l = new Label("Aucun signalement reçu.");
                l.getStyleClass().add("texte-secondaire");
                listeSignalementsBox.getChildren().add(l);
            } else {
                for (SignalRecu s : signaux) {
                    listeSignalementsBox.getChildren().add(creerCarteSignalement(s));
                }
            }
        } catch (DataAccessException e) {
            AlertUtil.erreur(e);
        }
    }

    private VBox creerCarteAvis(Avis a) {
        VBox box = new VBox(6);
        box.getStyleClass().add("carte-grise");
        box.setPadding(new Insets(12, 16, 12, 16));

        HBox top = new HBox(10);
        top.setAlignment(Pos.CENTER_LEFT);
        Label nom = new Label(a.getClientNom());
        nom.setStyle("-fx-font-weight: bold; -fx-font-size: 13.5px; -fx-text-fill: #24192C;");
        HBox.setHgrow(nom, Priority.ALWAYS);
        nom.setMaxWidth(Double.MAX_VALUE);

        Label note = new Label("★".repeat(a.getNote()) + " " + a.getNote() + "/5");
        note.setStyle("-fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: #351C4D;");
        top.getChildren().addAll(nom, note);

        Label comm = new Label(a.getCommentaire() != null ? a.getCommentaire() : "");
        comm.setWrapText(true);
        comm.setStyle("-fx-font-size: 12.5px; -fx-text-fill: #24192C;");

        String dStr = a.getDateAvis() != null ? a.getDateAvis().format(DATE_FMT) : "";
        Label date = new Label(dStr);
        date.getStyleClass().add("texte-secondaire");

        box.getChildren().addAll(top, comm, date);
        return box;
    }

    private VBox creerCarteSignalement(SignalRecu s) {
        VBox box = new VBox(6);
        box.getStyleClass().add("carte-grise");
        box.setPadding(new Insets(12, 14, 12, 14));

        Label titre = new Label("#" + s.id + " · " + s.clientNom);
        titre.setStyle("-fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: #24192C;");

        Label badge = new Label(s.statut.name());
        badge.setMaxWidth(Double.MAX_VALUE);
        badge.getStyleClass().add(switch (s.statut) {
            case EN_ATTENTE -> "badge-ambre";
            case TRAITEE -> "badge-violet";
            case REJETEE -> "badge-neutre";
        });

        Label motif = new Label(s.motif);
        motif.setWrapText(true);
        motif.setStyle("-fx-font-size: 12px; -fx-text-fill: #24192C;");

        String decTexte = s.decision != null && !s.decision.isEmpty() ? s.decision : "En cours d'examen";
        Label dec = new Label("Décision Admin : " + decTexte);
        dec.getStyleClass().add("texte-secondaire");

        box.getChildren().addAll(titre, badge, motif, dec);
        return box;
    }

    private static class TechAvisSignalDAO extends BaseDAO {
        TechAvisSignalDAO() {
            super("les avis et signalements du technicien");
        }

        double getScoreTechnicien(int technicienId) {
            return queryOne("SELECT score_moyenne FROM technicien WHERE id = ?",
                    rs -> rs.getDouble("score_moyenne"), technicienId).orElse(0.0);
        }

        List<SignalRecu> findSignalementsRecus(int technicienId) {
            return queryList(
                    "SELECT r.id, r.motif, r.statut, r.decision, uc.nom_complet AS client_nom "
                            + "FROM reclamation r JOIN utilisateur uc ON r.client_id = uc.id "
                            + "WHERE r.technicien_id = ? ORDER BY r.date_reclamation DESC, r.id DESC",
                    rs -> new SignalRecu(
                            rs.getInt("id"),
                            rs.getString("client_nom"),
                            rs.getString("motif"),
                            getEnum(rs, "statut", StatutReclamation.class),
                            rs.getString("decision")
                    ), technicienId);
        }
    }

    private record SignalRecu(int id, String clientNom, String motif,
                              StatutReclamation statut, String decision) {}
}
