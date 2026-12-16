package com.allotech.dao;

import com.allotech.model.DossierTechnicien;
import com.allotech.model.Role;
import com.allotech.model.StatutCompte;
import com.allotech.model.UtilisateurAdminVue;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Acces MySQL pour la validation des dossiers techniciens et la gestion admin des utilisateurs (RF31-RF35).
 */
public class ValidationTechnicienDAO extends BaseDAO {

    private static final String SELECT_DOSSIER =
            "SELECT u.id, u.nom_complet, u.email, u.telephone, u.ville, u.photo, u.statut_compte, u.date_inscription, "
                    + "t.categorie_id, c.nom AS categorie_nom, t.cin, t.photo_cin, t.cv, t.experience, "
                    + "t.motif_refus, t.nombre_soumissions "
                    + "FROM technicien t "
                    + "JOIN utilisateur u ON u.id = t.id "
                    + "JOIN categorie c ON c.id = t.categorie_id ";

    public ValidationTechnicienDAO() {
        super("la validation et les utilisateurs");
    }

    public List<DossierTechnicien> findDossiersEnAttente() {
        return queryList(
                SELECT_DOSSIER + "WHERE u.role = 'TECHNICIEN' AND u.statut_compte = 'EN_ATTENTE' ORDER BY u.date_inscription ASC, u.id ASC",
                ValidationTechnicienDAO::mapperDossier
        );
    }

    public Optional<DossierTechnicien> findDossierById(int technicienId) {
        return queryOne(SELECT_DOSSIER + "WHERE u.id = ? AND u.role = 'TECHNICIEN'",
                ValidationTechnicienDAO::mapperDossier, technicienId);
    }

    public boolean validerTechnicien(int technicienId) {
        return inTransaction(cnx -> {
            int u = executeUpdate(
                    cnx,
                    "UPDATE utilisateur SET statut_compte = 'APPROUVE' WHERE id = ? AND role = 'TECHNICIEN'",
                    technicienId
            );
            executeUpdate(
                    cnx,
                    "UPDATE technicien SET date_approbation = CURDATE(), motif_refus = NULL WHERE id = ?",
                    technicienId
            );
            return u > 0;
        });
    }

    public boolean refuserTechnicien(int technicienId, StatutCompte nouveauStatut, String motif) {
        return inTransaction(cnx -> {
            int u = executeUpdate(
                    cnx,
                    "UPDATE utilisateur SET statut_compte = ? WHERE id = ? AND role = 'TECHNICIEN'",
                    nouveauStatut,
                    technicienId
            );
            executeUpdate(
                    cnx,
                    "UPDATE technicien SET motif_refus = ? WHERE id = ?",
                    motif,
                    technicienId
            );
            return u > 0;
        });
    }

    public List<UtilisateurAdminVue> rechercherUtilisateurs(String motCle, Role roleOuNull) {
        StringBuilder sql = new StringBuilder(
                "SELECT u.id, u.nom_complet, u.email, u.telephone, u.ville, u.role, u.statut_compte, u.date_inscription, "
                        + "c.nom AS categorie_nom "
                        + "FROM utilisateur u "
                        + "LEFT JOIN technicien t ON t.id = u.id "
                        + "LEFT JOIN categorie c ON c.id = t.categorie_id "
                        + "WHERE 1=1 "
        );
        List<Object> params = new ArrayList<>();
        if (roleOuNull != null) {
            sql.append(" AND u.role = ?");
            params.add(roleOuNull);
        }
        if (motCle != null && !motCle.isBlank()) {
            String like = "%" + motCle.trim() + "%";
            sql.append(" AND (u.nom_complet LIKE ? OR u.email LIKE ? OR CAST(u.id AS CHAR) = ?)");
            params.add(like);
            params.add(like);
            params.add(motCle.trim());
        }
        sql.append(" ORDER BY FIELD(u.role,'ADMIN','TECHNICIEN','CLIENT'), u.date_inscription DESC, u.id DESC");
        return queryList(sql.toString(), ValidationTechnicienDAO::mapperUtilisateurVue, params.toArray());
    }

    public Optional<Role> findRoleUtilisateur(int userId) {
        return queryOne("SELECT role FROM utilisateur WHERE id = ?",
                rs -> getEnum(rs, "role", Role.class), userId);
    }

    public boolean changerStatutUtilisateur(int userId, StatutCompte statut) {
        return executeUpdate("UPDATE utilisateur SET statut_compte = ? WHERE id = ?", statut, userId) > 0;
    }

    public boolean supprimerUtilisateur(int userId) {
        return executeUpdate("DELETE FROM utilisateur WHERE id = ?", userId) > 0;
    }

    private static DossierTechnicien mapperDossier(ResultSet rs) throws SQLException {
        DossierTechnicien d = new DossierTechnicien();
        d.setId(rs.getInt("id"));
        d.setNomComplet(rs.getString("nom_complet"));
        d.setEmail(rs.getString("email"));
        d.setTelephone(rs.getString("telephone"));
        d.setVille(rs.getString("ville"));
        d.setPhoto(rs.getString("photo"));
        d.setStatutCompte(getEnum(rs, "statut_compte", StatutCompte.class));
        d.setDateInscription(getDateTime(rs, "date_inscription"));
        d.setCategorieId(rs.getInt("categorie_id"));
        d.setCategorieNom(rs.getString("categorie_nom"));
        d.setCin(rs.getString("cin"));
        d.setPhotoCin(rs.getString("photo_cin"));
        d.setCv(rs.getString("cv"));
        d.setExperience(rs.getString("experience"));
        d.setMotifRefus(rs.getString("motif_refus"));
        Integer s = getIntegerOrNull(rs, "nombre_soumissions");
        d.setNombreSoumissions(s != null ? s : 1);
        return d;
    }

    private static UtilisateurAdminVue mapperUtilisateurVue(ResultSet rs) throws SQLException {
        UtilisateurAdminVue v = new UtilisateurAdminVue();
        v.setId(rs.getInt("id"));
        v.setNomComplet(rs.getString("nom_complet"));
        v.setEmail(rs.getString("email"));
        v.setTelephone(rs.getString("telephone"));
        v.setVille(rs.getString("ville"));
        v.setRole(getEnum(rs, "role", Role.class));
        v.setStatutCompte(getEnum(rs, "statut_compte", StatutCompte.class));
        v.setCategorieNom(rs.getString("categorie_nom"));
        v.setDateInscription(getDateTime(rs, "date_inscription"));
        return v;
    }
}
