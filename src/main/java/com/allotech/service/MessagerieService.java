package com.allotech.service;

import com.allotech.dao.BaseDAO;
import com.allotech.dao.ConversationDAO;
import com.allotech.dao.MessageDAO;
import com.allotech.dao.OffreDAO;
import com.allotech.model.Message;
import com.allotech.model.Offre;
import com.allotech.model.StatutDemande;
import com.allotech.model.TypeNotification;
import com.allotech.util.Validator;

import java.util.List;
import java.util.Optional;

/**
 * Logique metier de la messagerie et des propositions de prix (RF16, RF26, RF42, RF43, RG10, RG17).
 */
public class MessagerieService {

    private final ConversationDAO conversationDAO;
    private final MessageDAO messageDAO;
    private final OffreDAO offreDAO;
    private final NotificationService notificationService;
    private final ConvContextDAO contextDAO = new ConvContextDAO();

    public MessagerieService() {
        this(new ConversationDAO(), new MessageDAO(), new OffreDAO(), new NotificationService());
    }

    public MessagerieService(ConversationDAO conversationDAO, MessageDAO messageDAO,
                             OffreDAO offreDAO, NotificationService notificationService) {
        this.conversationDAO = conversationDAO;
        this.messageDAO = messageDAO;
        this.offreDAO = offreDAO;
        this.notificationService = notificationService;
    }

    public List<Message> listerMessages(int conversationId, int lecteurId) {
        messageDAO.marquerLus(conversationId, lecteurId);
        return messageDAO.findByConversation(conversationId);
    }

    public Message envoyerMessage(int conversationId, int expediteurId, String contenu) {
        if (!Validator.estNonVide(contenu)) {
            throw new IllegalArgumentException("Le message ne peut pas être vide.");
        }
        return messageDAO.insert(new Message(conversationId, expediteurId, contenu.trim()));
    }

    public Optional<Offre> trouverDerniereOffre(int conversationId) {
        return offreDAO.findDerniereByConversation(conversationId);
    }

    /**
     * Propose une offre de prix en DH (RG17 : strictement positif, annule toute offre PROPOSEE precedente,
     * bloque si un prix est deja verrouille).
     */
    public Offre proposerPrix(int conversationId, int clientId, double montant) {
        if (!Validator.estPositif(montant)) {
            throw new IllegalArgumentException("Le montant proposé doit être strictement positif (en DH).");
        }
        ConvInfo info = contextDAO.findInfoByConversation(conversationId)
                .orElseThrow(() -> new IllegalArgumentException("Conversation introuvable."));
        if (info.clientId != clientId) {
            throw new IllegalArgumentException("Seul le client de cette demande peut proposer un prix.");
        }
        if (info.statutDemande != StatutDemande.ACCEPTEE) {
            throw new IllegalArgumentException("La demande doit être acceptée pour proposer un prix.");
        }
        if (info.prixConvenu != null) {
            throw new IllegalArgumentException("Un prix a déjà été convenu et verrouillé pour cette demande.");
        }

        Offre offre = offreDAO.proposerNouvelleOffre(conversationId, montant);
        notificationService.envoyer(
                info.technicienId,
                TypeNotification.NOUVELLE_OFFRE,
                String.format("Nouvelle offre de prix reçue : %.0f DH.", montant),
                offre.getId());
        return offre;
    }

    public void accepterOffre(int offreId, int technicienId) {
        OffreInfo o = contextDAO.findOffreInfo(offreId)
                .orElseThrow(() -> new IllegalArgumentException("Offre introuvable."));
        if (o.technicienId != technicienId) {
            throw new IllegalArgumentException("Cette offre ne vous concerne pas.");
        }
        offreDAO.accepterOffreEtVerrouillerPrix(offreId, o.demandeId, o.montant);
        notificationService.envoyer(
                o.clientId,
                TypeNotification.OFFRE_ACCEPTEE,
                String.format("Votre offre de %.0f DH a été acceptée !", o.montant),
                offreId);
    }

    public void refuserOffre(int offreId, int technicienId) {
        OffreInfo o = contextDAO.findOffreInfo(offreId)
                .orElseThrow(() -> new IllegalArgumentException("Offre introuvable."));
        if (o.technicienId != technicienId) {
            throw new IllegalArgumentException("Cette offre ne vous concerne pas.");
        }
        offreDAO.refuserOffre(offreId);
        notificationService.envoyer(
                o.clientId,
                TypeNotification.OFFRE_REFUSEE,
                String.format("Votre offre de %.0f DH a été refusée.", o.montant),
                offreId);
    }

    private static class ConvContextDAO extends BaseDAO {
        ConvContextDAO() {
            super("le contexte de conversation");
        }

        Optional<ConvInfo> findInfoByConversation(int conversationId) {
            return queryOne(
                    "SELECT c.id, d.id AS demande_id, d.statut, d.prix_convenu, d.technicien_id, p.client_id "
                            + "FROM conversation c "
                            + "JOIN demande d ON c.demande_id = d.id "
                            + "JOIN probleme p ON d.probleme_id = p.id "
                            + "WHERE c.id = ?",
                    rs -> new ConvInfo(
                            rs.getInt("demande_id"),
                            getEnum(rs, "statut", StatutDemande.class),
                            getDoubleOrNull(rs, "prix_convenu"),
                            rs.getInt("technicien_id"),
                            rs.getInt("client_id")
                    ), conversationId);
        }

        Optional<OffreInfo> findOffreInfo(int offreId) {
            return queryOne(
                    "SELECT o.id, o.montant, d.id AS demande_id, d.technicien_id, p.client_id "
                            + "FROM offre o "
                            + "JOIN conversation c ON o.conversation_id = c.id "
                            + "JOIN demande d ON c.demande_id = d.id "
                            + "JOIN probleme p ON d.probleme_id = p.id "
                            + "WHERE o.id = ?",
                    rs -> new OffreInfo(
                            rs.getInt("demande_id"),
                            rs.getInt("technicien_id"),
                            rs.getInt("client_id"),
                            rs.getDouble("montant")
                    ), offreId);
        }
    }

    private record ConvInfo(int demandeId, StatutDemande statutDemande, Double prixConvenu,
                            int technicienId, int clientId) {}

    private record OffreInfo(int demandeId, int technicienId, int clientId, double montant) {}
}
