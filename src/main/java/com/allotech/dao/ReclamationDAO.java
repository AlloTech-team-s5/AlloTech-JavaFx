package com.allotech.dao;

import com.allotech.model.Reclamation;
import com.allotech.model.StatutReclamation;

import java.util.List;
import java.util.Optional;

/**
 * Acces MySQL a la table {@code reclamation} (RG12).
 */
public class ReclamationDAO extends BaseDAO {

    private static final String SELECT_ENRICHI =
            "SELECT r.*, uc.nom_complet AS client_nom, ut.nom_complet AS technicien_nom "
                    + "FROM reclamation r "
                    + "JOIN utilisateur uc ON r.client_id = uc.id "
                    + "JOIN utilisateur ut ON r.technicien_id = ut.id ";

    private static final RowMapper<Reclamation> MAPPER = rs -> {
        Reclamation r = new Reclamation();
        r.setId(rs.getInt("id"));
        r.setClientId(rs.getInt("client_id"));
        r.setTechnicienId(rs.getInt("technicien_id"));
        r.setAdminId(getIntegerOrNull(rs, "admin_id"));
        r.setMotif(rs.getString("motif"));
        r.setDescription(rs.getString("description"));
        r.setStatut(getEnum(rs, "statut", StatutReclamation.class));
        r.setDecision(rs.getString("decision"));
        r.setDateReclamation(getDateTime(rs, "date_reclamation"));
        r.setDateTraitement(getDateTime(rs, "date_traitement"));
        r.setClientNom(rs.getString("client_nom"));
        r.setTechnicienNom(rs.getString("technicien_nom"));
        return r;
    };

    public ReclamationDAO() {
        super("les réclamations");
    }

    public List<Reclamation> findAll() {
        return queryList(SELECT_ENRICHI + "ORDER BY FIELD(r.statut,'EN_ATTENTE','TRAITEE','REJETEE'), r.date_reclamation DESC", MAPPER);
    }

    public List<Reclamation> findEnAttente() {
        return queryList(SELECT_ENRICHI + "WHERE r.statut = 'EN_ATTENTE' ORDER BY r.date_reclamation DESC", MAPPER);
    }

    public Optional<Reclamation> findById(int id) {
        return queryOne(SELECT_ENRICHI + "WHERE r.id = ?", MAPPER, id);
    }

    public long countEnAttente() {
        return count("SELECT COUNT(*) FROM reclamation WHERE statut = 'EN_ATTENTE'");
    }

    public Reclamation insert(Reclamation r) {
        int id = executeInsert(
                "INSERT INTO reclamation (client_id, technicien_id, motif, description, statut) VALUES (?, ?, ?, ?, 'EN_ATTENTE')",
                r.getClientId(), r.getTechnicienId(), r.getMotif(), r.getDescription());
        return findById(id).orElse(r);
    }

    public boolean traiter(int reclamationId, int adminId, StatutReclamation statut, String decision) {
        return executeUpdate(
                "UPDATE reclamation SET admin_id = ?, statut = ?, decision = ?, date_traitement = NOW() WHERE id = ?",
                adminId, statut, decision, reclamationId) > 0;
    }

    public boolean delete(int id) {
        return executeUpdate("DELETE FROM reclamation WHERE id = ?", id) > 0;
    }
}
