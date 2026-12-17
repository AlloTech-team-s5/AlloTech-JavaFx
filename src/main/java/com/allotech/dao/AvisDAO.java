package com.allotech.dao;

import com.allotech.model.Avis;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Acces MySQL pour la table {@code avis} (RF17, RF19, RF27, RF40, RG11).
 */
public class AvisDAO extends BaseDAO implements CrudDAO<Avis> {

    public record DemandeAccepteePourAvis(int demandeId, int technicienId, String technicienNom,
                                          String titreProbleme, boolean dejaEvalue) {
    }

    private static final RowMapper<Avis> MAPPER = rs -> new Avis(
            rs.getInt("id"),
            rs.getInt("demande_id"),
            rs.getInt("client_id"),
            rs.getInt("technicien_id"),
            rs.getInt("note"),
            rs.getString("commentaire"),
            getDate(rs, "date_avis")
    );

    public AvisDAO() {
        super("les avis");
    }

    @Override
    public List<Avis> findAll() {
        return queryList("SELECT * FROM avis ORDER BY date_avis DESC, id DESC", MAPPER);
    }

    @Override
    public Optional<Avis> findById(int id) {
        return queryOne("SELECT * FROM avis WHERE id = ?", MAPPER, id);
    }

    public Optional<Avis> findByDemandeId(int demandeId) {
        return queryOne("SELECT * FROM avis WHERE demande_id = ?", MAPPER, demandeId);
    }

    public boolean existsByDemandeId(int demandeId) {
        return exists("SELECT COUNT(*) FROM avis WHERE demande_id = ?", demandeId);
    }

    public List<Avis> findByTechnicienId(int technicienId) {
        String sql = """
                SELECT a.*, uc.nom_complet AS client_nom, ut.nom_complet AS technicien_nom, p.titre AS titre_probleme
                FROM avis a
                JOIN utilisateur uc ON uc.id = a.client_id
                JOIN utilisateur ut ON ut.id = a.technicien_id
                JOIN demande d ON d.id = a.demande_id
                JOIN probleme p ON p.id = d.probleme_id
                WHERE a.technicien_id = ?
                ORDER BY a.date_avis DESC, a.id DESC
                """;
        return queryList(sql, AvisDAO::mapperEnrichi, technicienId);
    }

    public List<Avis> findByClientId(int clientId) {
        String sql = """
                SELECT a.*, uc.nom_complet AS client_nom, ut.nom_complet AS technicien_nom, p.titre AS titre_probleme
                FROM avis a
                JOIN utilisateur uc ON uc.id = a.client_id
                JOIN utilisateur ut ON ut.id = a.technicien_id
                JOIN demande d ON d.id = a.demande_id
                JOIN probleme p ON p.id = d.probleme_id
                WHERE a.client_id = ?
                ORDER BY a.date_avis DESC, a.id DESC
                """;
        return queryList(sql, AvisDAO::mapperEnrichi, clientId);
    }

    public List<DemandeAccepteePourAvis> findDemandesAccepteesClient(int clientId) {
        String sql = """
                SELECT d.id AS demande_id, d.technicien_id, ut.nom_complet AS technicien_nom, p.titre,
                       EXISTS (SELECT 1 FROM avis a WHERE a.demande_id = d.id) AS deja_evalue
                FROM demande d
                JOIN probleme p ON p.id = d.probleme_id
                JOIN utilisateur ut ON ut.id = d.technicien_id
                WHERE p.client_id = ? AND d.statut = 'ACCEPTEE'
                ORDER BY d.date_creation DESC, d.id DESC
                """;
        return queryList(sql, rs -> new DemandeAccepteePourAvis(
                rs.getInt("demande_id"),
                rs.getInt("technicien_id"),
                rs.getString("technicien_nom"),
                rs.getString("titre"),
                rs.getBoolean("deja_evalue")
        ), clientId);
    }

    public double calculerMoyenneTechnicien(int technicienId) {
        return queryOne(
                "SELECT COALESCE(AVG(note), 0.0) FROM avis WHERE technicien_id = ?",
                rs -> rs.getDouble(1),
                technicienId
        ).orElse(0.0);
    }

    @Override
    public Avis insert(Avis avis) {
        LocalDate date = avis.getDateAvis() != null ? avis.getDateAvis() : LocalDate.now();
        int id = executeInsert(
                "INSERT INTO avis (demande_id, client_id, technicien_id, note, commentaire, date_avis) VALUES (?, ?, ?, ?, ?, ?)",
                avis.getDemandeId(),
                avis.getClientId(),
                avis.getTechnicienId(),
                avis.getNote(),
                avis.getCommentaire(),
                date
        );
        avis.setId(id);
        avis.setDateAvis(date);
        return avis;
    }

    @Override
    public boolean update(Avis avis) {
        return executeUpdate(
                "UPDATE avis SET note = ?, commentaire = ? WHERE id = ?",
                avis.getNote(),
                avis.getCommentaire(),
                avis.getId()
        ) > 0;
    }

    @Override
    public boolean delete(int id) {
        return executeUpdate("DELETE FROM avis WHERE id = ?", id) > 0;
    }

    private static Avis mapperEnrichi(ResultSet rs) throws SQLException {
        Avis a = new Avis(
                rs.getInt("id"),
                rs.getInt("demande_id"),
                rs.getInt("client_id"),
                rs.getInt("technicien_id"),
                rs.getInt("note"),
                rs.getString("commentaire"),
                getDate(rs, "date_avis")
        );
        a.setClientNom(rs.getString("client_nom"));
        a.setTechnicienNom(rs.getString("technicien_nom"));
        a.setTitreProbleme(rs.getString("titre_probleme"));
        return a;
    }
}
