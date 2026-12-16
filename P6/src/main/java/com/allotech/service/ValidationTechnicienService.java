package com.allotech.service;

import com.allotech.dao.ValidationTechnicienDAO;
import com.allotech.model.DossierTechnicien;
import com.allotech.model.StatutCompte;
import com.allotech.util.AppConfig;
import com.allotech.util.Validator;

import java.util.List;

/**
 * Logique metier de verification des dossiers techniciens par l'administrateur (RF31-RF33, RG2-RG4, RG18).
 */
public class ValidationTechnicienService {

    private static final int SOUMISSIONS_MAX_DEFAUT = 3;

    private final ValidationTechnicienDAO dao;
    private final AbonnementService abonnementService;

    public ValidationTechnicienService() {
        this(new ValidationTechnicienDAO(), new AbonnementService());
    }

    public ValidationTechnicienService(ValidationTechnicienDAO dao, AbonnementService abonnementService) {
        this.dao = dao;
        this.abonnementService = abonnementService;
    }

    public int getMaxSoumissions() {
        try {
            return Math.max(1, AppConfig.getInt("technicien.soumissions.max", SOUMISSIONS_MAX_DEFAUT));
        } catch (IllegalStateException e) {
            return SOUMISSIONS_MAX_DEFAUT;
        }
    }

    public List<DossierTechnicien> listerDossiersEnAttente() {
        return dao.findDossiersEnAttente();
    }

    /**
     * Valide le dossier du technicien et demarre son mois d'essai gratuit (RF32, RG4).
     */
    public void validerTechnicien(int technicienId) {
        DossierTechnicien dossier = dao.findDossierById(technicienId)
                .orElseThrow(() -> new IllegalArgumentException("Dossier technicien introuvable."));
        if (dossier.getStatutCompte() != StatutCompte.EN_ATTENTE) {
            throw new IllegalStateException("Seul un dossier en attente peut être validé.");
        }
        if (!dao.validerTechnicien(technicienId)) {
            throw new IllegalStateException("Échec de la validation du technicien.");
        }
        abonnementService.demarrerEssaiGratuit(technicienId);
    }

    /**
     * Refuse le dossier pour modification avec motif obligatoire.
     * Au bout de 3 soumissions/refus, le refus devient automatiquement definitif (RG3).
     *
     * @return le statut applique ({@link StatutCompte#REFUSE} ou {@link StatutCompte#REFUSE_DEFINITIF})
     */
    public StatutCompte refuserPourModification(int technicienId, String motif) {
        if (!Validator.estNonVide(motif)) {
            throw new IllegalArgumentException("Le motif du refus est obligatoire.");
        }
        DossierTechnicien dossier = dao.findDossierById(technicienId)
                .orElseThrow(() -> new IllegalArgumentException("Dossier technicien introuvable."));
        if (dossier.getStatutCompte() != StatutCompte.EN_ATTENTE) {
            throw new IllegalStateException("Seul un dossier en attente peut être refusé.");
        }

        StatutCompte cible = dossier.getNombreSoumissions() >= getMaxSoumissions()
                ? StatutCompte.REFUSE_DEFINITIF
                : StatutCompte.REFUSE;

        dao.refuserTechnicien(technicienId, cible, motif.trim());
        return cible;
    }

    /**
     * Refuse definitivement le dossier : e-mail et CIN restent bloques (RF33, RG18).
     */
    public void refuserDefinitivement(int technicienId, String motif) {
        if (!Validator.estNonVide(motif)) {
            throw new IllegalArgumentException("Le motif du refus définitif est obligatoire.");
        }
        DossierTechnicien dossier = dao.findDossierById(technicienId)
                .orElseThrow(() -> new IllegalArgumentException("Dossier technicien introuvable."));
        if (dossier.getStatutCompte() != StatutCompte.EN_ATTENTE) {
            throw new IllegalStateException("Seul un dossier en attente peut être refusé définitivement.");
        }
        dao.refuserTechnicien(technicienId, StatutCompte.REFUSE_DEFINITIF, motif.trim());
    }
}
