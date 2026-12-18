package com.allotech.dao;

import com.allotech.model.Conversation;

import java.util.Optional;

/**
 * Acces MySQL a la table {@code conversation}.
 */
public class ConversationDAO extends BaseDAO {

    private static final RowMapper<Conversation> MAPPER = rs -> new Conversation(
            rs.getInt("id"),
            rs.getInt("demande_id"),
            getDateTime(rs, "date_creation")
    );

    public ConversationDAO() {
        super("les conversations");
    }

    public Optional<Conversation> findById(int id) {
        return queryOne("SELECT * FROM conversation WHERE id = ?", MAPPER, id);
    }

    public Optional<Conversation> findByDemande(int demandeId) {
        return queryOne("SELECT * FROM conversation WHERE demande_id = ?", MAPPER, demandeId);
    }

    public Conversation insert(int demandeId) {
        int id = executeInsert("INSERT INTO conversation (demande_id) VALUES (?)", demandeId);
        return new Conversation(id, demandeId, null);
    }
}
