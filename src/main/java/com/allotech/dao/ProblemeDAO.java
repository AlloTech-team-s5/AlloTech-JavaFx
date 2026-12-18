package com.allotech.dao;

import com.allotech.model.Probleme;

import java.util.List;
import java.util.Optional;

/**
 * Acces MySQL a la table {@code probleme}.
 */
public class ProblemeDAO extends BaseDAO {

    private static final RowMapper<Probleme> MAPPER = rs -> new Probleme(
            rs.getInt("id"),
            rs.getInt("client_id"),
            rs.getString("titre"),
            rs.getString("description"),
            getDateTime(rs, "date_creation")
    );

    public ProblemeDAO() {
        super("les problèmes");
    }

    public Optional<Probleme> findById(int id) {
        return queryOne("SELECT * FROM probleme WHERE id = ?", MAPPER, id);
    }

    public Optional<Probleme> findByClientAndTitreToday(int clientId, String titre) {
        return queryOne(
                "SELECT * FROM probleme WHERE client_id = ? AND LOWER(TRIM(titre)) = LOWER(TRIM(?)) "
                        + "AND DATE(date_creation) = CURDATE() ORDER BY id DESC LIMIT 1",
                MAPPER, clientId, titre);
    }

    public List<Probleme> findByClient(int clientId) {
        return queryList("SELECT * FROM probleme WHERE client_id = ? ORDER BY date_creation DESC, id DESC",
                MAPPER, clientId);
    }

    public Probleme insert(Probleme p) {
        int id = executeInsert(
                "INSERT INTO probleme (client_id, titre, description) VALUES (?, ?, ?)",
                p.getClientId(), p.getTitre(), p.getDescription());
        p.setId(id);
        return p;
    }

    public boolean delete(int id) {
        return executeUpdate("DELETE FROM probleme WHERE id = ?", id) > 0;
    }
}
