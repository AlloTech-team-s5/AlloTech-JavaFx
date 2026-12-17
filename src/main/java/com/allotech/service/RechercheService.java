package com.allotech.service;

import com.allotech.dao.BaseDAO;
import com.allotech.model.TechnicienApercu;

import java.util.ArrayList;
import java.util.List;

/**
 * Recherche multicritere de techniciens verifies et actifs (RF8, RF9, RF41, RG5, RG15).
 */
public class RechercheService extends BaseDAO {

    public RechercheService() {
        super("la recherche de techniciens");
    }

    /**
     * Recherche les techniciens APPROUVES ayant un essai ou abonnement actif,
     * avec priorite a la ville du client (RF8) et prise en charge multicritere
     * (categorie, ville, mot-cle, note minimale).
     */
    public List<TechnicienApercu> rechercher(Integer categorieId, String villeFiltre,
                                             String motCle, double noteMinimale, String villeClient) {
        StringBuilder sql = new StringBuilder(
                "SELECT u.id, u.nom_complet, u.ville, u.photo, "
                        + "t.categorie_id, cat.nom AS categorie_nom, t.experience, "
                        + "t.lien_localisation, t.score_moyenne, "
                        + "(SELECT COUNT(*) FROM avis av WHERE av.technicien_id = t.id) AS nb_avis, "
                        + "(SELECT COUNT(*) FROM demande dm WHERE dm.technicien_id = t.id AND dm.statut = 'EN_ATTENTE') AS nb_en_attente, "
                        + "EXISTS (SELECT 1 FROM abonnement ab2 JOIN plan_abonnement pl ON ab2.plan_id = pl.id "
                        + "        WHERE ab2.technicien_id = t.id AND ab2.statut = 'ACTIF' AND ab2.date_fin >= CURDATE() "
                        + "        AND LOWER(pl.nom) LIKE '%pro%') AS est_pro "
                        + "FROM utilisateur u "
                        + "JOIN technicien t ON u.id = t.id "
                        + "JOIN categorie cat ON t.categorie_id = cat.id "
                        + "WHERE u.role = 'TECHNICIEN' "
                        + "AND u.statut_compte = 'APPROUVE' "
                        + "AND cat.actif = TRUE "
                        + "AND EXISTS ("
                        + "    SELECT 1 FROM abonnement a "
                        + "    WHERE a.technicien_id = t.id "
                        + "      AND a.statut IN ('ESSAI', 'ACTIF') "
                        + "      AND a.date_fin >= CURDATE()"
                        + ") "
        );

        List<Object> params = new ArrayList<>();
        if (categorieId != null && categorieId > 0) {
            sql.append("AND t.categorie_id = ? ");
            params.add(categorieId);
        }
        if (villeFiltre != null && !villeFiltre.trim().isEmpty() && !"Toutes".equalsIgnoreCase(villeFiltre.trim())) {
            sql.append("AND LOWER(u.ville) = LOWER(?) ");
            params.add(villeFiltre.trim());
        }
        if (motCle != null && !motCle.trim().isEmpty()) {
            String pat = "%" + motCle.trim() + "%";
            sql.append("AND (u.nom_complet LIKE ? OR cat.nom LIKE ? OR u.ville LIKE ? OR COALESCE(t.experience, '') LIKE ?) ");
            params.add(pat);
            params.add(pat);
            params.add(pat);
            params.add(pat);
        }
        if (noteMinimale > 0) {
            sql.append("AND t.score_moyenne >= ? ");
            params.add(noteMinimale);
        }

        String vc = villeClient == null ? "" : villeClient.trim();
        sql.append("ORDER BY CASE WHEN LOWER(u.ville) = LOWER(?) THEN 0 ELSE 1 END, "
                + "est_pro DESC, t.score_moyenne DESC, u.nom_complet ASC");
        params.add(vc);

        return queryList(sql.toString(), rs -> {
            TechnicienApercu a = new TechnicienApercu();
            a.setId(rs.getInt("id"));
            a.setNomComplet(rs.getString("nom_complet"));
            a.setVille(rs.getString("ville"));
            a.setPhoto(rs.getString("photo"));
            a.setCategorieId(rs.getInt("categorie_id"));
            a.setCategorieNom(rs.getString("categorie_nom"));
            a.setExperience(rs.getString("experience"));
            a.setLienLocalisation(rs.getString("lien_localisation"));
            a.setScoreMoyenne(rs.getDouble("score_moyenne"));
            a.setNombreAvis(rs.getLong("nb_avis"));
            a.setDisponible(rs.getLong("nb_en_attente") < 5);
            a.setAbonnementPro(rs.getBoolean("est_pro"));
            return a;
        }, params.toArray());
    }

    /** Liste des villes disponibles parmi les techniciens visibles. */
    public List<String> listerVillesDisponibles() {
        return queryList(
                "SELECT DISTINCT u.ville FROM utilisateur u "
                        + "JOIN technicien t ON u.id = t.id "
                        + "WHERE u.role = 'TECHNICIEN' AND u.statut_compte = 'APPROUVE' "
                        + "AND u.ville IS NOT NULL AND TRIM(u.ville) <> '' "
                        + "ORDER BY u.ville",
                rs -> rs.getString("ville"));
    }
}
