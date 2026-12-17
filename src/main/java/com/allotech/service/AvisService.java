package com.allotech.service;

import com.allotech.dao.AvisDAO;
import com.allotech.dao.BaseDAO;
import com.allotech.model.Avis;
import com.allotech.model.StatutDemande;
import com.allotech.model.TypeNotification;
import com.allotech.util.Validator;

import java.util.List;
import java.util.Optional;

/**
 * Logique metier des avis (RF17, RF19, RF27, RF40, RG11).
 */
public class AvisService {

    private final AvisDAO avisDAO;
    private final NotificationService notificationService;
    private final DemandeVerifDAO verifDAO = new DemandeVerifDAO();

    public AvisService() {
        this(new AvisDAO(), new NotificationService());
    }

    public AvisService(AvisDAO avisDAO, NotificationService notificationService) {
        this.avisDAO = avisDAO;
        this.notificationService = notificationService;
    }

    public Avis publierAvis(int demandeId, int clientId, int note, String commentaire) {
        if (!Validator.estNoteValide(note)) {
            throw new IllegalArgumentException("La note doit être comprise entre 1 et 5 étoiles.");
        }
        DemandeMeta meta = verifDAO.trouver(demandeId)
                .orElseThrow(() -> new IllegalArgumentException("Demande introuvable."));
        if (meta.clientId != clientId) {
            throw new IllegalArgumentException("Vous ne pouvez pas évaluer la demande d'un autre client.");
        }
        if (meta.statut != StatutDemande.ACCEPTEE) {
            throw new IllegalArgumentException("Un avis n'est possible que sur une demande acceptée (RG11).");
        }
        if (avisDAO.existsForDemande(demandeId)) {
            throw new IllegalArgumentException("Un seul avis est autorisé par demande acceptée (RG11).");
        }

        String comm = commentaire == null ? "" : commentaire.trim();
        Avis avis = avisDAO.insert(new Avis(demandeId, clientId, meta.technicienId, note, comm));
        double moyenne = recalculerScore(meta.technicienId);

        notificationService.envoyer(
                meta.technicienId,
                TypeNotification.NOUVEL_AVIS,
                String.format("Nouvel avis reçu (%d/5). Votre score moyen est maintenant %.1f/5.", note, moyenne),
                avis.getId());
        return avis;
    }

    public double recalculerScore(int technicienId) {
        double moyenne = avisDAO.calculerMoyenneTechnicien(technicienId);
        avisDAO.updateScoreTechnicien(technicienId, moyenne);
        return moyenne;
    }

    public List<Avis> listerAvisClient(int clientId) {
        return avisDAO.findByClient(clientId);
    }

    public List<Avis> listerAvisTechnicien(int technicienId) {
        return avisDAO.findByTechnicien(technicienId);
    }

    private static class DemandeVerifDAO extends BaseDAO {
        DemandeVerifDAO() {
            super("la vérification de demande");
        }

        Optional<DemandeMeta> trouver(int demandeId) {
            return queryOne(
                    "SELECT d.technicien_id, d.statut, p.client_id "
                            + "FROM demande d JOIN probleme p ON d.probleme_id = p.id WHERE d.id = ?",
                    rs -> new DemandeMeta(
                            rs.getInt("client_id"),
                            rs.getInt("technicien_id"),
                            getEnum(rs, "statut", StatutDemande.class)
                    ), demandeId);
        }
    }

    private record DemandeMeta(int clientId, int technicienId, StatutDemande statut) {}
}
