package com.allotech.service;

import com.allotech.dao.AbonnementDAO;
import com.allotech.dao.PlanAbonnementDAO;
import com.allotech.model.Abonnement;
import com.allotech.model.PlanAbonnement;
import com.allotech.util.AppConfig;
import com.allotech.util.Validator;

import java.util.List;
import java.util.Optional;

/**
 * Logique metier des plans d'abonnement et souscriptions (RF28, RF29, RF37, RG4, RG14).
 */
public class AbonnementService {

    private final PlanAbonnementDAO planDAO;
    private final AbonnementDAO abonnementDAO;

    public AbonnementService() {
        this(new PlanAbonnementDAO(), new AbonnementDAO());
    }

    public AbonnementService(PlanAbonnementDAO planDAO, AbonnementDAO abonnementDAO) {
        this.planDAO = planDAO;
        this.abonnementDAO = abonnementDAO;
    }

    public List<PlanAbonnement> listerTousLesPlans() {
        return planDAO.findAll();
    }

    public List<PlanAbonnement> listerPlansActifs() {
        return planDAO.findAllActifs();
    }

    public PlanAbonnement ajouterPlan(String nom, double prix, int dureeJours) {
        validerPlan(nom, prix, dureeJours);
        String nomPropre = nom.trim();
        if (planDAO.findByNom(nomPropre).isPresent()) {
            throw new IllegalArgumentException("Un plan nommé « " + nomPropre + " » existe déjà.");
        }
        return planDAO.insert(new PlanAbonnement(nomPropre, prix, dureeJours, true));
    }

    public PlanAbonnement modifierPlan(int id, String nom, double prix, int dureeJours, boolean actif) {
        PlanAbonnement existant = planDAO.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Plan d'abonnement introuvable."));
        validerPlan(nom, prix, dureeJours);
        String nomPropre = nom.trim();

        Optional<PlanAbonnement> memeNom = planDAO.findByNom(nomPropre);
        if (memeNom.isPresent() && memeNom.get().getId() != id) {
            throw new IllegalArgumentException("Un autre plan porte déjà le nom « " + nomPropre + " ».");
        }
        existant.setNom(nomPropre);
        existant.setPrix(prix);
        existant.setDureeJours(dureeJours);
        existant.setActif(actif);
        planDAO.update(existant);
        return existant;
    }

    public void basculerActif(int planId, boolean actif) {
        planDAO.findById(planId)
                .orElseThrow(() -> new IllegalArgumentException("Plan d'abonnement introuvable."));
        planDAO.updateActif(planId, actif);
    }

    /** RG14 : un plan deja utilise est desactive au lieu d'etre supprime. */
    public boolean supprimerOuDesactiverPlan(int planId) {
        planDAO.findById(planId)
                .orElseThrow(() -> new IllegalArgumentException("Plan d'abonnement introuvable."));
        if (planDAO.countAbonnementsUtilisant(planId) > 0) {
            planDAO.updateActif(planId, false);
            return false;
        }
        return planDAO.delete(planId);
    }

    public Abonnement demarrerEssaiGratuit(int technicienId) {
        int duree = 30;
        try {
            duree = Math.max(1, AppConfig.getInt("abonnement.essai.jours", 30));
        } catch (IllegalStateException ignored) {
        }
        return abonnementDAO.demarrerEssaiGratuit(technicienId, duree);
    }

    public Optional<Abonnement> getAbonnementActuel(int technicienId) {
        return abonnementDAO.findDernierByTechnicien(technicienId);
    }

    /** Paiement simule (RF29) : active immediatement le plan choisi. */
    public Abonnement souscrirePlanSimule(int technicienId, int planId) {
        PlanAbonnement plan = planDAO.findById(planId)
                .orElseThrow(() -> new IllegalArgumentException("Plan sélectionné introuvable."));
        if (!plan.isActif()) {
            throw new IllegalArgumentException("Ce plan est actuellement désactivé.");
        }
        return abonnementDAO.souscrirePlan(technicienId, plan.getId(), plan.getDureeJours());
    }

    private static void validerPlan(String nom, double prix, int dureeJours) {
        if (!Validator.estNonVide(nom) || !Validator.longueurEntre(nom, 2, 80)) {
            throw new IllegalArgumentException("Le nom du plan doit contenir entre 2 et 80 caractères.");
        }
        if (prix < 0) {
            throw new IllegalArgumentException("Le prix du plan ne peut pas être négatif.");
        }
        if (dureeJours <= 0) {
            throw new IllegalArgumentException("La durée du plan doit être supérieure à 0 jour.");
        }
    }
}
