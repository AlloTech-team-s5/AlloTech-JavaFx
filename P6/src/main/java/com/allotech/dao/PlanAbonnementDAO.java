package com.allotech.dao;

import com.allotech.model.PlanAbonnement;

import java.util.List;
import java.util.Optional;

/**
 * Acces MySQL pour la table {@code plan_abonnement} (RF37, RG14).
 */
public class PlanAbonnementDAO extends BaseDAO implements CrudDAO<PlanAbonnement> {

    private static final RowMapper<PlanAbonnement> MAPPER = rs -> new PlanAbonnement(
            rs.getInt("id"),
            rs.getString("nom"),
            rs.getDouble("prix"),
            rs.getInt("duree_jours"),
            rs.getBoolean("actif")
    );

    public PlanAbonnementDAO() {
        super("les plans d'abonnement");
    }

    @Override
    public List<PlanAbonnement> findAll() {
        return queryList("SELECT id, nom, prix, duree_jours, actif FROM plan_abonnement ORDER BY prix ASC, id ASC", MAPPER);
    }

    public List<PlanAbonnement> findAllActifs() {
        return queryList(
                "SELECT id, nom, prix, duree_jours, actif FROM plan_abonnement WHERE actif = TRUE ORDER BY prix ASC, id ASC",
                MAPPER
        );
    }

    @Override
    public Optional<PlanAbonnement> findById(int id) {
        return queryOne("SELECT id, nom, prix, duree_jours, actif FROM plan_abonnement WHERE id = ?", MAPPER, id);
    }

    public Optional<PlanAbonnement> findByNom(String nom) {
        return queryOne("SELECT id, nom, prix, duree_jours, actif FROM plan_abonnement WHERE LOWER(nom) = LOWER(?)", MAPPER, nom);
    }

    public long countAbonnements(int planId) {
        return count("SELECT COUNT(*) FROM abonnement WHERE plan_id = ?", planId);
    }

    @Override
    public PlanAbonnement insert(PlanAbonnement plan) {
        int id = executeInsert(
                "INSERT INTO plan_abonnement (nom, prix, duree_jours, actif) VALUES (?, ?, ?, ?)",
                plan.getNom(),
                plan.getPrix(),
                plan.getDureeJours(),
                plan.isActif()
        );
        plan.setId(id);
        return plan;
    }

    @Override
    public boolean update(PlanAbonnement plan) {
        return executeUpdate(
                "UPDATE plan_abonnement SET nom = ?, prix = ?, duree_jours = ?, actif = ? WHERE id = ?",
                plan.getNom(),
                plan.getPrix(),
                plan.getDureeJours(),
                plan.isActif(),
                plan.getId()
        ) > 0;
    }

    public boolean updateActif(int id, boolean actif) {
        return executeUpdate("UPDATE plan_abonnement SET actif = ? WHERE id = ?", actif, id) > 0;
    }

    @Override
    public boolean delete(int id) {
        return executeUpdate("DELETE FROM plan_abonnement WHERE id = ?", id) > 0;
    }
}
