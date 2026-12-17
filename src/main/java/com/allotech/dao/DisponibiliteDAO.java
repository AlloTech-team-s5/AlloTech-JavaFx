package com.allotech.dao;

import com.allotech.model.Disponibilite;
import com.allotech.model.JourSemaine;

import java.sql.Time;
import java.util.List;
import java.util.Optional;

/**
 * Acces MySQL pour la table {@code disponibilite} (CRUD complet des creneaux horaires).
 */
public class DisponibiliteDAO extends BaseDAO implements CrudDAO<Disponibilite> {

    private static final RowMapper<Disponibilite> MAPPER = rs -> new Disponibilite(
            rs.getInt("id"),
            rs.getInt("technicien_id"),
            getEnum(rs, "jour_semaine", JourSemaine.class),
            getTime(rs, "heure_debut"),
            getTime(rs, "heure_fin")
    );

    public DisponibiliteDAO() {
        super("les disponibilités");
    }

    @Override
    public List<Disponibilite> findAll() {
        return queryList(
                "SELECT * FROM disponibilite ORDER BY technicien_id, FIELD(jour_semaine,'LUNDI','MARDI','MERCREDI','JEUDI','VENDREDI','SAMEDI','DIMANCHE'), heure_debut",
                MAPPER
        );
    }

    @Override
    public Optional<Disponibilite> findById(int id) {
        return queryOne("SELECT * FROM disponibilite WHERE id = ?", MAPPER, id);
    }

    public List<Disponibilite> findByTechnicienId(int technicienId) {
        return queryList(
                "SELECT * FROM disponibilite WHERE technicien_id = ? "
                        + "ORDER BY FIELD(jour_semaine,'LUNDI','MARDI','MERCREDI','JEUDI','VENDREDI','SAMEDI','DIMANCHE'), heure_debut",
                MAPPER,
                technicienId
        );
    }

    public List<Disponibilite> findByTechnicienAndJour(int technicienId, JourSemaine jour) {
        return queryList(
                "SELECT * FROM disponibilite WHERE technicien_id = ? AND jour_semaine = ? ORDER BY heure_debut",
                MAPPER,
                technicienId,
                jour
        );
    }

    @Override
    public Disponibilite insert(Disponibilite d) {
        int id = executeInsert(
                "INSERT INTO disponibilite (technicien_id, jour_semaine, heure_debut, heure_fin) VALUES (?, ?, ?, ?)",
                d.getTechnicienId(),
                d.getJourSemaine(),
                Time.valueOf(d.getHeureDebut()),
                Time.valueOf(d.getHeureFin())
        );
        d.setId(id);
        return d;
    }

    @Override
    public boolean update(Disponibilite d) {
        return executeUpdate(
                "UPDATE disponibilite SET jour_semaine = ?, heure_debut = ?, heure_fin = ? WHERE id = ?",
                d.getJourSemaine(),
                Time.valueOf(d.getHeureDebut()),
                Time.valueOf(d.getHeureFin()),
                d.getId()
        ) > 0;
    }

    @Override
    public boolean delete(int id) {
        return executeUpdate("DELETE FROM disponibilite WHERE id = ?", id) > 0;
    }

    public void remplacerPourTechnicien(int technicienId, List<Disponibilite> creneaux) {
        inTransaction(cnx -> {
            executeUpdate(cnx, "DELETE FROM disponibilite WHERE technicien_id = ?", technicienId);
            for (Disponibilite d : creneaux) {
                int id = executeInsert(
                        cnx,
                        "INSERT INTO disponibilite (technicien_id, jour_semaine, heure_debut, heure_fin) VALUES (?, ?, ?, ?)",
                        technicienId,
                        d.getJourSemaine(),
                        Time.valueOf(d.getHeureDebut()),
                        Time.valueOf(d.getHeureFin())
                );
                d.setId(id);
                d.setTechnicienId(technicienId);
            }
            return null;
        });
    }
}
