package com.allotech.controller;

import com.allotech.model.Conversation;
import com.allotech.model.Message;
import com.allotech.model.Offre;
import com.allotech.model.Role;
import com.allotech.model.StatutOffre;
import com.allotech.service.MessagerieService;
import com.allotech.util.AlertUtil;
import javafx.collections.FXCollections;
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
import java.util.Locale;
import java.util.Optional;

/**
 * Controleur de la messagerie et des propositions/validations d'offres de prix (RF16, RF26, RF42, RF43, RG17).
 */
public class MessagerieController {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd/MM HH:mm");

    @FXML private ListView<Conversation> listConversations;
    @FXML private Label lblConversationActive;
    @FXML private Label lblPrixConvenu;
    @FXML private HBox blocPropositionClient;
    @FXML private TextField txtMontantOffre;
    @FXML private Button btnProposerOffre;
    @FXML private HBox blocValidationOffre;
    @FXML private Label lblOffreActive;
    @FXML private Button btnAccepterOffre;
    @FXML private Button btnRefuserOffre;
    @FXML private ListView<Message> listMessages;
    @FXML private TextField txtMessage;

    private final MessagerieService messagerieService = new MessagerieService();
    private int utilisateurConnecteId;
    private Role roleUtilisateur;
    private Conversation conversationCourante;
    private Offre offreActiveCourante;

    @FXML
    public void initialize() {
        listConversations.setPlaceholder(new Label("Aucune conversation ouverte pour le moment."));
        listConversations.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Conversation item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                    setText(null);
                    return;
                }
                String titre = item.getNomCorrespondant() != null
                        ? item.getNomCorrespondant()
                        : ("Conversation #" + item.getId());
                String sousTitre = item.getTitreProbleme() != null
                        ? item.getTitreProbleme()
                        : ("Demande #" + item.getDemandeId());

                Label lblNom = new Label(titre);
                lblNom.setStyle("-fx-font-weight: bold; -fx-text-fill: #351C4D; -fx-font-size: 13px;");
                Label lblPb = new Label(sousTitre);
                lblPb.setStyle("-fx-text-fill: #6B6472; -fx-font-size: 11.5px;");
                VBox infos = new VBox(2, lblNom, lblPb);
                HBox.setHgrow(infos, Priority.ALWAYS);

                HBox row = new HBox(8, infos);
                row.setAlignment(Pos.CENTER_LEFT);
                row.setPadding(new Insets(4));
                if (item.getMessagesNonLus() > 0) {
                    Label badge = new Label(String.valueOf(item.getMessagesNonLus()));
                    badge.setStyle("-fx-background-color: #B76EB8; -fx-text-fill: #FFFFFF; -fx-font-weight: bold; -fx-padding: 2 7; -fx-background-radius: 999; -fx-font-size: 11px;");
                    row.getChildren().add(badge);
                }
                setGraphic(row);
            }
        });

        listMessages.setPlaceholder(new Label("Aucun message échangé pour le moment."));
        listMessages.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Message m, boolean empty) {
                super.updateItem(m, empty);
                if (empty || m == null) {
                    setGraphic(null);
                    return;
                }
                boolean moi = m.getExpediteurId() == utilisateurConnecteId;
                String auteur = moi ? "Moi" : (m.getExpediteurNom() != null ? m.getExpediteurNom() : "Correspondant");
                String heure = m.getDateEnvoi() != null ? m.getDateEnvoi().format(FORMATTER) : "";

                Label entete = new Label(auteur + " • " + heure);
                entete.setStyle("-fx-font-size: 10.5px; -fx-text-fill: #6B6472; -fx-font-weight: bold;");

                Label contenu = new Label(m.getContenu());
                contenu.setWrapText(true);
                contenu.setMaxWidth(420);
                contenu.setStyle("-fx-text-fill: #24192C; -fx-font-size: 13px;");

                VBox bulle = new VBox(3, entete, contenu);
                bulle.setPadding(new Insets(8, 12, 8, 12));
                bulle.setStyle(moi
                        ? "-fx-background-color: #F6D5F7; -fx-background-radius: 12;"
                        : "-fx-background-color: #F4F4F6; -fx-background-radius: 12;");

                HBox conteneur = new HBox(bulle);
                conteneur.setAlignment(moi ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);
                conteneur.setPadding(new Insets(3, 6, 3, 6));
                setGraphic(conteneur);
            }
        });

        listConversations.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                selectionnerConversation(newVal);
            }
        });
    }

    public void initUtilisateur(int utilisateurId) {
        initUtilisateur(utilisateurId, null);
    }

    public void initUtilisateur(int utilisateurId, Role role) {
        this.utilisateurConnecteId = utilisateurId;
        this.roleUtilisateur = role;
        rafraichirConversations();
    }

    public void rafraichirConversations() {
        List<Conversation> conversations = messagerieService.listerConversationsUtilisateur(utilisateurConnecteId);
        Conversation precedente = conversationCourante;
        listConversations.setItems(FXCollections.observableArrayList(conversations));
        if (!conversations.isEmpty()) {
            if (precedente != null) {
                conversations.stream()
                        .filter(c -> c.getId() == precedente.getId())
                        .findFirst()
                        .ifPresentOrElse(
                                c -> listConversations.getSelectionModel().select(c),
                                () -> listConversations.getSelectionModel().selectFirst()
                        );
            } else {
                listConversations.getSelectionModel().selectFirst();
            }
        } else {
            conversationCourante = null;
            lblConversationActive.setText("Aucune conversation ouverte");
            lblPrixConvenu.setText("Prix convenu : —");
            listMessages.getItems().clear();
        }
    }

    private void selectionnerConversation(Conversation conversation) {
        this.conversationCourante = conversation;
        String titre = (conversation.getNomCorrespondant() != null)
                ? conversation.getNomCorrespondant() + " — " + conversation.getTitreProbleme()
                : ("Conversation #" + conversation.getId() + " • Demande #" + conversation.getDemandeId());
        lblConversationActive.setText(titre);

        messagerieService.marquerMessagesLus(conversation.getId(), utilisateurConnecteId);
        conversation.setMessagesNonLus(0);
        listConversations.refresh();

        rafraichirMessages();
        rafraichirOffres();
    }

    private void rafraichirMessages() {
        if (conversationCourante == null) {
            return;
        }
        List<Message> messages = messagerieService.listerMessages(conversationCourante.getId());
        listMessages.setItems(FXCollections.observableArrayList(messages));
        if (!messages.isEmpty()) {
            listMessages.scrollTo(messages.size() - 1);
        }
    }

    private void rafraichirOffres() {
        if (conversationCourante == null) {
            return;
        }
        List<Offre> offres = messagerieService.listerOffresConversation(conversationCourante.getId());
        Optional<Offre> acceptee = offres.stream()
                .filter(o -> o.getStatut() == StatutOffre.ACCEPTEE)
                .findFirst();

        boolean verrouille = acceptee.isPresent() || conversationCourante.getPrixConvenu() != null;
        if (acceptee.isPresent()) {
            lblPrixConvenu.setText(String.format(Locale.US, "🔒 Prix convenu et verrouillé : %.2f DH", acceptee.get().getMontant()));
        } else if (conversationCourante.getPrixConvenu() != null) {
            lblPrixConvenu.setText("🔒 Prix convenu et verrouillé : "
                    + conversationCourante.getPrixConvenu().stripTrailingZeros().toPlainString() + " DH");
        } else {
            lblPrixConvenu.setText("Aucun prix convenu");
        }

        Optional<Offre> active = messagerieService.trouverOffreActive(conversationCourante.getId());
        if (active.isPresent() && !verrouille) {
            this.offreActiveCourante = active.get();
            lblOffreActive.setText(String.format(Locale.US, "Offre proposée : %.2f DH", offreActiveCourante.getMontant()));
        } else {
            this.offreActiveCourante = null;
            lblOffreActive.setText(verrouille ? "Accord verrouillé : aucune nouvelle proposition." : "Aucune offre active");
        }

        boolean estClient = estClientDansConversation();
        boolean estTechnicien = estTechnicienDansConversation();

        if (blocPropositionClient != null) {
            blocPropositionClient.setVisible(estClient);
            blocPropositionClient.setManaged(estClient);
            txtMontantOffre.setDisable(verrouille);
            btnProposerOffre.setDisable(verrouille);
        }
        if (blocValidationOffre != null) {
            boolean peutRepondre = estTechnicien && !verrouille && offreActiveCourante != null;
            btnAccepterOffre.setVisible(estTechnicien);
            btnAccepterOffre.setManaged(estTechnicien);
            btnRefuserOffre.setVisible(estTechnicien);
            btnRefuserOffre.setManaged(estTechnicien);
            btnAccepterOffre.setDisable(!peutRepondre);
            btnRefuserOffre.setDisable(!peutRepondre);
        }
    }

    private boolean estClientDansConversation() {
        if (roleUtilisateur == Role.CLIENT) {
            return true;
        }
        if (roleUtilisateur == Role.TECHNICIEN) {
            return false;
        }
        return conversationCourante == null || conversationCourante.getClientId() == 0
                || conversationCourante.getClientId() == utilisateurConnecteId;
    }

    private boolean estTechnicienDansConversation() {
        if (roleUtilisateur == Role.TECHNICIEN) {
            return true;
        }
        if (roleUtilisateur == Role.CLIENT) {
            return false;
        }
        return conversationCourante != null && conversationCourante.getTechnicienId() == utilisateurConnecteId;
    }

    @FXML
    private void envoyerMessage() {
        if (conversationCourante == null) {
            AlertUtil.info("Sélectionnez d'abord une conversation.");
            return;
        }
        try {
            messagerieService.envoyerMessage(conversationCourante.getId(), utilisateurConnecteId, txtMessage.getText());
            txtMessage.clear();
            rafraichirMessages();
        } catch (IllegalArgumentException e) {
            AlertUtil.erreur(e.getMessage());
        } catch (RuntimeException e) {
            AlertUtil.erreur(e.getMessage());
        }
    }

    @FXML
    private void proposerOffre() {
        if (conversationCourante == null) {
            AlertUtil.info("Sélectionnez d'abord une conversation.");
            return;
        }
        try {
            double montant = Double.parseDouble(txtMontantOffre.getText().trim().replace(',', '.'));
            messagerieService.proposerOffre(conversationCourante.getId(), montant);
            txtMontantOffre.clear();
            rafraichirOffres();
            AlertUtil.succes("Votre offre de prix a été proposée au technicien.");
        } catch (NumberFormatException e) {
            AlertUtil.erreur("Veuillez saisir un montant numérique valide en DH.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            AlertUtil.erreur(e.getMessage());
        } catch (RuntimeException e) {
            AlertUtil.erreur(e.getMessage());
        }
    }

    @FXML
    private void accepterOffre() {
        if (offreActiveCourante == null) {
            AlertUtil.info("Aucune offre en attente à accepter.");
            return;
        }
        try {
            messagerieService.accepterOffre(offreActiveCourante.getId());
            rafraichirOffres();
            AlertUtil.succes("Offre acceptée : le prix convenu est désormais verrouillé.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            AlertUtil.erreur(e.getMessage());
        } catch (RuntimeException e) {
            AlertUtil.erreur(e.getMessage());
        }
    }

    @FXML
    private void refuserOffre() {
        if (offreActiveCourante == null) {
            AlertUtil.info("Aucune offre en attente à refuser.");
            return;
        }
        try {
            messagerieService.refuserOffre(offreActiveCourante.getId());
            rafraichirOffres();
            AlertUtil.info("L'offre a été refusée.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            AlertUtil.erreur(e.getMessage());
        } catch (RuntimeException e) {
            AlertUtil.erreur(e.getMessage());
        }
    }
}
