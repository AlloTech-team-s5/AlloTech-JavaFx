package com.allotech.dao;

import com.allotech.model.Offre;
import com.allotech.model.StatutOffre;

import java.util.Optional;

/**
 * Acces MySQL a la table {@code offre} (RG17).
 */
public class OffreDAO extends BaseDAO {

    private static final RowMapper<Offre> MAPPER = rs -> new Offre(
            rs.getInt("id"),
            rs.getInt("conversation_id"),
            rs.getDouble("montant"),
            getEnum(rs, "statut", StatutOffre.class),
            getDateTime(rs, "date_proposition"),
            getDateTime(rs, "date_reponse")
    );

    public OffreDAO() {
        super("les offres de prix");
    }

    public Optional<Offre> findDerniereByConversation(int conversationId) {
        return queryOne(
                "SELECT * FROM offre WHERE conversation_id = ? ORDER BY id DESC LIMIT 1",
                MAPPER, conversationId);
    }

    public Optional<Offre> findActiveByConversation(int conversationId) {
        return queryOne(
                "SELECT * FROM offre WHERE conversation_id = ? AND statut = 'PROPOSEE' ORDER BY id DESC LIMIT 1",
                MAPPER, conversationId);
    }

    public Offre proposerNouvelleOffre(int conversationId, double montant) {
        int id = inTransaction(cnx -> {
            executeUpdate(cnx,
                    "UPDATE offre SET statut = 'ANNULEE', date_reponse = NOW() "
                            + "WHERE conversation_id = ? AND statut = 'PROPOSEE'",
                    conversationId);
            return executeInsert(cnx,
                    "INSERT INTO offre (conversation_id, montant, statut) VALUES (?, ?, 'PROPOSEE')",
                    conversationId, montant);
        });
        return queryOne("SELECT * FROM offre WHERE id = ?", MAPPER, id).orElseThrow();
    }

    public void accepterOffreEtVerrouillerPrix(int offreId, int demandeId, double montant) {
        inTransaction(cnx -> {
            executeUpdate(cnx, "UPDATE offre SET statut = 'ACCEPTEE', date_reponse = NOW() WHERE id = ?", offreId);
            executeUpdate(cnx, "UPDATE demande SET prix_convenu = ? WHERE id = ?", montant, demandeId);
            return null;
        });
    }

    public boolean refuserOffre(int offreId) {
        return executeUpdate(
                "UPDATE offre SET statut = 'REFUSEE', date_reponse = NOW() WHERE id = ? AND statut = 'PROPOSEE'",
                offreId) > 0;
    }
}
