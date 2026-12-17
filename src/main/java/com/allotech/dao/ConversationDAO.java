package com.allotech.dao;

import com.allotech.model.Conversation;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Acces MySQL pour la table {@code conversation} (RG10).
 */
public class ConversationDAO extends BaseDAO implements CrudDAO<Conversation> {

    private static final RowMapper<Conversation> MAPPER = rs -> new Conversation(
            rs.getInt("id"),
            rs.getInt("demande_id"),
            getDateTime(rs, "date_creation")
    );

    public ConversationDAO() {
        super("les conversations");
    }

    @Override
    public List<Conversation> findAll() {
        return queryList("SELECT * FROM conversation ORDER BY date_creation DESC, id DESC", MAPPER);
    }

    @Override
    public Optional<Conversation> findById(int id) {
        return queryOne("SELECT * FROM conversation WHERE id = ?", MAPPER, id);
    }

    public Optional<Conversation> findByDemandeId(int demandeId) {
        return queryOne("SELECT * FROM conversation WHERE demande_id = ?", MAPPER, demandeId);
    }

    public boolean existsByDemandeId(int demandeId) {
        return exists("SELECT COUNT(*) FROM conversation WHERE demande_id = ?", demandeId);
    }

    public List<Conversation> findByUtilisateurId(int utilisateurId) {
        String sql = """
                SELECT c.id, c.demande_id, c.date_creation,
                       p.client_id, d.technicien_id, p.titre AS titre_probleme, d.prix_convenu,
                       CASE WHEN p.client_id = ? THEN ut.nom_complet ELSE uc.nom_complet END AS nom_correspondant,
                       (SELECT COUNT(*) FROM message m
                        WHERE m.conversation_id = c.id AND m.expediteur_id <> ? AND m.lu = FALSE) AS non_lus
                FROM conversation c
                JOIN demande d ON c.demande_id = d.id
                JOIN probleme p ON d.probleme_id = p.id
                JOIN utilisateur uc ON uc.id = p.client_id
                JOIN utilisateur ut ON ut.id = d.technicien_id
                WHERE p.client_id = ? OR d.technicien_id = ?
                ORDER BY c.date_creation DESC, c.id DESC
                """;
        return queryList(sql, ConversationDAO::mapperEnrichie,
                utilisateurId, utilisateurId, utilisateurId, utilisateurId);
    }

    @Override
    public Conversation insert(Conversation conversation) {
        LocalDateTime date = conversation.getDateCreation() != null
                ? conversation.getDateCreation()
                : LocalDateTime.now();
        int id = executeInsert(
                "INSERT INTO conversation (demande_id, date_creation) VALUES (?, ?)",
                conversation.getDemandeId(),
                date
        );
        conversation.setId(id);
        conversation.setDateCreation(date);
        return conversation;
    }

    @Override
    public boolean update(Conversation conversation) {
        return executeUpdate(
                "UPDATE conversation SET demande_id = ? WHERE id = ?",
                conversation.getDemandeId(),
                conversation.getId()
        ) > 0;
    }

    @Override
    public boolean delete(int id) {
        return executeUpdate("DELETE FROM conversation WHERE id = ?", id) > 0;
    }

    private static Conversation mapperEnrichie(ResultSet rs) throws SQLException {
        Conversation conv = new Conversation(
                rs.getInt("id"),
                rs.getInt("demande_id"),
                getDateTime(rs, "date_creation")
        );
        conv.setClientId(rs.getInt("client_id"));
        conv.setTechnicienId(rs.getInt("technicien_id"));
        conv.setTitreProbleme(rs.getString("titre_probleme"));
        conv.setNomCorrespondant(rs.getString("nom_correspondant"));
        conv.setPrixConvenu(rs.getBigDecimal("prix_convenu"));
        conv.setMessagesNonLus(rs.getLong("non_lus"));
        return conv;
    }
}
