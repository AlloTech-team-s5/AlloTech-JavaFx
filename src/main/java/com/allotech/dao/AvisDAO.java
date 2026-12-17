package com.allotech.dao;

import com.allotech.model.Avis;

import java.util.List;
import java.util.Optional;

/**
 * Acces MySQL a la table {@code avis} (CRUD + calcul du score moyen RG11).
 */
public class AvisDAO extends BaseDAO implements CrudDAO<Avis> {

    private static final String SELECT_ENRICHI =
            "SELECT a.*, uc.nom_complet AS client_nom, ut.nom_complet AS technicien_nom, "
                    + "p.titre AS probleme_titre, d.prix_convenu "
                    + "FROM avis a "
                    + "JOIN utilisateur uc ON a.client_id = uc.id "
                    + "JOIN utilisateur ut ON a.technicien_id = ut.id "
                    + "JOIN demande d ON a.demande_id = d.id "
                    + "JOIN probleme p ON d.probleme_id = p.id ";

    private static final RowMapper<Avis> MAPPER = rs -> {
        Avis a = new Avis();
        a.setId(rs.getInt("id"));
        a.setDemandeId(rs.getInt("demande_id"));
        a.setClientId(rs.getInt("client_id"));
        a.setTechnicienId(rs.getInt("technicien_id"));
        a.setNote(rs.getInt("note"));
        a.setCommentaire(rs.getString("commentaire"));
        a.setDateAvis(getDate(rs, "date_avis"));
        a.setClientNom(rs.getString("client_nom"));
        a.setTechnicienNom(rs.getString("technicien_nom"));
        a.setProblemeTitre(rs.getString("probleme_titre"));
        a.setPrixConvenu(getDoubleOrNull(rs, "prix_convenu"));
        return a;
    };

    public AvisDAO() {
        super("les avis");
    }

    @Override
    public List<Avis> findAll() {
        return queryList(SELECT_ENRICHI + "ORDER BY a.date_avis DESC, a.id DESC", MAPPER);
    }

    @Override
    public Optional<Avis> findById(int id) {
        return queryOne(SELECT_ENRICHI + "WHERE a.id = ?", MAPPER, id);
    }

    public List<Avis> findByTechnicien(int technicienId) {
        return queryList(SELECT_ENRICHI + "WHERE a.technicien_id = ? ORDER BY a.date_avis DESC, a.id DESC",
                MAPPER, technicienId);
    }

    public List<Avis> findByClient(int clientId) {
        return queryList(SELECT_ENRICHI + "WHERE a.client_id = ? ORDER BY a.date_avis DESC, a.id DESC",
                MAPPER, clientId);
    }

    public boolean existsForDemande(int demandeId) {
        return exists("SELECT COUNT(*) FROM avis WHERE demande_id = ?", demandeId);
    }

    public double calculerMoyenneTechnicien(int technicienId) {
        return queryOne(
                "SELECT COALESCE(ROUND(AVG(note), 2), 0.00) FROM avis WHERE technicien_id = ?",
                rs -> rs.getDouble(1),
                technicienId).orElse(0.0);
    }

    public void updateScoreTechnicien(int technicienId, double moyenne) {
        executeUpdate("UPDATE technicien SET score_moyenne = ? WHERE id = ?", moyenne, technicienId);
    }

    @Override
    public Avis insert(Avis a) {
        int id = executeInsert(
                "INSERT INTO avis (demande_id, client_id, technicien_id, note, commentaire) VALUES (?, ?, ?, ?, ?)",
                a.getDemandeId(), a.getClientId(), a.getTechnicienId(), a.getNote(), a.getCommentaire());
        a.setId(id);
        return findById(id).orElse(a);
    }

    @Override
    public boolean update(Avis a) {
        return executeUpdate(
                "UPDATE avis SET note = ?, commentaire = ? WHERE id = ?",
                a.getNote(), a.getCommentaire(), a.getId()) > 0;
    }

    @Override
    public boolean delete(int id) {
        return executeUpdate("DELETE FROM avis WHERE id = ?", id) > 0;
    }
}
