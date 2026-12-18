package com.allotech.service;

import com.allotech.dao.BaseDAO;
import com.allotech.dao.TechnicienDAO;
import com.allotech.dao.UtilisateurDAO;
import com.allotech.model.Role;
import com.allotech.model.StatutCompte;
import com.allotech.model.Technicien;
import com.allotech.model.Utilisateur;
import com.allotech.util.AppConfig;
import com.allotech.util.Validator;

import java.util.List;

/**
 * Validation des dossiers techniciens et administration des comptes utilisateurs (RF31-RF33, RF35, RG3, RG13).
 */
public class ValidationTechnicienService {

    private final TechnicienDAO technicienDAO;
    private final UtilisateurDAO utilisateurDAO;
    private final AbonnementService abonnementService;
    private final AdminTechUpdateDAO updateDAO = new AdminTechUpdateDAO();

    public ValidationTechnicienService() {
        this(new TechnicienDAO(), new UtilisateurDAO(), new AbonnementService());
    }

    public ValidationTechnicienService(TechnicienDAO technicienDAO, UtilisateurDAO utilisateurDAO,
                                       AbonnementService abonnementService) {
        this.technicienDAO = technicienDAO;
        this.utilisateurDAO = utilisateurDAO;
        this.abonnementService = abonnementService;
    }

    public List<Technicien> listerTechniciensAValider() {
        return technicienDAO.findByStatut(StatutCompte.EN_ATTENTE);
    }

    /** Valide un technicien et demarre automatiquement son mois d'essai gratuit (RF32, RG4). */
    public void validerTechnicien(int technicienId) {
        Technicien t = technicienDAO.findById(technicienId)
                .orElseThrow(() -> new IllegalArgumentException("Technicien introuvable."));
        if (t.getStatutCompte() != StatutCompte.EN_ATTENTE) {
            throw new IllegalArgumentException("Ce dossier n'est pas en attente de validation.");
        }
        updateDAO.approuver(technicienId);
        abonnementService.demarrerEssaiGratuit(technicienId);
    }

    /**
     * Refuse pour modification avec motif obligatoire. Si le nombre de soumissions atteint
     * le maximum configure (3), le refus devient automatiquement definitif (RG3, RG18).
     */
    public StatutCompte refuserPourModification(int technicienId, String motif) {
        if (!Validator.estNonVide(motif)) {
            throw new IllegalArgumentException("Un motif de refus est obligatoire (RG3).");
        }
        Technicien t = technicienDAO.findById(technicienId)
                .orElseThrow(() -> new IllegalArgumentException("Technicien introuvable."));

        int maxSoumissions = 3;
        try {
            maxSoumissions = Math.max(1, AppConfig.getInt("technicien.soumissions.max", 3));
        } catch (IllegalStateException ignored) {
        }

        StatutCompte cible = (t.getNombreSoumissions() >= maxSoumissions)
                ? StatutCompte.REFUSE_DEFINITIF
                : StatutCompte.REFUSE;

        updateDAO.refuser(technicienId, cible, motif.trim());
        return cible;
    }

    /** Refuse definitivement un technicien (email + CIN bloques, RF33, RG18). */
    public void refuserDefinitivement(int technicienId, String motif) {
        if (!Validator.estNonVide(motif)) {
            throw new IllegalArgumentException("Un motif est obligatoire pour un refus définitif (RG3).");
        }
        technicienDAO.findById(technicienId)
                .orElseThrow(() -> new IllegalArgumentException("Technicien introuvable."));
        updateDAO.refuser(technicienId, StatutCompte.REFUSE_DEFINITIF, motif.trim());
    }

    // ------------------------------------------------------------------ GESTION UTILISATEURS (RF35)

    public List<Utilisateur> rechercherUtilisateurs(String motCle, Role roleFiltre) {
        return utilisateurDAO.searchUtilisateurs(motCle, roleFiltre);
    }

    public void suspendreUtilisateur(int utilisateurId) {
        Utilisateur u = utilisateurDAO.findById(utilisateurId)
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur introuvable."));
        if (u.getRole() == Role.ADMIN) {
            throw new IllegalArgumentException("Impossible de suspendre un administrateur.");
        }
        utilisateurDAO.updateStatut(utilisateurId, StatutCompte.SUSPENDU);
    }

    public void reactiverUtilisateur(int utilisateurId) {
        Utilisateur u = utilisateurDAO.findById(utilisateurId)
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur introuvable."));
        if (u.getStatutCompte() != StatutCompte.SUSPENDU) {
            throw new IllegalArgumentException("Seul un compte suspendu peut être réactivé.");
        }
        utilisateurDAO.updateStatut(utilisateurId, StatutCompte.APPROUVE);
    }

    public void supprimerUtilisateur(int utilisateurId) {
        Utilisateur u = utilisateurDAO.findById(utilisateurId)
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur introuvable."));
        if (u.getRole() == Role.ADMIN) {
            throw new IllegalArgumentException("Impossible de supprimer le compte administrateur.");
        }
        utilisateurDAO.delete(utilisateurId);
    }

    private static class AdminTechUpdateDAO extends BaseDAO {
        AdminTechUpdateDAO() {
            super("la validation des techniciens");
        }

        void approuver(int technicienId) {
            inTransaction(cnx -> {
                executeUpdate(cnx, "UPDATE utilisateur SET statut_compte = 'APPROUVE' WHERE id = ?", technicienId);
                executeUpdate(cnx,
                        "UPDATE technicien SET motif_refus = NULL, date_approbation = CURDATE() WHERE id = ?",
                        technicienId);
                return null;
            });
        }

        void refuser(int technicienId, StatutCompte statut, String motif) {
            inTransaction(cnx -> {
                executeUpdate(cnx, "UPDATE utilisateur SET statut_compte = ? WHERE id = ?", statut, technicienId);
                executeUpdate(cnx, "UPDATE technicien SET motif_refus = ? WHERE id = ?", motif, technicienId);
                return null;
            });
        }
    }
}
