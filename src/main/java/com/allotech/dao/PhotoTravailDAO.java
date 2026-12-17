package com.allotech.dao;

import com.allotech.model.PhotoTravail;

import java.util.List;
import java.util.Optional;

/**
 * Acces MySQL a la table {@code photo_travail}.
 */
public class PhotoTravailDAO extends BaseDAO implements CrudDAO<PhotoTravail> {

    private static final RowMapper<PhotoTravail> MAPPER = rs -> new PhotoTravail(
            rs.getInt("id"),
            rs.getInt("technicien_id"),
            rs.getString("chemin"),
            rs.getString("description"),
            getDate(rs, "date_ajout")
    );

    public PhotoTravailDAO() {
        super("les photos de travaux");
    }

    @Override
    public List<PhotoTravail> findAll() {
        return queryList("SELECT * FROM photo_travail ORDER BY id DESC", MAPPER);
    }

    @Override
    public Optional<PhotoTravail> findById(int id) {
        return queryOne("SELECT * FROM photo_travail WHERE id = ?", MAPPER, id);
    }

    public List<PhotoTravail> findByTechnicien(int technicienId) {
        return queryList("SELECT * FROM photo_travail WHERE technicien_id = ? ORDER BY date_ajout DESC, id DESC",
                MAPPER, technicienId);
    }

    @Override
    public PhotoTravail insert(PhotoTravail p) {
        int id = executeInsert(
                "INSERT INTO photo_travail (technicien_id, chemin, description) VALUES (?, ?, ?)",
                p.getTechnicienId(), p.getChemin(), p.getDescription());
        p.setId(id);
        return p;
    }

    @Override
    public boolean update(PhotoTravail p) {
        return executeUpdate(
                "UPDATE photo_travail SET chemin = ?, description = ? WHERE id = ?",
                p.getChemin(), p.getDescription(), p.getId()) > 0;
    }

    @Override
    public boolean delete(int id) {
        return executeUpdate("DELETE FROM photo_travail WHERE id = ?", id) > 0;
    }
}
