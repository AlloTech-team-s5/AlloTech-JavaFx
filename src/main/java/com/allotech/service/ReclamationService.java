package com.allotech.service;

import com.allotech.dao.BaseDAO;
import com.allotech.dao.ReclamationDAO;
import com.allotech.dao.UtilisateurDAO;
import com.allotech.model.Reclamation;
import com.allotech.model.StatutCompte;
import com.allotech.model.StatutReclamation;
import com.allotech.model.TypeNotification;
import com.allotech.util.Validator;

import java.util.List;

/**
 * Logique metier des reclamations clients et decisions administrateur (RF34, RG12, RG13).
 */
public class ReclamationService {

    private final ReclamationDAO reclamationDAO;
    private final UtilisateurDAO utilisateurDAO;
    private final NotificationService notificationService;
    private final PreuveChatDAO preuveDAO = new PreuveChatDAO();

    public ReclamationService() {
        this(new ReclamationDAO(), new UtilisateurDAO(), new NotificationService());
    }

    public ReclamationService(ReclamationDAO reclamationDAO, UtilisateurDAO utilisateurDAO,
                              NotificationService notificationService) {
        this.reclamationDAO = reclamationDAO;
        this.utilisateurDAO = utilisateurDAO;
        this.notificationService = notificationService;
    }

    public List<Reclamation> listerToutes() {
        return reclamationDAO.findAll();
    }

    public List<Reclamation> listerEnAttente() {
        return reclamationDAO.findEnAttente();
    }

    public Reclamation deposerReclamation(int clientId, int technicienId, String motif, String description) {
        if (!Validator.estNonVide(motif)) {
            throw new IllegalArgumentException("Un motif est obligatoire pour signaler un technicien (RG12).");
        }
        Reclamation r = new Reclamation();
        r.setClientId(clientId);
        r.setTechnicienId(technicienId);
        r.setMotif(motif.trim());
        r.setDescription(description == null ? "" : description.trim());
        Reclamation creee = reclamationDAO.insert(r);
        notificationService.envoyer(technicienId, TypeNotification.SIGNALEMENT,
                "Un signalement a été déposé concernant votre profil.", creee.getId());
        return creee;
    }

    public void rejeter(int reclamationId, int adminId) {
        Reclamation r = trouver(reclamationId);
        reclamationDAO.traiter(reclamationId, adminId, StatutReclamation.REJETEE, "Rejeté");
        notificationService.envoyer(r.getClientId(), TypeNotification.SIGNALEMENT,
                "Votre signalement #" + reclamationId + " a été examiné et rejeté.", reclamationId);
    }

    public void avertirTechnicien(int reclamationId, int adminId) {
        Reclamation r = trouver(reclamationId);
        reclamationDAO.traiter(reclamationId, adminId, StatutReclamation.TRAITEE, "Avertissement");
        notificationService.envoyer(r.getTechnicienId(), TypeNotification.SIGNALEMENT,
                "Avertissement officiel de l'administrateur suite au signalement : " + r.getMotif(), reclamationId);
        notificationService.envoyer(r.getClientId(), TypeNotification.SIGNALEMENT,
                "Votre signalement #" + reclamationId + " a donné lieu à un avertissement.", reclamationId);
    }

    public void suspendreTechnicien(int reclamationId, int adminId) {
        Reclamation r = trouver(reclamationId);
        reclamationDAO.traiter(reclamationId, adminId, StatutReclamation.TRAITEE, "Technicien suspendu");
        utilisateurDAO.updateStatut(r.getTechnicienId(), StatutCompte.SUSPENDU);
        notificationService.envoyer(r.getClientId(), TypeNotification.SIGNALEMENT,
                "Votre signalement #" + reclamationId + " a abouti à la suspension du technicien.", reclamationId);
    }

    public List<String> chargerPreuvesChat(int clientId, int technicienId) {
        return preuveDAO.findPreuvesEchanges(clientId, technicienId);
    }

    private Reclamation trouver(int id) {
        return reclamationDAO.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Réclamation introuvable."));
    }

    private static class PreuveChatDAO extends BaseDAO {
        PreuveChatDAO() {
            super("les preuves de chat");
        }

        List<String> findPreuvesEchanges(int clientId, int technicienId) {
            return queryList(
                    "SELECT u.nom_complet, m.contenu, d.prix_convenu "
                            + "FROM message m "
                            + "JOIN utilisateur u ON m.expediteur_id = u.id "
                            + "JOIN conversation c ON m.conversation_id = c.id "
                            + "JOIN demande d ON c.demande_id = d.id "
                            + "JOIN probleme p ON d.probleme_id = p.id "
                            + "WHERE p.client_id = ? AND d.technicien_id = ? "
                            + "ORDER BY m.date_envoi DESC, m.id DESC LIMIT 6",
                    rs -> {
                        Double prix = getDoubleOrNull(rs, "prix_convenu");
                        String prefix = prix != null ? String.format("[Devis %.0f DH] ", prix) : "";
                        return prefix + rs.getString("nom_complet") + " : « " + rs.getString("contenu") + " »";
                    },
                    clientId, technicienId);
        }
    }
}
