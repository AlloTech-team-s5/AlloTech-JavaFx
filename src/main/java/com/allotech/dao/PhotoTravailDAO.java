package com.allotech.dao;

import com.allotech.model.PhotoTravail;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Acces MySQL pour la table {@code photo_travail} (galerie des realisations d'un technicien, RF22).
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
        return queryList("SELECT * FROM photo_travail ORDER BY date_ajout DESC, id DESC", MAPPER);
    }

    @Override
    public Optional<PhotoTravail> findById(int id) {
        return queryOne("SELECT * FROM photo_travail WHERE id = ?", MAPPER, id);
    }

    public List<PhotoTravail> findByTechnicienId(int technicienId) {
        return queryList(
                "SELECT * FROM photo_travail WHERE technicien_id = ? ORDER BY date_ajout DESC, id DESC",
                MAPPER,
                technicienId
        );
    }

    public long countByTechnicienId(int technicienId) {
        return count("SELECT COUNT(*) FROM photo_travail WHERE technicien_id = ?", technicienId);
    }

    @Override
    public PhotoTravail insert(PhotoTravail photo) {
        LocalDate date = photo.getDateAjout() != null ? photo.getDateAjout() : LocalDate.now();
        int id = executeInsert(
                "INSERT INTO photo_travail (technicien_id, chemin, description, date_ajout) VALUES (?, ?, ?, ?)",
                photo.getTechnicienId(),
                photo.getChemin(),
                photo.getDescription(),
                date
        );
        photo.setId(id);
        photo.setDateAjout(date);
        return photo;
    }

    @Override
    public boolean update(PhotoTravail photo) {
        return executeUpdate(
                "UPDATE photo_travail SET chemin = ?, description = ? WHERE id = ?",
                photo.getChemin(),
                photo.getDescription(),
                photo.getId()
        ) > 0;
    }

    @Override
    public boolean delete(int id) {
        return executeUpdate("DELETE FROM photo_travail WHERE id = ?", id) > 0;
    }
}
