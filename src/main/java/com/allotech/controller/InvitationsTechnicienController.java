package com.allotech.controller;

import com.allotech.model.InvitationDemande;
import com.allotech.model.StatutDemande;
import com.allotech.service.TechnicienService;
import com.allotech.util.AlertUtil;
import com.allotech.util.DataAccessException;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Controleur des invitations recues par le technicien (RF23, RF24, RF25, RG9, RG10).
 */
public class InvitationsTechnicienController {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @FXML private ListView<InvitationDemande> listEnAttente;
    @FXML private ListView<InvitationDemande> listHistorique;
    @FXML private Label lblCompteurAttente;

    private final TechnicienService technicienService = new TechnicienService();
    private int technicienId;
    private Runnable onInvitationAcceptee;

    public void setOnInvitationAcceptee(Runnable callback) {
        this.onInvitationAcceptee = callback;
    }

    @FXML
    private void initialize() {
        listEnAttente.setPlaceholder(new Label("Aucune invitation en attente pour le moment."));
        listHistorique.setPlaceholder(new Label("Aucune demande expirée ou traitée."));

        listEnAttente.setCellFactory(lv -> new InvitationEnAttenteCell());
        listHistorique.setCellFactory(lv -> new HistoriqueCell());

        initTechnicien(P4Context.technicienId());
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
            List<InvitationDemande> toutes = technicienService.listerInvitations(technicienId);
            List<InvitationDemande> enAttente = toutes.stream()
                    .filter(i -> i.getStatut() == StatutDemande.EN_ATTENTE)
                    .toList();
            List<InvitationDemande> autres = toutes.stream()
                    .filter(i -> i.getStatut() != StatutDemande.EN_ATTENTE)
                    .toList();

            listEnAttente.getItems().setAll(enAttente);
            listHistorique.getItems().setAll(autres);
            lblCompteurAttente.setText(enAttente.size() + " invitation(s) en attente");
        } catch (DataAccessException e) {
            AlertUtil.erreur(e);
        }
    }

    private class InvitationEnAttenteCell extends ListCell<InvitationDemande> {
        @Override
        protected void updateItem(InvitationDemande inv, boolean empty) {
            super.updateItem(inv, empty);
            if (empty || inv == null) {
                setGraphic(null);
                return;
            }

            Label client = new Label(inv.getClientNom() + (inv.getClientVille() != null ? " (" + inv.getClientVille() + ")" : ""));
            client.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: #351C4D;");

            Label badge = new Label("EN_ATTENTE");
            badge.setStyle("-fx-background-color: #EA580C; -fx-text-fill: #FFFFFF; -fx-padding: 3 10; -fx-background-radius: 999; -fx-font-size: 11px; -fx-font-weight: bold;");

            Region sp = new Region();
            HBox.setHgrow(sp, Priority.ALWAYS);
            HBox header = new HBox(8, client, sp, badge);
            header.setAlignment(Pos.CENTER_LEFT);

            Label titre = new Label(inv.getTitreProbleme());
            titre.setStyle("-fx-font-weight: bold; -fx-text-fill: #4A1D4A;");

            Label desc = new Label(inv.getDescriptionProbleme());
            desc.setWrapText(true);
            desc.setStyle("-fx-text-fill: #24192C; -fx-font-size: 12.5px;");

            String dateStr = inv.getDateCreation() != null ? "Reçue le " + inv.getDateCreation().format(FMT) : "";
            Label date = new Label(dateStr);
            date.setStyle("-fx-text-fill: #6B6472; -fx-font-size: 11px;");

            TextField txtMotif = new TextField();
            txtMotif.setPromptText("Motif du refus (obligatoire pour refuser)");
            txtMotif.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #D8CEDE; -fx-border-radius: 8; -fx-padding: 7 10;");

            Button btnAccepter = new Button("✓ Accepter");
            btnAccepter.setStyle("-fx-background-color: #DCFCE7; -fx-text-fill: #166534; -fx-font-weight: bold; -fx-background-radius: 8; -fx-padding: 7 14; -fx-cursor: hand;");
            HBox.setHgrow(btnAccepter, Priority.ALWAYS);
            btnAccepter.setMaxWidth(Double.MAX_VALUE);
            btnAccepter.setOnAction(e -> {
                try {
                    technicienService.accepterInvitation(inv.getDemandeId(), technicienId);
                    AlertUtil.succes("Invitation acceptée ! La conversation avec le client est maintenant ouverte.");
                    rafraichir();
                    if (onInvitationAcceptee != null) {
                        onInvitationAcceptee.run();
                    }
                } catch (RuntimeException ex) {
                    AlertUtil.erreur(ex.getMessage());
                }
            });

            Button btnRefuser = new Button("✕ Refuser (Motif obligatoire)");
            btnRefuser.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #FCA5A5; -fx-border-radius: 8; -fx-background-radius: 8; -fx-text-fill: #B91C1C; -fx-font-weight: bold; -fx-padding: 7 14; -fx-cursor: hand;");
            HBox.setHgrow(btnRefuser, Priority.ALWAYS);
            btnRefuser.setMaxWidth(Double.MAX_VALUE);
            btnRefuser.setOnAction(e -> {
                try {
                    technicienService.refuserInvitation(inv.getDemandeId(), technicienId, txtMotif.getText());
                    AlertUtil.info("L'invitation a été refusée.");
                    rafraichir();
                } catch (RuntimeException ex) {
                    AlertUtil.erreur(ex.getMessage());
                }
            });

            HBox actions = new HBox(10, btnAccepter, btnRefuser);
            VBox carte = new VBox(8, header, titre, desc, date, txtMotif, actions);
            carte.setPadding(new Insets(12));
            carte.setStyle("-fx-background-color: #FAF7FC; -fx-border-color: #EADCF0; -fx-border-radius: 12; -fx-background-radius: 12;");
            setGraphic(carte);
        }
    }

    private static class HistoriqueCell extends ListCell<InvitationDemande> {
        @Override
        protected void updateItem(InvitationDemande inv, boolean empty) {
            super.updateItem(inv, empty);
            if (empty || inv == null) {
                setGraphic(null);
                return;
            }

            Label titre = new Label(inv.getClientNom() + " — " + inv.getTitreProbleme());
            titre.setStyle("-fx-font-weight: bold; -fx-text-fill: #351C4D;");

            String couleurBadge = switch (inv.getStatut()) {
                case ACCEPTEE -> "#16A34A";
                case REFUSEE -> "#B91C1C";
                case EXPIREE, ANNULEE -> "#6B6472";
                default -> "#EA580C";
            };
            Label badge = new Label(inv.getStatut().name());
            badge.setStyle("-fx-background-color: " + couleurBadge + "; -fx-text-fill: #FFFFFF; -fx-padding: 2 9; -fx-background-radius: 999; -fx-font-size: 10.5px; -fx-font-weight: bold;");

            Region sp = new Region();
            HBox.setHgrow(sp, Priority.ALWAYS);
            HBox top = new HBox(8, titre, sp, badge);
            top.setAlignment(Pos.CENTER_LEFT);

            String detail = switch (inv.getStatut()) {
                case EXPIREE -> "Délai de réponse dépassé — Aucun bouton d'acceptation disponible.";
                case REFUSEE -> "Motif : " + (inv.getMotifRefus() != null ? inv.getMotifRefus() : "—");
                case ACCEPTEE -> inv.getPrixConvenu() != null
                        ? "Acceptée • Prix convenu : " + inv.getPrixConvenu().stripTrailingZeros().toPlainString() + " DH"
                        : "Acceptée • Conversation ouverte";
                case ANNULEE -> "Annulée par le client";
                default -> "";
            };
            Label sub = new Label(detail);
            sub.setWrapText(true);
            sub.setStyle("-fx-text-fill: #6B6472; -fx-font-size: 12px;");

            VBox carte = new VBox(5, top, sub);
            carte.setPadding(new Insets(10));
            carte.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #E5E5E5; -fx-border-radius: 10; -fx-background-radius: 10;");
            setGraphic(carte);
        }
    }
}
