package com.allotech.dao;

import com.allotech.model.StatutCompte;
import com.allotech.model.Technicien;

import java.util.List;
import java.util.Optional;

/**
 * Acces MySQL dedie au profil et au cycle de vie du technicien (P4).
 */
public class TechnicienDAO extends BaseDAO {

    private static final String SELECT_COMPLET =
            "SELECT u.*, t.categorie_id, cat.nom AS categorie_nom, t.cin, t.photo_cin, t.cv, "
                    + "t.experience, t.lien_localisation, t.score_moyenne, t.motif_refus, "
                    + "t.nombre_soumissions, t.date_approbation "
                    + "FROM utilisateur u "
                    + "JOIN technicien t ON u.id = t.id "
                    + "JOIN categorie cat ON t.categorie_id = cat.id ";

    private static final RowMapper<Technicien> MAPPER = rs -> new Technicien(
            rs.getInt("id"),
            rs.getString("nom_complet"),
            rs.getString("email"),
            rs.getString("mot_de_passe"),
            rs.getString("telephone"),
            rs.getString("ville"),
            rs.getString("photo"),
            getEnum(rs, "statut_compte", StatutCompte.class),
            getDateTime(rs, "date_inscription"),
            rs.getInt("categorie_id"),
            rs.getString("categorie_nom"),
            rs.getString("cin"),
            rs.getString("photo_cin"),
            rs.getString("cv"),
            rs.getString("experience"),
            rs.getString("lien_localisation"),
            rs.getDouble("score_moyenne"),
            rs.getString("motif_refus"),
            rs.getInt("nombre_soumissions"),
            getDate(rs, "date_approbation")
    );

    public TechnicienDAO() {
        super("les techniciens");
    }

    public Optional<Technicien> findById(int id) {
        return queryOne(SELECT_COMPLET + "WHERE u.id = ?", MAPPER, id);
    }

    public List<Technicien> findByStatut(StatutCompte statut) {
        return queryList(SELECT_COMPLET + "WHERE u.statut_compte = ? ORDER BY u.date_inscription DESC", MAPPER, statut);
    }

    public boolean updateProfilProfessionnel(int technicienId, String nomComplet, String ville,
                                             String experience, String cv, String lienLocalisation, String photo) {
        return inTransaction(cnx -> {
            int u = executeUpdate(cnx,
                    "UPDATE utilisateur SET nom_complet = ?, ville = ?, photo = ? WHERE id = ?",
                    nomComplet, ville, photo, technicienId);
            executeUpdate(cnx,
                    "UPDATE technicien SET experience = ?, cv = ?, lien_localisation = ? WHERE id = ?",
                    experience, cv, lienLocalisation, technicienId);
            return u > 0;
        });
    }

    public boolean updateScoreMoyenne(int technicienId, double moyenne) {
        return executeUpdate("UPDATE technicien SET score_moyenne = ? WHERE id = ?", moyenne, technicienId) > 0;
    }
}
