package com.allotech.dao;

import com.allotech.model.Message;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Acces MySQL pour la table {@code message}.
 */
public class MessageDAO extends BaseDAO implements CrudDAO<Message> {

    private static final RowMapper<Message> MAPPER = rs -> new Message(
            rs.getInt("id"),
            rs.getInt("conversation_id"),
            rs.getInt("expediteur_id"),
            rs.getString("contenu"),
            getDateTime(rs, "date_envoi"),
            rs.getBoolean("lu")
    );

    public MessageDAO() {
        super("les messages");
    }

    @Override
    public List<Message> findAll() {
        return queryList("SELECT * FROM message ORDER BY date_envoi ASC, id ASC", MAPPER);
    }

    @Override
    public Optional<Message> findById(int id) {
        return queryOne("SELECT * FROM message WHERE id = ?", MAPPER, id);
    }

    public List<Message> findByConversationId(int conversationId) {
        String sql = """
                SELECT m.*, u.nom_complet AS expediteur_nom
                FROM message m
                LEFT JOIN utilisateur u ON u.id = m.expediteur_id
                WHERE m.conversation_id = ?
                ORDER BY m.date_envoi ASC, m.id ASC
                """;
        return queryList(sql, MessageDAO::mapperAvecAuteur, conversationId);
    }

    public int marquerCommeLus(int conversationId, int lecteurId) {
        return executeUpdate(
                "UPDATE message SET lu = TRUE WHERE conversation_id = ? AND expediteur_id <> ? AND lu = FALSE",
                conversationId,
                lecteurId
        );
    }

    public long countNonLus(int conversationId, int lecteurId) {
        return count(
                "SELECT COUNT(*) FROM message WHERE conversation_id = ? AND expediteur_id <> ? AND lu = FALSE",
                conversationId,
                lecteurId
        );
    }

    @Override
    public Message insert(Message message) {
        LocalDateTime date = message.getDateEnvoi() != null
                ? message.getDateEnvoi()
                : LocalDateTime.now();
        int id = executeInsert(
                "INSERT INTO message (conversation_id, expediteur_id, contenu, date_envoi, lu) VALUES (?, ?, ?, ?, ?)",
                message.getConversationId(),
                message.getExpediteurId(),
                message.getContenu(),
                date,
                message.isLu()
        );
        message.setId(id);
        message.setDateEnvoi(date);
        return message;
    }

    @Override
    public boolean update(Message message) {
        return executeUpdate(
                "UPDATE message SET contenu = ?, lu = ? WHERE id = ?",
                message.getContenu(),
                message.isLu(),
                message.getId()
        ) > 0;
    }

    @Override
    public boolean delete(int id) {
        return executeUpdate("DELETE FROM message WHERE id = ?", id) > 0;
    }

    private static Message mapperAvecAuteur(ResultSet rs) throws SQLException {
        Message m = new Message(
                rs.getInt("id"),
                rs.getInt("conversation_id"),
                rs.getInt("expediteur_id"),
                rs.getString("contenu"),
                getDateTime(rs, "date_envoi"),
                rs.getBoolean("lu")
        );
        m.setExpediteurNom(rs.getString("expediteur_nom"));
        return m;
    }
}
