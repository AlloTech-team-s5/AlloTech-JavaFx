package com.allotech.service;

import com.allotech.dao.AbonnementDAO;
import com.allotech.dao.PlanAbonnementDAO;
import com.allotech.model.Abonnement;
import com.allotech.model.PlanAbonnement;
import com.allotech.model.StatutAbonnement;
import com.allotech.util.AppConfig;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Gestion des periodes d'essai gratuit et des abonnements techniciens (RF28, RF29, RG4).
 */
public class AbonnementService {

    private static final int ESSAI_JOURS_DEFAUT = 30;

    private final AbonnementDAO abonnementDAO;
    private final PlanAbonnementDAO planDAO;

    public AbonnementService() {
        this(new AbonnementDAO(), new PlanAbonnementDAO());
    }

    public AbonnementService(AbonnementDAO abonnementDAO, PlanAbonnementDAO planDAO) {
        this.abonnementDAO = abonnementDAO;
        this.planDAO = planDAO;
    }

    public int getDureeEssaiJours() {
        try {
            return Math.max(1, AppConfig.getInt("abonnement.essai.jours", ESSAI_JOURS_DEFAUT));
        } catch (IllegalStateException e) {
            return ESSAI_JOURS_DEFAUT;
        }
    }

    /**
     * Demarre la periode d'essai gratuit (1 mois) lors de l'approbation d'un technicien (RF32, RG4).
     */
    public Abonnement demarrerEssaiGratuit(int technicienId) {
        if (technicienId <= 0) {
            throw new IllegalArgumentException("Technicien invalide.");
        }
        Optional<Abonnement> existant = abonnementDAO.findActiveByTechnicienId(technicienId);
        if (existant.isPresent()) {
            return existant.get();
        }
        LocalDate debut = LocalDate.now();
        LocalDate fin = debut.plusDays(getDureeEssaiJours());
        Abonnement essai = new Abonnement(0, technicienId, null, debut, fin, true, StatutAbonnement.ESSAI);
        essai.setNomPlan("Essai gratuit");
        return abonnementDAO.insert(essai);
    }

    /**
     * Enregistre un nouvel abonnement payant apres clic sur « Payer (simule) » (RF29).
     */
    public Abonnement souscrirePlan(int technicienId, int planId) {
        if (technicienId <= 0) {
            throw new IllegalArgumentException("Technicien invalide.");
        }
        PlanAbonnement plan = planDAO.findById(planId)
                .orElseThrow(() -> new IllegalArgumentException("Plan d'abonnement introuvable."));
        if (!plan.isActif()) {
            throw new IllegalStateException("Ce plan d'abonnement est actuellement désactivé.");
        }

        abonnementDAO.cloturerActifs(technicienId);
        LocalDate debut = LocalDate.now();
        LocalDate fin = debut.plusDays(plan.getDureeJours());
        Abonnement nouveau = new Abonnement(0, technicienId, plan.getId(), debut, fin, false, StatutAbonnement.ACTIF);
        nouveau.setNomPlan(plan.getNom());
        nouveau.setPrixPlan(plan.getPrix());
        return abonnementDAO.insert(nouveau);
    }

    public Optional<Abonnement> consulterAbonnementActif(int technicienId) {
        try {
            abonnementDAO.expirerAbonnementsEchus();
        } catch (RuntimeException ignored) {
        }
        return abonnementDAO.findActiveByTechnicienId(technicienId);
    }

    public List<Abonnement> listerHistorique(int technicienId) {
        return abonnementDAO.findByTechnicienId(technicienId);
    }

    public List<PlanAbonnement> listerPlansActifs() {
        return planDAO.findAllActifs();
    }

    public int verifierEtExpirerAbonnements() {
        return abonnementDAO.expirerAbonnementsEchus();
    }
}
