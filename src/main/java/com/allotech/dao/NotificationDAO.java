package com.allotech.dao;

import com.allotech.model.Notification;
import com.allotech.model.TypeNotification;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Acces MySQL pour la table {@code notification} (exigence RF39).
 */
public class NotificationDAO extends BaseDAO implements CrudDAO<Notification> {

    private static final RowMapper<Notification> MAPPER = rs -> new Notification(
            rs.getInt("id"),
            rs.getInt("utilisateur_id"),
            getEnum(rs, "type", TypeNotification.class),
            rs.getString("message"),
            rs.getBoolean("lu"),
            getDateTime(rs, "date_envoi"),
            getIntegerOrNull(rs, "id_reference")
    );

    public NotificationDAO() {
        super("les notifications");
    }

    @Override
    public List<Notification> findAll() {
        return queryList("SELECT * FROM notification ORDER BY date_envoi DESC, id DESC", MAPPER);
    }

    @Override
    public Optional<Notification> findById(int id) {
        return queryOne("SELECT * FROM notification WHERE id = ?", MAPPER, id);
    }

    public List<Notification> findByUtilisateurId(int utilisateurId) {
        return queryList(
                "SELECT * FROM notification WHERE utilisateur_id = ? ORDER BY lu ASC, date_envoi DESC, id DESC LIMIT 100",
                MAPPER,
                utilisateurId
        );
    }

    public List<Notification> findNonLuesByUtilisateurId(int utilisateurId) {
        return queryList(
                "SELECT * FROM notification WHERE utilisateur_id = ? AND lu = FALSE ORDER BY date_envoi DESC, id DESC",
                MAPPER,
                utilisateurId
        );
    }

    public long countNonLues(int utilisateurId) {
        return count(
                "SELECT COUNT(*) FROM notification WHERE utilisateur_id = ? AND lu = FALSE",
                utilisateurId
        );
    }

    public List<Integer> findAdminIds() {
        return queryList(
                "SELECT id FROM utilisateur WHERE role = 'ADMIN' AND statut_compte = 'APPROUVE'",
                rs -> rs.getInt("id")
        );
    }

    public boolean marquerCommeLue(int id) {
        return executeUpdate("UPDATE notification SET lu = TRUE WHERE id = ?", id) > 0;
    }

    public int marquerToutesCommeLues(int utilisateurId) {
        return executeUpdate(
                "UPDATE notification SET lu = TRUE WHERE utilisateur_id = ? AND lu = FALSE",
                utilisateurId
        );
    }

    @Override
    public Notification insert(Notification notification) {
        LocalDateTime date = notification.getDateEnvoi() != null
                ? notification.getDateEnvoi()
                : LocalDateTime.now();
        int id = executeInsert(
                "INSERT INTO notification (utilisateur_id, type, message, lu, date_envoi, id_reference) VALUES (?, ?, ?, ?, ?, ?)",
                notification.getUtilisateurId(),
                notification.getType(),
                notification.getMessage(),
                notification.isLu(),
                date,
                notification.getIdReference()
        );
        notification.setId(id);
        notification.setDateEnvoi(date);
        return notification;
    }

    @Override
    public boolean update(Notification notification) {
        return executeUpdate(
                "UPDATE notification SET type = ?, message = ?, lu = ?, id_reference = ? WHERE id = ?",
                notification.getType(),
                notification.getMessage(),
                notification.isLu(),
                notification.getIdReference(),
                notification.getId()
        ) > 0;
    }

    @Override
    public boolean delete(int id) {
        return executeUpdate("DELETE FROM notification WHERE id = ?", id) > 0;
    }
}
