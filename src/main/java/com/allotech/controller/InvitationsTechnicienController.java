package com.allotech.controller;

import com.allotech.dao.BaseDAO;
import com.allotech.model.StatutDemande;
import com.allotech.model.StatutOffre;
import com.allotech.model.TypeNotification;
import com.allotech.model.Utilisateur;
import com.allotech.service.NotificationService;
import com.allotech.service.Session;
import com.allotech.service.TechnicienService;
import com.allotech.util.AlertUtil;
import com.allotech.util.DataAccessException;
import com.allotech.util.UiIcons;
import com.allotech.util.Validator;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Controleur de l'ecran "Messages & Invitations" du technicien (Figma 13, RF23-RF26, RF43).
 */
public class InvitationsTechnicienController {

    @FXML private VBox listeInvitationsBox;
    @FXML private VBox listeExpireesBox;
    @FXML private Label lblTitreChat;
    @FXML private Label lblSousTitreChat;
    @FXML private Label lblBandeauPrix;
    @FXML private VBox messagesBox;
    @FXML private VBox carteOffreBox;
    @FXML private Label lblOffreMontant;
    @FXML private Button btnAccepterOffre;
    @FXML private Button btnRefuserOffre;
    @FXML private TextField txtMessage;
    @FXML private Button btnEnvoyerMsg;

    private final TechnicienService technicienService = new TechnicienService();
    private final NotificationService notificationService = new NotificationService();
    private final TechMessagerieDAO msgDAO = new TechMessagerieDAO();

    private InvitationItem conversationSelectionnee;
    private OffreActive offreActive;

    @FXML
    private void initialize() {
        rafraichirTout();
    }

    private void rafraichirTout() {
        Utilisateur u = Session.getUtilisateur();
        if (u == null) {
            return;
        }
        try {
            msgDAO.expirerEnRetard();
            List<InvitationItem> toutes = msgDAO.findByTechnicien(u.getId());

            listeInvitationsBox.getChildren().clear();
            listeExpireesBox.getChildren().clear();

            InvitationItem premiereAcceptee = null;
            for (InvitationItem item : toutes) {
                if (item.statut == StatutDemande.EN_ATTENTE) {
                    listeInvitationsBox.getChildren().add(creerCarteEnAttente(item, u.getId()));
                } else if (item.statut == StatutDemande.ACCEPTEE) {
                    if (premiereAcceptee == null) {
                        premiereAcceptee = item;
                    }
                    listeInvitationsBox.getChildren().add(creerCarteAcceptee(item));
                } else if (item.statut == StatutDemande.EXPIREE) {
                    listeExpireesBox.getChildren().add(creerCarteExpiree(item));
                }
            }

            if (listeInvitationsBox.getChildren().isEmpty()) {
                Label l = new Label("Aucune invitation en attente ou conversation active.");
                l.getStyleClass().add("texte-secondaire");
                listeInvitationsBox.getChildren().add(l);
            }
            if (listeExpireesBox.getChildren().isEmpty()) {
                Label l = new Label("Aucune demande expirée.");
                l.getStyleClass().add("texte-secondaire");
                listeExpireesBox.getChildren().add(l);
            }

            if (conversationSelectionnee != null) {
                int idCible = conversationSelectionnee.demandeId;
                conversationSelectionnee = toutes.stream()
                        .filter(i -> i.demandeId == idCible && i.statut == StatutDemande.ACCEPTEE)
                        .findFirst()
                        .orElse(premiereAcceptee);
            } else {
                conversationSelectionnee = premiereAcceptee;
            }
            chargerConversationActive();
        } catch (DataAccessException e) {
            AlertUtil.erreur(e);
        }
    }

    private VBox creerCarteEnAttente(InvitationItem item, int technicienId) {
        VBox box = new VBox(10);
        box.getStyleClass().add("carte-grise");
        box.setPadding(new Insets(14));

        HBox head = new HBox(10);
        head.setAlignment(Pos.CENTER_LEFT);
        var av = UiIcons.createAvatarNode(item.clientPhoto, item.clientNom, 18);
        Label nom = new Label(item.clientNom);
        nom.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: #24192C;");
        HBox.setHgrow(nom, Priority.ALWAYS);
        nom.setMaxWidth(Double.MAX_VALUE);
        Label badge = new Label("EN_ATTENTE");
        badge.getStyleClass().add("badge-ambre");
        head.getChildren().addAll(av, nom, badge);

        Label titre = new Label(item.titre);
        titre.setStyle("-fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: #351C4D;");
        Label desc = new Label(item.description);
        desc.setWrapText(true);
        desc.getStyleClass().add("texte-secondaire");

        TextField txtMotif = new TextField();
        txtMotif.setPromptText("Motif du refus (obligatoire)");
        txtMotif.setStyle("-fx-background-color: #FFFFFF; -fx-background-radius: 16px; -fx-padding: 7px 14px; -fx-font-size: 12px;");

        HBox btns = new HBox(10);
        Button btnAcc = new Button("✓ Accepter");
        btnAcc.getStyleClass().add("bouton-succes");
        btnAcc.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(btnAcc, Priority.ALWAYS);
        btnAcc.setOnAction(e -> {
            try {
                technicienService.accepterDemande(item.demandeId, technicienId);
                AlertUtil.succes("Invitation acceptée ! La conversation avec " + item.clientNom + " est ouverte.");
                rafraichirTout();
            } catch (IllegalArgumentException ex) {
                AlertUtil.erreur(ex.getMessage());
            } catch (DataAccessException ex) {
                AlertUtil.erreur(ex);
            }
        });

        Button btnRef = new Button("✕ Refuser (Motif obligatoire)");
        btnRef.setStyle("-fx-background-color: #FFFFFF; -fx-text-fill: #B91C1C; -fx-font-weight: bold; -fx-font-size: 12px; -fx-background-radius: 20px; -fx-padding: 8px 14px; -fx-cursor: hand;");
        btnRef.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(btnRef, Priority.ALWAYS);
        btnRef.setOnAction(e -> {
            try {
                technicienService.refuserDemande(item.demandeId, technicienId, txtMotif.getText());
                AlertUtil.info("Invitation refusée.");
                rafraichirTout();
            } catch (IllegalArgumentException ex) {
                AlertUtil.erreur(ex.getMessage());
            } catch (DataAccessException ex) {
                AlertUtil.erreur(ex);
            }
        });

        btns.getChildren().addAll(btnAcc, btnRef);
        box.getChildren().addAll(head, titre, desc, txtMotif, btns);
        return box;
    }

    private VBox creerCarteAcceptee(InvitationItem item) {
        boolean sel = conversationSelectionnee != null && conversationSelectionnee.demandeId == item.demandeId;
        VBox box = new VBox(6);
        box.setPadding(new Insets(12, 14, 12, 14));
        box.setStyle(sel
                ? "-fx-background-color: #F6D5F7; -fx-background-radius: 14px; -fx-cursor: hand;"
                : "-fx-background-color: #F4F4F6; -fx-background-radius: 14px; -fx-cursor: hand;");

        HBox head = new HBox(10);
        head.setAlignment(Pos.CENTER_LEFT);
        var av = UiIcons.createAvatarNode(item.clientPhoto, item.clientNom, 16);
        Label nom = new Label(item.clientNom + " · " + item.titre);
        nom.setStyle("-fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: #24192C;");
        HBox.setHgrow(nom, Priority.ALWAYS);
        nom.setMaxWidth(Double.MAX_VALUE);
        Label badge = new Label("ACCEPTEE");
        badge.getStyleClass().add("badge-vert");
        head.getChildren().addAll(av, nom, badge);

        box.getChildren().add(head);
        box.setOnMouseClicked(e -> {
            conversationSelectionnee = item;
            rafraichirTout();
        });
        return box;
    }

    private VBox creerCarteExpiree(InvitationItem item) {
        VBox box = new VBox(4);
        box.setStyle("-fx-background-color: #ECECEE; -fx-background-radius: 14px; -fx-padding: 12px 14px;");
        HBox head = new HBox(10);
        head.setAlignment(Pos.CENTER_LEFT);
        var av = UiIcons.createAvatarNode(item.clientPhoto, item.clientNom, 16);
        Label titre = new Label(item.clientNom + " · " + item.titre);
        titre.setStyle("-fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: #24192C;");
        head.getChildren().addAll(av, titre);
        Label note = new Label("Délai de réponse dépassé · Aucun bouton d'acceptation disponible");
        note.getStyleClass().add("texte-secondaire");
        box.getChildren().addAll(head, note);
        return box;
    }

    private void chargerConversationActive() {
        messagesBox.getChildren().clear();
        if (conversationSelectionnee == null || conversationSelectionnee.conversationId == null) {
            lblTitreChat.setText("Messagerie Client & Validation d'Offre de Prix");
            lblSousTitreChat.setText("Sélectionnez une demande acceptée pour discuter.");
            lblBandeauPrix.setVisible(false);
            lblBandeauPrix.setManaged(false);
            carteOffreBox.setVisible(false);
            carteOffreBox.setManaged(false);
            txtMessage.setDisable(true);
            btnEnvoyerMsg.setDisable(true);
            return;
        }

        txtMessage.setDisable(false);
        btnEnvoyerMsg.setDisable(false);
        lblTitreChat.setText("Messagerie Client & Validation d'Offre de Prix");
        lblSousTitreChat.setText(conversationSelectionnee.clientNom + " · Demande ACCEPTEE");

        if (conversationSelectionnee.prixConvenu != null) {
            lblBandeauPrix.setText(String.format("🔒 Prix convenu et verrouillé : %.0f DH", conversationSelectionnee.prixConvenu));
            lblBandeauPrix.setVisible(true);
            lblBandeauPrix.setManaged(true);
        } else {
            lblBandeauPrix.setVisible(false);
            lblBandeauPrix.setManaged(false);
        }

        Utilisateur u = Session.getUtilisateur();
        int monId = u != null ? u.getId() : 0;
        List<MsgLine> msgs = msgDAO.findMessages(conversationSelectionnee.conversationId);
        for (MsgLine m : msgs) {
            boolean moi = m.expediteurId == monId;
            HBox row = new HBox();
            row.setAlignment(moi ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);
            Label bulle = new Label(m.contenu);
            bulle.setWrapText(true);
            bulle.setMaxWidth(360);
            bulle.getStyleClass().add(moi ? "bulle-moi" : "bulle-autre");
            row.getChildren().add(bulle);
            messagesBox.getChildren().add(row);
        }

        offreActive = msgDAO.findOffreProposee(conversationSelectionnee.conversationId).orElse(null);
        if (offreActive != null && conversationSelectionnee.prixConvenu == null) {
            lblOffreMontant.setText(String.format("Nouvelle offre proposée par le client : %.0f DH", offreActive.montant));
            btnAccepterOffre.setText(String.format("✓ Accepter l'offre (%.0f DH)", offreActive.montant));
            carteOffreBox.setVisible(true);
            carteOffreBox.setManaged(true);
        } else {
            carteOffreBox.setVisible(false);
            carteOffreBox.setManaged(false);
        }
    }

    @FXML
    private void envoyerMessage() {
        if (conversationSelectionnee == null || conversationSelectionnee.conversationId == null) {
            return;
        }
        String texte = txtMessage.getText();
        if (!Validator.estNonVide(texte)) {
            return;
        }
        Utilisateur u = Session.getUtilisateur();
        if (u == null) {
            return;
        }
        try {
            msgDAO.envoyerMessage(conversationSelectionnee.conversationId, u.getId(), texte.trim());
            txtMessage.clear();
            chargerConversationActive();
        } catch (DataAccessException e) {
            AlertUtil.erreur(e);
        }
    }

    @FXML
    private void accepterOffre() {
        if (offreActive == null || conversationSelectionnee == null) {
            return;
        }
        try {
            msgDAO.accepterOffre(offreActive.id, conversationSelectionnee.demandeId, offreActive.montant);
            notificationService.envoyer(
                    conversationSelectionnee.clientId,
                    TypeNotification.OFFRE_ACCEPTEE,
                    String.format("Votre offre de %.0f DH a été acceptée par le technicien !", offreActive.montant),
                    offreActive.id);
            AlertUtil.succes("Offre acceptée ! Le prix convenu est verrouillé.");
            rafraichirTout();
        } catch (DataAccessException e) {
            AlertUtil.erreur(e);
        }
    }

    @FXML
    private void refuserOffre() {
        if (offreActive == null || conversationSelectionnee == null) {
            return;
        }
        try {
            msgDAO.refuserOffre(offreActive.id);
            notificationService.envoyer(
                    conversationSelectionnee.clientId,
                    TypeNotification.OFFRE_REFUSEE,
                    String.format("Votre offre de %.0f DH a été refusée par le technicien.", offreActive.montant),
                    offreActive.id);
            AlertUtil.info("Offre refusée. Le client peut proposer un nouveau montant.");
            rafraichirTout();
        } catch (DataAccessException e) {
            AlertUtil.erreur(e);
        }
    }

    /** DAO autonome pour eviter le couplage compile-time avec P5. */
    private static class TechMessagerieDAO extends BaseDAO {
        TechMessagerieDAO() {
            super("les invitations et messages");
        }

        void expirerEnRetard() {
            executeUpdate("UPDATE demande SET statut = 'EXPIREE' WHERE statut = 'EN_ATTENTE' AND date_expiration <= NOW()");
        }

        List<InvitationItem> findByTechnicien(int techId) {
            return queryList(
                    "SELECT d.id AS demande_id, d.statut, d.prix_convenu, "
                            + "p.client_id, p.titre, p.description, "
                            + "uc.nom_complet AS client_nom, uc.photo AS client_photo, "
                            + "c.id AS conv_id "
                            + "FROM demande d "
                            + "JOIN probleme p ON d.probleme_id = p.id "
                            + "JOIN utilisateur uc ON p.client_id = uc.id "
                            + "LEFT JOIN conversation c ON c.demande_id = d.id "
                            + "WHERE d.technicien_id = ? "
                            + "ORDER BY FIELD(d.statut,'EN_ATTENTE','ACCEPTEE','EXPIREE','REFUSEE','ANNULEE'), d.date_creation DESC",
                    rs -> new InvitationItem(
                            rs.getInt("demande_id"),
                            getEnum(rs, "statut", StatutDemande.class),
                            getDoubleOrNull(rs, "prix_convenu"),
                            rs.getInt("client_id"),
                            rs.getString("client_nom"),
                            rs.getString("client_photo"),
                            rs.getString("titre"),
                            rs.getString("description"),
                            getIntegerOrNull(rs, "conv_id")
                    ), techId);
        }

        List<MsgLine> findMessages(int conversationId) {
            return queryList(
                    "SELECT expediteur_id, contenu, date_envoi FROM message WHERE conversation_id = ? ORDER BY date_envoi ASC, id ASC",
                    rs -> new MsgLine(rs.getInt("expediteur_id"), rs.getString("contenu"), getDateTime(rs, "date_envoi")),
                    conversationId);
        }

        void envoyerMessage(int conversationId, int expediteurId, String contenu) {
            executeInsert("INSERT INTO message (conversation_id, expediteur_id, contenu, lu) VALUES (?, ?, ?, FALSE)",
                    conversationId, expediteurId, contenu);
        }

        Optional<OffreActive> findOffreProposee(int conversationId) {
            return queryOne(
                    "SELECT id, montant, statut FROM offre WHERE conversation_id = ? AND statut = 'PROPOSEE' ORDER BY id DESC LIMIT 1",
                    rs -> new OffreActive(rs.getInt("id"), rs.getDouble("montant"), getEnum(rs, "statut", StatutOffre.class)),
                    conversationId);
        }

        void accepterOffre(int offreId, int demandeId, double montant) {
            inTransaction(cnx -> {
                executeUpdate(cnx, "UPDATE offre SET statut = 'ACCEPTEE', date_reponse = NOW() WHERE id = ?", offreId);
                executeUpdate(cnx, "UPDATE demande SET prix_convenu = ? WHERE id = ?", montant, demandeId);
                return null;
            });
        }

        void refuserOffre(int offreId) {
            executeUpdate("UPDATE offre SET statut = 'REFUSEE', date_reponse = NOW() WHERE id = ?", offreId);
        }
    }

    private record InvitationItem(int demandeId, StatutDemande statut, Double prixConvenu,
                                  int clientId, String clientNom, String clientPhoto,
                                  String titre, String description, Integer conversationId) {}

    private record MsgLine(int expediteurId, String contenu, LocalDateTime dateEnvoi) {}

    private record OffreActive(int id, double montant, StatutOffre statut) {}
}
