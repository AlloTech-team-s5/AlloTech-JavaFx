package com.allotech.dao;

import com.allotech.model.Disponibilite;
import com.allotech.model.JourSemaine;

import java.util.List;
import java.util.Optional;

/**
 * Acces MySQL a la table {@code disponibilite} : CRUD des creneaux horaires.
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
        return queryList("SELECT * FROM disponibilite ORDER BY technicien_id, jour_semaine, heure_debut", MAPPER);
    }

    @Override
    public Optional<Disponibilite> findById(int id) {
        return queryOne("SELECT * FROM disponibilite WHERE id = ?", MAPPER, id);
    }

    public List<Disponibilite> findByTechnicien(int technicienId) {
        return queryList(
                "SELECT * FROM disponibilite WHERE technicien_id = ? "
                        + "ORDER BY FIELD(jour_semaine,'LUNDI','MARDI','MERCREDI','JEUDI','VENDREDI','SAMEDI','DIMANCHE'), heure_debut",
                MAPPER, technicienId);
    }

    @Override
    public Disponibilite insert(Disponibilite d) {
        int id = executeInsert(
                "INSERT INTO disponibilite (technicien_id, jour_semaine, heure_debut, heure_fin) VALUES (?, ?, ?, ?)",
                d.getTechnicienId(), d.getJourSemaine(), d.getHeureDebut(), d.getHeureFin());
        d.setId(id);
        return d;
    }

    @Override
    public boolean update(Disponibilite d) {
        return executeUpdate(
                "UPDATE disponibilite SET jour_semaine = ?, heure_debut = ?, heure_fin = ? WHERE id = ?",
                d.getJourSemaine(), d.getHeureDebut(), d.getHeureFin(), d.getId()) > 0;
    }

    @Override
    public boolean delete(int id) {
        return executeUpdate("DELETE FROM disponibilite WHERE id = ?", id) > 0;
    }

    public void remplacerHorairesTechnicien(int technicienId, List<Disponibilite> nouveaux) {
        inTransaction(cnx -> {
            executeUpdate(cnx, "DELETE FROM disponibilite WHERE technicien_id = ?", technicienId);
            for (Disponibilite d : nouveaux) {
                executeInsert(cnx,
                        "INSERT INTO disponibilite (technicien_id, jour_semaine, heure_debut, heure_fin) VALUES (?, ?, ?, ?)",
                        technicienId, d.getJourSemaine(), d.getHeureDebut(), d.getHeureFin());
            }
            return null;
        });
    }
}
