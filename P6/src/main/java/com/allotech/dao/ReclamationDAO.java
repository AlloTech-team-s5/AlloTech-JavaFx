package com.allotech.dao;

import com.allotech.model.Reclamation;
import com.allotech.model.StatutReclamation;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Acces MySQL pour la table {@code reclamation} (RF18, RF19, RF27, RF34, RG12).
 */
public class ReclamationDAO extends BaseDAO implements CrudDAO<Reclamation> {

    private static final String SELECT_BASE =
            "SELECT r.*, uc.nom_complet AS client_nom, ut.nom_complet AS technicien_nom, ua.nom_complet AS admin_nom "
                    + "FROM reclamation r "
                    + "JOIN utilisateur uc ON uc.id = r.client_id "
                    + "JOIN utilisateur ut ON ut.id = r.technicien_id "
                    + "LEFT JOIN utilisateur ua ON ua.id = r.admin_id ";

    private static final RowMapper<Reclamation> MAPPER = ReclamationDAO::mapper;

    public ReclamationDAO() {
        super("les réclamations");
    }

    @Override
    public List<Reclamation> findAll() {
        return queryList(
                SELECT_BASE + "ORDER BY FIELD(r.statut,'EN_ATTENTE','TRAITEE','REJETEE'), r.date_reclamation DESC, r.id DESC",
                MAPPER
        );
    }

    @Override
    public Optional<Reclamation> findById(int id) {
        return queryOne(SELECT_BASE + "WHERE r.id = ?", MAPPER, id);
    }

    public List<Reclamation> findByStatut(StatutReclamation statut) {
        return queryList(SELECT_BASE + "WHERE r.statut = ? ORDER BY r.date_reclamation DESC, r.id DESC", MAPPER, statut);
    }

    public List<Reclamation> findByClientId(int clientId) {
        return queryList(SELECT_BASE + "WHERE r.client_id = ? ORDER BY r.date_reclamation DESC, r.id DESC", MAPPER, clientId);
    }

    public List<Reclamation> findByTechnicienId(int technicienId) {
        return queryList(SELECT_BASE + "WHERE r.technicien_id = ? ORDER BY r.date_reclamation DESC, r.id DESC", MAPPER, technicienId);
    }

    /**
     * Charge les devis convenus et extraits d'echanges entre le client et le technicien
     * comme preuves de traitement pour l'administrateur (Confidentialite / Maquette p.23).
     */
    public List<String> chargerPreuvesChatEtDevis(int clientId, int technicienId) {
        List<String> preuves = new ArrayList<>();

        List<String> devis = queryList(
                """
                SELECT d.id, p.titre, d.statut, d.prix_convenu
                FROM demande d
                JOIN probleme p ON p.id = d.probleme_id
                WHERE p.client_id = ? AND d.technicien_id = ?
                ORDER BY d.date_creation DESC
                LIMIT 5
                """,
                rs -> {
                    Double prix = getDoubleOrNull(rs, "prix_convenu");
                    return "Demande #" + rs.getInt("id") + " (« " + rs.getString("titre") + " ») — Statut : "
                            + rs.getString("statut")
                            + (prix != null ? " — Prix convenu : " + prix + " DH" : " — Pas de prix verrouillé");
                },
                clientId,
                technicienId
        );
        preuves.addAll(devis);

        List<String> messages = queryList(
                """
                SELECT u.nom_complet, m.contenu, DATE_FORMAT(m.date_envoi, '%d/%m %H:%i') AS dt
                FROM message m
                JOIN conversation c ON c.id = m.conversation_id
                JOIN demande d ON d.id = c.demande_id
                JOIN probleme p ON p.id = d.probleme_id
                JOIN utilisateur u ON u.id = m.expediteur_id
                WHERE p.client_id = ? AND d.technicien_id = ?
                ORDER BY m.date_envoi DESC
                LIMIT 10
                """,
                rs -> "[" + rs.getString("dt") + "] " + rs.getString("nom_complet") + " : « " + rs.getString("contenu") + " »",
                clientId,
                technicienId
        );
        preuves.addAll(messages);
        return preuves;
    }

    public boolean traiter(int reclamationId, int adminId, StatutReclamation nouveauStatut, String decision) {
        return executeUpdate(
                "UPDATE reclamation SET admin_id = ?, statut = ?, decision = ?, date_traitement = NOW() WHERE id = ?",
                adminId,
                nouveauStatut,
                decision,
                reclamationId
        ) > 0;
    }

    @Override
    public Reclamation insert(Reclamation rec) {
        LocalDateTime date = rec.getDateReclamation() != null ? rec.getDateReclamation() : LocalDateTime.now();
        StatutReclamation statut = rec.getStatut() != null ? rec.getStatut() : StatutReclamation.EN_ATTENTE;
        int id = executeInsert(
                "INSERT INTO reclamation (client_id, technicien_id, admin_id, motif, description, statut, decision, date_reclamation) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                rec.getClientId(),
                rec.getTechnicienId(),
                rec.getAdminId(),
                rec.getMotif(),
                rec.getDescription(),
                statut,
                rec.getDecision(),
                date
        );
        rec.setId(id);
        rec.setStatut(statut);
        rec.setDateReclamation(date);
        return rec;
    }

    @Override
    public boolean update(Reclamation rec) {
        return executeUpdate(
                "UPDATE reclamation SET admin_id = ?, motif = ?, description = ?, statut = ?, decision = ?, date_traitement = ? WHERE id = ?",
                rec.getAdminId(),
                rec.getMotif(),
                rec.getDescription(),
                rec.getStatut(),
                rec.getDecision(),
                rec.getDateTraitement(),
                rec.getId()
        ) > 0;
    }

    @Override
    public boolean delete(int id) {
        return executeUpdate("DELETE FROM reclamation WHERE id = ?", id) > 0;
    }

    private static Reclamation mapper(ResultSet rs) throws SQLException {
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
        r.setAdminNom(rs.getString("admin_nom"));
        return r;
    }
}
