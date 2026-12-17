package com.allotech.dao;

import com.allotech.model.InvitationDemande;
import com.allotech.model.StatutCompte;
import com.allotech.model.StatutDemande;
import com.allotech.model.TechnicienProfilInfo;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Acces MySQL pour le profil professionnel et les invitations du technicien (module P4).
 */
public class TechnicienDAO extends BaseDAO {

    private static final RowMapper<InvitationDemande> INVITATION_MAPPER = rs -> {
        InvitationDemande inv = new InvitationDemande();
        inv.setDemandeId(rs.getInt("demande_id"));
        inv.setProblemeId(rs.getInt("probleme_id"));
        inv.setClientId(rs.getInt("client_id"));
        inv.setTechnicienId(rs.getInt("technicien_id"));
        inv.setClientNom(rs.getString("client_nom"));
        inv.setClientVille(rs.getString("client_ville"));
        inv.setTitreProbleme(rs.getString("titre"));
        inv.setDescriptionProbleme(rs.getString("description"));
        inv.setStatut(getEnum(rs, "statut", StatutDemande.class));
        inv.setMotifRefus(rs.getString("motif_refus"));
        inv.setPrixConvenu(rs.getBigDecimal("prix_convenu"));
        inv.setDateCreation(getDateTime(rs, "date_creation"));
        inv.setDateExpiration(getDateTime(rs, "date_expiration"));
        inv.setDateReponse(getDateTime(rs, "date_reponse"));
        return inv;
    };

    public TechnicienDAO() {
        super("les techniciens");
    }

    public Optional<TechnicienProfilInfo> findProfilById(int technicienId) {
        String sql = "SELECT u.id, u.nom_complet, u.email, u.ville, u.photo, u.statut_compte, "
                + "t.categorie_id, c.nom AS categorie_nom, t.cv, t.experience, t.lien_localisation, "
                + "t.score_moyenne, t.date_approbation "
                + "FROM technicien t "
                + "JOIN utilisateur u ON u.id = t.id "
                + "JOIN categorie c ON c.id = t.categorie_id "
                + "WHERE t.id = ? AND u.role = 'TECHNICIEN'";
        return queryOne(sql, TechnicienDAO::mapperProfil, technicienId);
    }

    public boolean updateProfilPro(int technicienId, String nomComplet, String ville,
                                   String experience, String cv, String photo, String lienLocalisation) {
        return inTransaction(cnx -> {
            int majU = executeUpdate(
                    cnx,
                    "UPDATE utilisateur SET nom_complet = ?, ville = ?, photo = ? WHERE id = ? AND role = 'TECHNICIEN'",
                    nomComplet, ville, photo, technicienId
            );
            int majT = executeUpdate(
                    cnx,
                    "UPDATE technicien SET experience = ?, cv = ?, lien_localisation = ? WHERE id = ?",
                    experience, cv, lienLocalisation, technicienId
            );
            return majU > 0 && majT > 0;
        });
    }

    public boolean updateLienLocalisation(int technicienId, String lienLocalisation) {
        return executeUpdate(
                "UPDATE technicien SET lien_localisation = ? WHERE id = ?",
                lienLocalisation,
                technicienId
        ) > 0;
    }

    public List<InvitationDemande> listerInvitations(int technicienId) {
        String sql = "SELECT d.id AS demande_id, d.probleme_id, p.client_id, d.technicien_id, "
                + "u.nom_complet AS client_nom, u.ville AS client_ville, "
                + "p.titre, p.description, d.statut, d.motif_refus, d.prix_convenu, "
                + "d.date_creation, d.date_expiration, d.date_reponse "
                + "FROM demande d "
                + "JOIN probleme p ON p.id = d.probleme_id "
                + "JOIN utilisateur u ON u.id = p.client_id "
                + "WHERE d.technicien_id = ? "
                + "ORDER BY FIELD(d.statut,'EN_ATTENTE','ACCEPTEE','EXPIREE','REFUSEE','ANNULEE'), d.date_creation DESC, d.id DESC";
        return queryList(sql, INVITATION_MAPPER, technicienId);
    }

    public Optional<InvitationDemande> trouverInvitationParId(int demandeId) {
        String sql = "SELECT d.id AS demande_id, d.probleme_id, p.client_id, d.technicien_id, "
                + "u.nom_complet AS client_nom, u.ville AS client_ville, "
                + "p.titre, p.description, d.statut, d.motif_refus, d.prix_convenu, "
                + "d.date_creation, d.date_expiration, d.date_reponse "
                + "FROM demande d "
                + "JOIN probleme p ON p.id = d.probleme_id "
                + "JOIN utilisateur u ON u.id = p.client_id "
                + "WHERE d.id = ?";
        return queryOne(sql, INVITATION_MAPPER, demandeId);
    }

    /**
     * Accepte une invitation EN_ATTENTE et cree automatiquement la conversation (RG10).
     */
    public boolean accepterInvitation(int demandeId, int technicienId) {
        return inTransaction(cnx -> {
            int maj = executeUpdate(
                    cnx,
                    "UPDATE demande SET statut = 'ACCEPTEE', motif_refus = NULL, date_reponse = NOW() "
                            + "WHERE id = ? AND technicien_id = ? AND statut = 'EN_ATTENTE'",
                    demandeId,
                    technicienId
            );
            if (maj == 0) {
                return false;
            }
            if (count(cnx, "SELECT COUNT(*) FROM conversation WHERE demande_id = ?", demandeId) == 0) {
                executeInsert(
                        cnx,
                        "INSERT INTO conversation (demande_id, date_creation) VALUES (?, ?)",
                        demandeId,
                        LocalDateTime.now()
                );
            }
            return true;
        });
    }

    public boolean refuserInvitation(int demandeId, int technicienId, String motif) {
        return executeUpdate(
                "UPDATE demande SET statut = 'REFUSEE', motif_refus = ?, date_reponse = NOW() "
                        + "WHERE id = ? AND technicien_id = ? AND statut = 'EN_ATTENTE'",
                motif,
                demandeId,
                technicienId
        ) == 1;
    }

    public List<InvitationDemande> listerAExpirerAvant(LocalDateTime limite) {
        String sql = "SELECT d.id AS demande_id, d.probleme_id, p.client_id, d.technicien_id, "
                + "u.nom_complet AS client_nom, u.ville AS client_ville, "
                + "p.titre, p.description, d.statut, d.motif_refus, d.prix_convenu, "
                + "d.date_creation, d.date_expiration, d.date_reponse "
                + "FROM demande d "
                + "JOIN probleme p ON p.id = d.probleme_id "
                + "JOIN utilisateur u ON u.id = p.client_id "
                + "WHERE d.statut = 'EN_ATTENTE' AND d.date_expiration <= ?";
        return queryList(sql, INVITATION_MAPPER, limite);
    }

    public int expirerDemandesAvant(LocalDateTime limite) {
        return executeUpdate(
                "UPDATE demande SET statut = 'EXPIREE' WHERE statut = 'EN_ATTENTE' AND date_expiration <= ?",
                limite
        );
    }

    private static TechnicienProfilInfo mapperProfil(ResultSet rs) throws SQLException {
        TechnicienProfilInfo info = new TechnicienProfilInfo();
        info.setId(rs.getInt("id"));
        info.setNomComplet(rs.getString("nom_complet"));
        info.setEmail(rs.getString("email"));
        info.setVille(rs.getString("ville"));
        info.setPhoto(rs.getString("photo"));
        info.setStatutCompte(getEnum(rs, "statut_compte", StatutCompte.class));
        info.setCategorieId(rs.getInt("categorie_id"));
        info.setCategorieNom(rs.getString("categorie_nom"));
        info.setCv(rs.getString("cv"));
        info.setExperience(rs.getString("experience"));
        info.setLienLocalisation(rs.getString("lien_localisation"));
        Double score = getDoubleOrNull(rs, "score_moyenne");
        info.setScoreMoyenne(score != null ? score : 0.0);
        info.setDateApprobation(getDate(rs, "date_approbation"));
        return info;
    }
}
