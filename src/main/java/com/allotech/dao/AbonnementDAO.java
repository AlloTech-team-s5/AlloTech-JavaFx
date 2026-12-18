package com.allotech.dao;

import com.allotech.model.Abonnement;
import com.allotech.model.StatutAbonnement;

import java.time.LocalDate;
import java.util.Optional;

/**
 * Acces MySQL a la table {@code abonnement}.
 */
public class AbonnementDAO extends BaseDAO {

    private static final RowMapper<Abonnement> MAPPER = rs -> {
        Abonnement a = new Abonnement();
        a.setId(rs.getInt("id"));
        a.setTechnicienId(rs.getInt("technicien_id"));
        a.setPlanId(getIntegerOrNull(rs, "plan_id"));
        a.setPlanNom(rs.getString("plan_nom"));
        a.setPlanPrix(getDoubleOrNull(rs, "plan_prix"));
        a.setDateDebut(getDate(rs, "date_debut"));
        a.setDateFin(getDate(rs, "date_fin"));
        a.setPeriodeGratuite(rs.getBoolean("periode_gratuite"));
        a.setStatut(getEnum(rs, "statut", StatutAbonnement.class));
        return a;
    };

    public AbonnementDAO() {
        super("les abonnements");
    }

    public Optional<Abonnement> findDernierByTechnicien(int technicienId) {
        return queryOne(
                "SELECT a.*, p.nom AS plan_nom, p.prix AS plan_prix "
                        + "FROM abonnement a LEFT JOIN plan_abonnement p ON a.plan_id = p.id "
                        + "WHERE a.technicien_id = ? ORDER BY a.date_fin DESC, a.id DESC LIMIT 1",
                MAPPER, technicienId);
    }

    public Abonnement demarrerEssaiGratuit(int technicienId, int dureeJours) {
        LocalDate debut = LocalDate.now();
        LocalDate fin = debut.plusDays(dureeJours);
        int id = executeInsert(
                "INSERT INTO abonnement (technicien_id, plan_id, date_debut, date_fin, periode_gratuite, statut) "
                        + "VALUES (?, NULL, ?, ?, TRUE, 'ESSAI')",
                technicienId, debut, fin);
        return queryOne(
                "SELECT a.*, NULL AS plan_nom, NULL AS plan_prix FROM abonnement a WHERE a.id = ?",
                MAPPER, id).orElseThrow();
    }

    public Abonnement souscrirePlan(int technicienId, int planId, int dureeJours) {
        LocalDate debut = LocalDate.now();
        LocalDate fin = debut.plusDays(dureeJours);
        int id = inTransaction(cnx -> {
            executeUpdate(cnx,
                    "UPDATE abonnement SET statut = 'EXPIRE' WHERE technicien_id = ? AND statut IN ('ESSAI', 'ACTIF')",
                    technicienId);
            return executeInsert(cnx,
                    "INSERT INTO abonnement (technicien_id, plan_id, date_debut, date_fin, periode_gratuite, statut) "
                            + "VALUES (?, ?, ?, ?, FALSE, 'ACTIF')",
                    technicienId, planId, debut, fin);
        });
        return queryOne(
                "SELECT a.*, p.nom AS plan_nom, p.prix AS plan_prix "
                        + "FROM abonnement a LEFT JOIN plan_abonnement p ON a.plan_id = p.id WHERE a.id = ?",
                MAPPER, id).orElseThrow();
    }
}
