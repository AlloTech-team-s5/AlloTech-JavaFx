package com.allotech.service;

import com.allotech.dao.PlanAbonnementDAO;
import com.allotech.model.PlanAbonnement;
import com.allotech.util.Validator;

import java.util.List;
import java.util.Optional;

/**
 * Logique metier des plans d'abonnement (RF37, RG14).
 */
public class PlanAbonnementService {

    private final PlanAbonnementDAO dao;

    public PlanAbonnementService() {
        this(new PlanAbonnementDAO());
    }

    public PlanAbonnementService(PlanAbonnementDAO dao) {
        this.dao = dao;
    }

    public List<PlanAbonnement> lister() {
        return dao.findAll();
    }

    public List<PlanAbonnement> listerActifs() {
        return dao.findAllActifs();
    }

    public PlanAbonnement ajouter(String nom, double prix, int dureeJours) {
        String nomPropre = validerChamps(nom, prix, dureeJours);
        if (dao.findByNom(nomPropre).isPresent()) {
            throw new IllegalArgumentException("Un plan nommé « " + nomPropre + " » existe déjà.");
        }
        return dao.insert(new PlanAbonnement(nomPropre, prix, dureeJours));
    }

    public PlanAbonnement modifier(int id, String nom, double prix, int dureeJours, boolean actif) {
        PlanAbonnement existant = trouver(id);
        String nomPropre = validerChamps(nom, prix, dureeJours);

        Optional<PlanAbonnement> memeNom = dao.findByNom(nomPropre);
        if (memeNom.isPresent() && memeNom.get().getId() != id) {
            throw new IllegalArgumentException("Un plan nommé « " + nomPropre + " » existe déjà.");
        }
        existant.setNom(nomPropre);
        existant.setPrix(prix);
        existant.setDureeJours(dureeJours);
        existant.setActif(actif);
        dao.update(existant);
        return existant;
    }

    public void activer(int id) {
        trouver(id);
        dao.updateActif(id, true);
    }

    public void desactiver(int id) {
        trouver(id);
        dao.updateActif(id, false);
    }

    /**
     * Supprime le plan s'il n'est lie a aucun abonnement ; sinon le desactive seulement (RG14).
     *
     * @return true si supprime, false si desactive
     */
    public boolean supprimerOuDesactiver(int id) {
        trouver(id);
        if (dao.countAbonnements(id) > 0) {
            dao.updateActif(id, false);
            return false;
        }
        return dao.delete(id);
    }

    private PlanAbonnement trouver(int id) {
        return dao.findById(id).orElseThrow(() -> new IllegalArgumentException("Plan d'abonnement introuvable."));
    }

    private static String validerChamps(String nom, double prix, int dureeJours) {
        if (!Validator.estNonVide(nom) || !Validator.longueurEntre(nom, 2, 80)) {
            throw new IllegalArgumentException("Le nom du plan doit contenir entre 2 et 80 caractères.");
        }
        if (prix < 0) {
            throw new IllegalArgumentException("Le prix du plan ne peut pas être négatif.");
        }
        if (dureeJours <= 0) {
            throw new IllegalArgumentException("La durée du plan doit être supérieure à 0 jour.");
        }
        return nom.trim();
    }
}
