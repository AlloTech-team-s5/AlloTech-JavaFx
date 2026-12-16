package com.allotech.service;

import com.allotech.dao.ReclamationDAO;
import com.allotech.dao.ValidationTechnicienDAO;
import com.allotech.model.Reclamation;
import com.allotech.model.StatutCompte;
import com.allotech.model.StatutReclamation;
import com.allotech.model.TypeNotification;
import com.allotech.util.Validator;

import java.util.List;

/**
 * Traitement des signalements clients et suivi des reclamations (RF18, RF19, RF27, RF34, RF39, RG12).
 */
public class ReclamationService {

    private final ReclamationDAO reclamationDAO;
    private final ValidationTechnicienDAO validationDAO;
    private final NotificationService notificationService;

    public ReclamationService() {
        this(new ReclamationDAO(), new ValidationTechnicienDAO(), new NotificationService());
    }

    public ReclamationService(ReclamationDAO reclamationDAO, ValidationTechnicienDAO validationDAO,
                              NotificationService notificationService) {
        this.reclamationDAO = reclamationDAO;
        this.validationDAO = validationDAO;
        this.notificationService = notificationService;
    }

    public Reclamation signaler(int clientId, int technicienId, String motif, String description) {
        if (clientId <= 0 || technicienId <= 0) {
            throw new IllegalArgumentException("Client ou technicien invalide.");
        }
        if (!Validator.estNonVide(motif)) {
            throw new IllegalArgumentException("Le motif du signalement est obligatoire.");
        }
        String desc = Validator.estNonVide(description) ? description.trim() : null;
        Reclamation rec = reclamationDAO.insert(new Reclamation(clientId, technicienId, motif.trim(), desc));
        if (notificationService != null) {
            try {
                notificationService.notifierAdmins(TypeNotification.SIGNALEMENT,
                        "Nouveau signalement (#" + rec.getId() + ") : " + motif.trim(), rec.getId());
            } catch (RuntimeException ignored) {
            }
        }
        return rec;
    }

    public List<Reclamation> listerToutes() {
        return reclamationDAO.findAll();
    }

    public List<Reclamation> listerParStatut(StatutReclamation statut) {
        return statut == null ? reclamationDAO.findAll() : reclamationDAO.findByStatut(statut);
    }

    public List<Reclamation> listerParClient(int clientId) {
        return reclamationDAO.findByClientId(clientId);
    }

    public List<Reclamation> listerParTechnicien(int technicienId) {
        return reclamationDAO.findByTechnicienId(technicienId);
    }

    public List<String> chargerPreuvesChatEtDevis(int clientId, int technicienId) {
        return reclamationDAO.chargerPreuvesChatEtDevis(clientId, technicienId);
    }

    public void rejeter(int reclamationId, int adminId) {
        Reclamation rec = verifierEnAttente(reclamationId);
        reclamationDAO.traiter(reclamationId, adminId, StatutReclamation.REJETEE, "Rejeté après examen");
        notifierSafe(rec.getTechnicienId(), TypeNotification.SIGNALEMENT,
                "Le signalement #" + reclamationId + " vous concernant a été rejeté.", reclamationId);
    }

    public void avertir(int reclamationId, int adminId, String commentaire) {
        Reclamation rec = verifierEnAttente(reclamationId);
        String decision = Validator.estNonVide(commentaire)
                ? "Avertissement : " + commentaire.trim()
                : "Avertissement officiel";
        reclamationDAO.traiter(reclamationId, adminId, StatutReclamation.TRAITEE, decision);
        notifierSafe(rec.getTechnicienId(), TypeNotification.SIGNALEMENT,
                "Décision administrateur sur le signalement #" + reclamationId + " : " + decision, reclamationId);
    }

    public void suspendreTechnicien(int reclamationId, int adminId, String commentaire) {
        Reclamation rec = verifierEnAttente(reclamationId);
        String decision = Validator.estNonVide(commentaire)
                ? "Technicien suspendu : " + commentaire.trim()
                : "Compte technicien suspendu";
        reclamationDAO.traiter(reclamationId, adminId, StatutReclamation.TRAITEE, decision);
        validationDAO.changerStatutUtilisateur(rec.getTechnicienId(), StatutCompte.SUSPENDU);
        notifierSafe(rec.getTechnicienId(), TypeNotification.SIGNALEMENT,
                "Votre compte a été suspendu suite à un signalement (#" + reclamationId + ").", reclamationId);
    }

    private Reclamation verifierEnAttente(int reclamationId) {
        Reclamation rec = reclamationDAO.findById(reclamationId)
                .orElseThrow(() -> new IllegalArgumentException("Réclamation introuvable."));
        if (rec.getStatut() != StatutReclamation.EN_ATTENTE) {
            throw new IllegalStateException("Cette réclamation a déjà été traitée.");
        }
        return rec;
    }

    private void notifierSafe(int userId, TypeNotification type, String message, Integer refId) {
        if (notificationService != null && userId > 0) {
            try {
                notificationService.creer(userId, type, message, refId);
            } catch (RuntimeException ignored) {
            }
        }
    }
}
