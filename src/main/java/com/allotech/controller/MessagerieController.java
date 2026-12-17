package com.allotech.controller;

import com.allotech.model.Demande;
import com.allotech.model.Message;
import com.allotech.model.Offre;
import com.allotech.model.StatutDemande;
import com.allotech.model.StatutOffre;
import com.allotech.model.Utilisateur;
import com.allotech.service.DemandeService;
import com.allotech.service.MessagerieService;
import com.allotech.service.Session;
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
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.Optional;

/**
 * Controleur de la page Messagerie & Demandes du client (Figma 06, RF14-RF16, RF42).
 */
public class MessagerieController {

    @FXML private Button btnToutes;
    @FXML private Button btnConversations;
    @FXML private Button btnDemandesSeules;
    @FXML private Label lblTitreListe;
    @FXML private VBox listeDemandesBox;

    @FXML private StackPane avatarChatContainer;
    @FXML private Label lblChatNom;
    @FXML private Label lblChatStatut;
    @FXML private Label lblBandeauPrix;
    @FXML private VBox messagesBox;
    @FXML private VBox carteOffreBox;
    @FXML private Label lblOffreTitre;
    @FXML private Label lblOffreStatut;
    @FXML private TextField txtPrixOffre;
    @FXML private Button btnProposerPrix;
    @FXML private TextField txtMessage;
    @FXML private Button btnEnvoyerMsg;

    private final DemandeService demandeService = new DemandeService();
    private final MessagerieService messagerieService = new MessagerieService();

    private String filtre = "TOUTES";
    private Demande demandeSelectionnee;

    @FXML
    private void initialize() {
        appliquerFiltre("TOUTES");
    }

    @FXML
    private void filtrerToutes() {
        appliquerFiltre("TOUTES");
    }

    @FXML
    private void filtrerConversations() {
        appliquerFiltre("CONVERSATIONS");
    }

    @FXML
    private void filtrerDemandesSeulement() {
        appliquerFiltre("DEMANDES");
    }

    private void appliquerFiltre(String nouveau) {
        this.filtre = nouveau;
        setSegmentStyle(btnToutes, "TOUTES".equals(filtre));
        setSegmentStyle(btnConversations, "CONVERSATIONS".equals(filtre));
        setSegmentStyle(btnDemandesSeules, "DEMANDES".equals(filtre));
        rafraichir();
    }

    private void setSegmentStyle(Button b, boolean actif) {
        b.getStyleClass().removeAll("segment-actif", "segment-inactif");
        b.getStyleClass().add(actif ? "segment-actif" : "segment-inactif");
    }

    private void rafraichir() {
        Utilisateur u = Session.getUtilisateur();
        if (u == null) {
            return;
        }
        try {
            List<Demande> toutes = demandeService.listerDemandesClient(u.getId());
            List<Demande> filtrees = toutes.stream().filter(d -> {
                if ("CONVERSATIONS".equals(filtre)) return d.getStatut() == StatutDemande.ACCEPTEE;
                if ("DEMANDES".equals(filtre)) return d.getStatut() != StatutDemande.ACCEPTEE;
                return true;
            }).toList();

            lblTitreListe.setText("Demandes envoyées · " + filtrees.size());
            listeDemandesBox.getChildren().clear();

            if (filtrees.isEmpty()) {
                Label vide = new Label("Aucune demande dans cette catégorie.");
                vide.getStyleClass().add("texte-secondaire");
                listeDemandesBox.getChildren().add(vide);
                demandeSelectionnee = null;
                chargerChat();
                return;
            }

            if (demandeSelectionnee != null) {
                int cibleId = demandeSelectionnee.getId();
                demandeSelectionnee = filtrees.stream()
                        .filter(d -> d.getId() == cibleId)
                        .findFirst()
                        .orElse(filtrees.get(0));
            } else {
                demandeSelectionnee = filtrees.stream()
                        .filter(d -> d.getStatut() == StatutDemande.ACCEPTEE)
                        .findFirst()
                        .orElse(filtrees.get(0));
            }

            for (Demande d : filtrees) {
                listeDemandesBox.getChildren().add(creerCarteDemande(d, u.getId()));
            }
            chargerChat();
        } catch (DataAccessException e) {
            AlertUtil.erreur(e);
        }
    }

    private VBox creerCarteDemande(Demande d, int clientId) {
        boolean sel = demandeSelectionnee != null && demandeSelectionnee.getId() == d.getId();
        VBox box = new VBox(8);
        box.setPadding(new Insets(12, 14, 12, 14));
        box.setStyle(sel
                ? "-fx-background-color: #F6D5F7; -fx-background-radius: 16px; -fx-cursor: hand;"
                : "-fx-background-color: #DFDFE4; -fx-background-radius: 16px; -fx-cursor: hand;");

        HBox top = new HBox(10);
        top.setAlignment(Pos.CENTER_LEFT);
        var av = UiIcons.createAvatarNode(d.getTechnicienPhoto(), d.getTechnicienNom(), 18);
        Label nom = new Label(d.getTechnicienNom());
        nom.setStyle("-fx-font-weight: bold; -fx-font-size: 13.5px; -fx-text-fill: #24192C;");
        HBox.setHgrow(nom, Priority.ALWAYS);
        nom.setMaxWidth(Double.MAX_VALUE);

        Label badge = new Label(d.getStatut().name());
        badge.getStyleClass().add(classeBadge(d.getStatut()));
        top.getChildren().addAll(av, nom, badge);

        Label meta = new Label(d.getCategorieNom() + " · " + d.getProblemeTitre());
        meta.setStyle("-fx-font-size: 12px; -fx-text-fill: #24192C;");
        box.getChildren().addAll(top, meta);

        if (d.getStatut() == StatutDemande.EN_ATTENTE) {
            Button btnAnnuler = new Button("Annuler la demande");
            btnAnnuler.getStyleClass().add("bouton-contour-rouge");
            btnAnnuler.setMaxWidth(Double.MAX_VALUE);
            btnAnnuler.setOnAction(e -> {
                e.consume();
                if (AlertUtil.confirmer("Annuler cette demande ?")) {
                    try {
                        demandeService.annulerDemande(d.getId(), clientId);
                        rafraichir();
                    } catch (IllegalArgumentException ex) {
                        AlertUtil.erreur(ex.getMessage());
                    } catch (DataAccessException ex) {
                        AlertUtil.erreur(ex);
                    }
                }
            });
            box.getChildren().add(btnAnnuler);
        } else if (d.getStatut() == StatutDemande.ACCEPTEE) {
            Label info = new Label("Conversation ouverte →");
            info.setStyle("-fx-font-weight: bold; -fx-font-size: 11px; -fx-text-fill: #351C4D;");
            HBox row = new HBox();
            row.setAlignment(Pos.CENTER_RIGHT);
            row.getChildren().add(info);
            box.getChildren().add(row);
        } else if (d.getStatut() == StatutDemande.REFUSEE) {
            Label motif = new Label("Motif : " + (d.getMotifRefus() != null ? d.getMotifRefus() : "Non précisé"));
            motif.setStyle("-fx-text-fill: #B91C1C; -fx-font-size: 11px;");
            motif.setWrapText(true);
            box.getChildren().add(motif);
        } else if (d.getStatut() == StatutDemande.ANNULEE) {
            Label note = new Label("Annulée par vous · Aucun échange ouvert");
            note.getStyleClass().add("texte-secondaire");
            box.getChildren().add(note);
        } else if (d.getStatut() == StatutDemande.EXPIREE) {
            Label note = new Label("Délai de réponse dépassé");
            note.getStyleClass().add("texte-secondaire");
            box.getChildren().add(note);
        }

        box.setOnMouseClicked(e -> {
            demandeSelectionnee = d;
            rafraichir();
        });
        return box;
    }

    private void chargerChat() {
        messagesBox.getChildren().clear();
        boolean ouverte = demandeSelectionnee != null
                && demandeSelectionnee.getStatut() == StatutDemande.ACCEPTEE
                && demandeSelectionnee.getConversationId() != null;

        if (!ouverte) {
            avatarChatContainer.getChildren().clear();
            lblChatNom.setText(demandeSelectionnee != null
                    ? demandeSelectionnee.getTechnicienNom() + " · " + demandeSelectionnee.getCategorieNom()
                    : "Messagerie");
            lblChatStatut.setText(demandeSelectionnee != null
                    ? "Statut : " + demandeSelectionnee.getStatut().getLibelle() + " — Aucune conversation ouverte"
                    : "Sélectionnez une demande acceptée pour discuter.");
            lblBandeauPrix.setVisible(false);
            lblBandeauPrix.setManaged(false);
            carteOffreBox.setVisible(false);
            carteOffreBox.setManaged(false);
            txtPrixOffre.setDisable(true);
            btnProposerPrix.setDisable(true);
            txtMessage.setDisable(true);
            btnEnvoyerMsg.setDisable(true);
            return;
        }

        avatarChatContainer.getChildren().setAll(UiIcons.createAvatarNode(
                demandeSelectionnee.getTechnicienPhoto(), demandeSelectionnee.getTechnicienNom(), 18));
        lblChatNom.setText(demandeSelectionnee.getTechnicienNom() + " · " + demandeSelectionnee.getCategorieNom());
        lblChatStatut.setText("ACCEPTEE · Conversation ouverte");

        boolean prixVerrouille = demandeSelectionnee.getPrixConvenu() != null;
        if (prixVerrouille) {
            lblBandeauPrix.setText(String.format("🔒 Prix convenu et verrouillé : %.0f DH",
                    demandeSelectionnee.getPrixConvenu()));
            lblBandeauPrix.setVisible(true);
            lblBandeauPrix.setManaged(true);
        } else {
            lblBandeauPrix.setVisible(false);
            lblBandeauPrix.setManaged(false);
        }

        txtPrixOffre.setDisable(prixVerrouille);
        btnProposerPrix.setDisable(prixVerrouille);
        txtMessage.setDisable(false);
        btnEnvoyerMsg.setDisable(false);

        Utilisateur u = Session.getUtilisateur();
        int clientId = u != null ? u.getId() : 0;
        int convId = demandeSelectionnee.getConversationId();

        List<Message> msgs = messagerieService.listerMessages(convId, clientId);
        for (Message m : msgs) {
            boolean moi = m.getExpediteurId() == clientId;
            HBox row = new HBox();
            row.setAlignment(moi ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);
            Label bulle = new Label(m.getContenu());
            bulle.setWrapText(true);
            bulle.setMaxWidth(360);
            bulle.getStyleClass().add(moi ? "bulle-moi" : "bulle-autre");
            row.getChildren().add(bulle);
            messagesBox.getChildren().add(row);
        }

        Optional<Offre> optOffre = messagerieService.trouverDerniereOffre(convId);
        if (optOffre.isPresent()) {
            Offre o = optOffre.get();
            carteOffreBox.setVisible(true);
            carteOffreBox.setManaged(true);
            lblOffreTitre.setText(String.format("Offre proposée par le client : %.0f DH", o.getMontant()));
            if (o.getStatut() == StatutOffre.ACCEPTEE) {
                lblOffreStatut.setText("Statut : ACCEPTÉE par le technicien");
                lblOffreStatut.getStyleClass().setAll("badge-vert");
            } else if (o.getStatut() == StatutOffre.PROPOSEE) {
                lblOffreStatut.setText("Statut : EN ATTENTE de réponse du technicien");
                lblOffreStatut.getStyleClass().setAll("badge-ambre");
            } else {
                lblOffreStatut.setText("Statut : " + o.getStatut().getLibelle());
                lblOffreStatut.getStyleClass().setAll("badge-neutre");
            }
        } else {
            carteOffreBox.setVisible(false);
            carteOffreBox.setManaged(false);
        }
    }

    @FXML
    private void proposerPrix() {
        if (demandeSelectionnee == null || demandeSelectionnee.getConversationId() == null) {
            return;
        }
        Utilisateur u = Session.getUtilisateur();
        if (u == null) {
            return;
        }
        try {
            double montant = Double.parseDouble(txtPrixOffre.getText().trim().replace(',', '.'));
            messagerieService.proposerPrix(demandeSelectionnee.getConversationId(), u.getId(), montant);
            txtPrixOffre.clear();
            rafraichir();
        } catch (NumberFormatException e) {
            AlertUtil.erreur("Saisissez un montant numérique valide en DH (ex : 350).");
        } catch (IllegalArgumentException e) {
            AlertUtil.erreur(e.getMessage());
        } catch (DataAccessException e) {
            AlertUtil.erreur(e);
        }
    }

    @FXML
    private void envoyerMessage() {
        if (demandeSelectionnee == null || demandeSelectionnee.getConversationId() == null) {
            return;
        }
        if (!Validator.estNonVide(txtMessage.getText())) {
            return;
        }
        Utilisateur u = Session.getUtilisateur();
        if (u == null) {
            return;
        }
        try {
            messagerieService.envoyerMessage(
                    demandeSelectionnee.getConversationId(), u.getId(), txtMessage.getText());
            txtMessage.clear();
            chargerChat();
        } catch (IllegalArgumentException e) {
            AlertUtil.erreur(e.getMessage());
        } catch (DataAccessException e) {
            AlertUtil.erreur(e);
        }
    }

    private static String classeBadge(StatutDemande st) {
        return switch (st) {
            case ACCEPTEE -> "badge-vert";
            case EN_ATTENTE -> "badge-ambre";
            case REFUSEE, ANNULEE, EXPIREE -> "badge-neutre";
        };
    }
}
