package com.allotech.dao;

import com.allotech.model.Abonnement;
import com.allotech.model.StatutAbonnement;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Acces MySQL pour la table {@code abonnement} (RF28, RF29, RG4).
 */
public class AbonnementDAO extends BaseDAO implements CrudDAO<Abonnement> {

    private static final String SELECT_BASE =
            "SELECT a.id, a.technicien_id, a.plan_id, a.date_debut, a.date_fin, a.periode_gratuite, a.statut, "
                    + "p.nom AS nom_plan, p.prix AS prix_plan "
                    + "FROM abonnement a "
                    + "LEFT JOIN plan_abonnement p ON p.id = a.plan_id ";

    private static final RowMapper<Abonnement> MAPPER = AbonnementDAO::mapper;

    public AbonnementDAO() {
        super("les abonnements");
    }

    @Override
    public List<Abonnement> findAll() {
        return queryList(SELECT_BASE + "ORDER BY a.date_debut DESC, a.id DESC", MAPPER);
    }

    @Override
    public Optional<Abonnement> findById(int id) {
        return queryOne(SELECT_BASE + "WHERE a.id = ?", MAPPER, id);
    }

    public List<Abonnement> findByTechnicienId(int technicienId) {
        return queryList(SELECT_BASE + "WHERE a.technicien_id = ? ORDER BY a.date_fin DESC, a.id DESC", MAPPER, technicienId);
    }

    public Optional<Abonnement> findActiveByTechnicienId(int technicienId) {
        return queryOne(
                SELECT_BASE + "WHERE a.technicien_id = ? AND a.statut IN ('ESSAI', 'ACTIF') AND a.date_fin >= CURDATE() "
                        + "ORDER BY a.date_fin DESC, a.id DESC LIMIT 1",
                MAPPER,
                technicienId
        );
    }

    public int cloturerActifs(int technicienId) {
        return executeUpdate(
                "UPDATE abonnement SET statut = 'EXPIRE' WHERE technicien_id = ? AND statut IN ('ESSAI', 'ACTIF')",
                technicienId
        );
    }

    public int expirerAbonnementsEchus() {
        return executeUpdate(
                "UPDATE abonnement SET statut = 'EXPIRE' WHERE statut IN ('ESSAI', 'ACTIF') AND date_fin < CURDATE()"
        );
    }

    @Override
    public Abonnement insert(Abonnement ab) {
        int id = executeInsert(
                "INSERT INTO abonnement (technicien_id, plan_id, date_debut, date_fin, periode_gratuite, statut) "
                        + "VALUES (?, ?, ?, ?, ?, ?)",
                ab.getTechnicienId(),
                ab.getPlanId(),
                ab.getDateDebut(),
                ab.getDateFin(),
                ab.isPeriodeGratuite(),
                ab.getStatut()
        );
        ab.setId(id);
        return ab;
    }

    @Override
    public boolean update(Abonnement ab) {
        return executeUpdate(
                "UPDATE abonnement SET plan_id = ?, date_debut = ?, date_fin = ?, periode_gratuite = ?, statut = ? WHERE id = ?",
                ab.getPlanId(),
                ab.getDateDebut(),
                ab.getDateFin(),
                ab.isPeriodeGratuite(),
                ab.getStatut(),
                ab.getId()
        ) > 0;
    }

    @Override
    public boolean delete(int id) {
        return executeUpdate("DELETE FROM abonnement WHERE id = ?", id) > 0;
    }

    private static Abonnement mapper(ResultSet rs) throws SQLException {
        Abonnement ab = new Abonnement(
                rs.getInt("id"),
                rs.getInt("technicien_id"),
                getIntegerOrNull(rs, "plan_id"),
                getDate(rs, "date_debut"),
                getDate(rs, "date_fin"),
                rs.getBoolean("periode_gratuite"),
                getEnum(rs, "statut", StatutAbonnement.class)
        );
        ab.setNomPlan(rs.getString("nom_plan"));
        Double prix = getDoubleOrNull(rs, "prix_plan");
        ab.setPrixPlan(prix != null ? prix : 0.0);
        return ab;
    }
}
