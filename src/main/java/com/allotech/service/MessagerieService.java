package com.allotech.service;

import com.allotech.dao.BaseDAO;
import com.allotech.dao.ConversationDAO;
import com.allotech.dao.MessageDAO;
import com.allotech.dao.OffreDAO;
import com.allotech.model.Conversation;
import com.allotech.model.Message;
import com.allotech.model.Offre;
import com.allotech.model.StatutOffre;
import com.allotech.model.TypeNotification;

import java.sql.Connection;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Service metier de messagerie et d'offres de prix (RF16, RF26, RF39, RF42, RF43, RG10, RG17).
 */
public class MessagerieService extends BaseDAO {

    private final ConversationDAO conversationDAO;
    private final MessageDAO messageDAO;
    private final OffreDAO offreDAO;
    private final NotificationService notificationService;

    public MessagerieService() {
        this(new ConversationDAO(), new MessageDAO(), new OffreDAO(), new NotificationService());
    }

    public MessagerieService(ConversationDAO conversationDAO, MessageDAO messageDAO, OffreDAO offreDAO) {
        this(conversationDAO, messageDAO, offreDAO, null);
    }

    public MessagerieService(ConversationDAO conversationDAO, MessageDAO messageDAO,
                             OffreDAO offreDAO, NotificationService notificationService) {
        super("la messagerie");
        this.conversationDAO = conversationDAO;
        this.messageDAO = messageDAO;
        this.offreDAO = offreDAO;
        this.notificationService = notificationService;
    }

    public Conversation ouvrirConversationSurAcceptation(int demandeId) {
        if (demandeId <= 0) {
            throw new IllegalArgumentException("Identifiant de demande invalide.");
        }
        return inTransaction(cnx -> {
            Optional<Conversation> existante = queryOne(
                    cnx,
                    "SELECT id, demande_id, date_creation FROM conversation WHERE demande_id = ?",
                    rs -> new Conversation(
                            rs.getInt("id"),
                            rs.getInt("demande_id"),
                            getDateTime(rs, "date_creation")
                    ),
                    demandeId
            );
            if (existante.isPresent()) {
                return existante.get();
            }

            String statutDemande = queryOne(
                    cnx,
                    "SELECT statut FROM demande WHERE id = ?",
                    rs -> rs.getString("statut"),
                    demandeId
            ).orElseThrow(() -> new IllegalArgumentException("Demande introuvable."));

            if (!"ACCEPTEE".equals(statutDemande)) {
                throw new IllegalStateException("La conversation ne peut être ouverte que pour une demande acceptée.");
            }

            LocalDateTime dateCreation = LocalDateTime.now();
            int id = executeInsert(
                    cnx,
                    "INSERT INTO conversation (demande_id, date_creation) VALUES (?, ?)",
                    demandeId,
                    dateCreation
            );
            return new Conversation(id, demandeId, dateCreation);
        });
    }

    public Optional<Conversation> trouverConversationParDemande(int demandeId) {
        return conversationDAO.findByDemandeId(demandeId);
    }

    public List<Conversation> listerConversationsUtilisateur(int utilisateurId) {
        return conversationDAO.findByUtilisateurId(utilisateurId);
    }

    public Message envoyerMessage(int conversationId, int expediteurId, String contenu) {
        if (conversationId <= 0 || expediteurId <= 0) {
            throw new IllegalArgumentException("Conversation ou expéditeur invalide.");
        }
        if (contenu == null || contenu.isBlank()) {
            throw new IllegalArgumentException("Le contenu du message ne peut pas être vide.");
        }
        if (!exists("SELECT COUNT(*) FROM conversation WHERE id = ?", conversationId)) {
            throw new IllegalArgumentException("Conversation introuvable.");
        }

        Message message = new Message(
                conversationId,
                expediteurId,
                contenu.trim(),
                LocalDateTime.now(),
                false
        );
        return messageDAO.insert(message);
    }

    public List<Message> listerMessages(int conversationId) {
        return messageDAO.findByConversationId(conversationId);
    }

    public int marquerMessagesLus(int conversationId, int lecteurId) {
        return messageDAO.marquerCommeLus(conversationId, lecteurId);
    }

    /**
     * Propose une offre de prix dans une conversation (RG17 : strictement positif,
     * annule une precedente offre PROPOSEE, mais interdit si un prix est deja accepte/verrouille).
     */
    public Offre proposerOffre(int conversationId, double montant) {
        if (conversationId <= 0) {
            throw new IllegalArgumentException("Conversation invalide.");
        }
        if (montant <= 0) {
            throw new IllegalArgumentException("Le montant de l'offre doit être strictement positif (en DH).");
        }

        OffreResult res = inTransaction(cnx -> {
            Participants p = trouverParticipants(cnx, conversationId);
            if (p == null) {
                throw new IllegalArgumentException("Conversation introuvable.");
            }
            if (estPrixVerrouilleTxn(cnx, conversationId)) {
                throw new IllegalStateException(
                        "Le prix est déjà convenu et verrouillé : aucune nouvelle proposition n'est autorisée.");
            }

            LocalDateTime maintenant = LocalDateTime.now();
            executeUpdate(
                    cnx,
                    "UPDATE offre SET statut = ?, date_reponse = ? WHERE conversation_id = ? AND statut = ?",
                    StatutOffre.ANNULEE,
                    maintenant,
                    conversationId,
                    StatutOffre.PROPOSEE
            );

            int id = executeInsert(
                    cnx,
                    "INSERT INTO offre (conversation_id, montant, statut, date_proposition, date_reponse) VALUES (?, ?, ?, ?, ?)",
                    conversationId,
                    montant,
                    StatutOffre.PROPOSEE,
                    maintenant,
                    null
            );
            return new OffreResult(
                    new Offre(id, conversationId, montant, StatutOffre.PROPOSEE, maintenant, null),
                    p
            );
        });

        notifierSafe(res.participants().technicienId(), TypeNotification.NOUVELLE_OFFRE,
                String.format(Locale.US, "Nouvelle offre de prix proposée : %.2f DH.", montant),
                res.offre().getId());
        return res.offre();
    }

    public Offre accepterOffre(int offreId) {
        OffreResult res = inTransaction(cnx -> {
            Offre offre = queryOne(
                    cnx,
                    "SELECT id, conversation_id, montant, statut, date_proposition, date_reponse FROM offre WHERE id = ?",
                    rs -> new Offre(
                            rs.getInt("id"),
                            rs.getInt("conversation_id"),
                            rs.getDouble("montant"),
                            getEnum(rs, "statut", StatutOffre.class),
                            getDateTime(rs, "date_proposition"),
                            getDateTime(rs, "date_reponse")
                    ),
                    offreId
            ).orElseThrow(() -> new IllegalArgumentException("Offre introuvable."));

            if (offre.getStatut() != StatutOffre.PROPOSEE) {
                throw new IllegalStateException("Seule une offre proposée peut être acceptée.");
            }
            if (estPrixVerrouilleTxn(cnx, offre.getConversationId())) {
                throw new IllegalStateException("Un prix a déjà été accepté et verrouillé pour cette conversation.");
            }

            LocalDateTime dateReponse = LocalDateTime.now();
            executeUpdate(
                    cnx,
                    "UPDATE offre SET statut = ?, date_reponse = ? WHERE id = ?",
                    StatutOffre.ACCEPTEE,
                    dateReponse,
                    offreId
            );

            executeUpdate(
                    cnx,
                    """
                    UPDATE demande d
                    JOIN conversation c ON c.demande_id = d.id
                    SET d.prix_convenu = ?
                    WHERE c.id = ?
                    """,
                    offre.getMontant(),
                    offre.getConversationId()
            );

            offre.setStatut(StatutOffre.ACCEPTEE);
            offre.setDateReponse(dateReponse);
            return new OffreResult(offre, trouverParticipants(cnx, offre.getConversationId()));
        });

        if (res.participants() != null) {
            notifierSafe(res.participants().clientId(), TypeNotification.OFFRE_ACCEPTEE,
                    String.format(Locale.US, "Votre offre de %.2f DH a été acceptée et verrouillée.", res.offre().getMontant()),
                    res.offre().getId());
        }
        return res.offre();
    }

    public Offre refuserOffre(int offreId) {
        OffreResult res = inTransaction(cnx -> {
            Offre offre = queryOne(
                    cnx,
                    "SELECT id, conversation_id, montant, statut, date_proposition, date_reponse FROM offre WHERE id = ?",
                    rs -> new Offre(
                            rs.getInt("id"),
                            rs.getInt("conversation_id"),
                            rs.getDouble("montant"),
                            getEnum(rs, "statut", StatutOffre.class),
                            getDateTime(rs, "date_proposition"),
                            getDateTime(rs, "date_reponse")
                    ),
                    offreId
            ).orElseThrow(() -> new IllegalArgumentException("Offre introuvable."));

            if (offre.getStatut() != StatutOffre.PROPOSEE) {
                throw new IllegalStateException("Seule une offre proposée peut être refusée.");
            }

            LocalDateTime dateReponse = LocalDateTime.now();
            executeUpdate(
                    cnx,
                    "UPDATE offre SET statut = ?, date_reponse = ? WHERE id = ?",
                    StatutOffre.REFUSEE,
                    dateReponse,
                    offreId
            );

            offre.setStatut(StatutOffre.REFUSEE);
            offre.setDateReponse(dateReponse);
            return new OffreResult(offre, trouverParticipants(cnx, offre.getConversationId()));
        });

        if (res.participants() != null) {
            notifierSafe(res.participants().clientId(), TypeNotification.OFFRE_REFUSEE,
                    String.format(Locale.US, "Votre offre de %.2f DH a été refusée par le technicien.", res.offre().getMontant()),
                    res.offre().getId());
        }
        return res.offre();
    }

    public Optional<Offre> trouverOffreActive(int conversationId) {
        return offreDAO.findOffreActive(conversationId);
    }

    public List<Offre> listerOffresConversation(int conversationId) {
        return offreDAO.findByConversationId(conversationId);
    }

    private boolean estPrixVerrouilleTxn(Connection cnx, int conversationId) {
        long offresAcceptees = count(cnx,
                "SELECT COUNT(*) FROM offre WHERE conversation_id = ? AND statut = 'ACCEPTEE'",
                conversationId);
        if (offresAcceptees > 0) {
            return true;
        }
        return count(cnx,
                "SELECT COUNT(*) FROM conversation c JOIN demande d ON d.id = c.demande_id "
                        + "WHERE c.id = ? AND d.prix_convenu IS NOT NULL",
                conversationId) > 0;
    }

    private Participants trouverParticipants(Connection cnx, int conversationId) {
        return queryOne(
                cnx,
                """
                SELECT p.client_id, d.technicien_id
                FROM conversation c
                JOIN demande d ON d.id = c.demande_id
                JOIN probleme p ON p.id = d.probleme_id
                WHERE c.id = ?
                """,
                rs -> new Participants(rs.getInt("client_id"), rs.getInt("technicien_id")),
                conversationId
        ).orElse(null);
    }

    private void notifierSafe(int userId, TypeNotification type, String message, Integer refId) {
        if (notificationService != null && userId > 0) {
            try {
                notificationService.creer(userId, type, message, refId);
            } catch (RuntimeException ignored) {
            }
        }
    }

    private record Participants(int clientId, int technicienId) {
    }

    private record OffreResult(Offre offre, Participants participants) {
    }
}
