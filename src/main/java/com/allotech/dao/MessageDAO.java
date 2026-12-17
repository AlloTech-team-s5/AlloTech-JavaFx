package com.allotech.dao;

import com.allotech.model.Message;

import java.util.List;

/**
 * Acces MySQL a la table {@code message}.
 */
public class MessageDAO extends BaseDAO {

    private static final RowMapper<Message> MAPPER = rs -> new Message(
            rs.getInt("id"),
            rs.getInt("conversation_id"),
            rs.getInt("expediteur_id"),
            rs.getString("expediteur_nom"),
            rs.getString("contenu"),
            getDateTime(rs, "date_envoi"),
            rs.getBoolean("lu")
    );

    public MessageDAO() {
        super("les messages");
    }

    public List<Message> findByConversation(int conversationId) {
        return queryList(
                "SELECT m.*, u.nom_complet AS expediteur_nom "
                        + "FROM message m JOIN utilisateur u ON m.expediteur_id = u.id "
                        + "WHERE m.conversation_id = ? ORDER BY m.date_envoi ASC, m.id ASC",
                MAPPER, conversationId);
    }

    public Message insert(Message message) {
        int id = executeInsert(
                "INSERT INTO message (conversation_id, expediteur_id, contenu, lu) VALUES (?, ?, ?, ?)",
                message.getConversationId(), message.getExpediteurId(), message.getContenu(), message.isLu());
        message.setId(id);
        return message;
    }

    public int marquerLus(int conversationId, int lecteurId) {
        return executeUpdate(
                "UPDATE message SET lu = TRUE WHERE conversation_id = ? AND expediteur_id <> ? AND lu = FALSE",
                conversationId, lecteurId);
    }
}
