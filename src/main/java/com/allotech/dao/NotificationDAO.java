package com.allotech.dao;

import com.allotech.model.Notification;
import com.allotech.model.TypeNotification;

import java.util.List;

/**
 * Acces MySQL a la table {@code notification} (RF39).
 */
public class NotificationDAO extends BaseDAO {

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

    public Notification insert(Notification notification) {
        int id = executeInsert(
                "INSERT INTO notification (utilisateur_id, type, message, lu, id_reference) VALUES (?, ?, ?, ?, ?)",
                notification.getUtilisateurId(),
                notification.getType(),
                notification.getMessage(),
                notification.isLu(),
                notification.getIdReference());
        notification.setId(id);
        return notification;
    }

    public List<Notification> findByUtilisateur(int utilisateurId) {
        return queryList(
                "SELECT * FROM notification WHERE utilisateur_id = ? ORDER BY date_envoi DESC, id DESC LIMIT 40",
                MAPPER, utilisateurId);
    }

    public List<Notification> findNonLues(int utilisateurId) {
        return queryList(
                "SELECT * FROM notification WHERE utilisateur_id = ? AND lu = FALSE ORDER BY date_envoi DESC, id DESC",
                MAPPER, utilisateurId);
    }

    public long countNonLues(int utilisateurId) {
        return count("SELECT COUNT(*) FROM notification WHERE utilisateur_id = ? AND lu = FALSE", utilisateurId);
    }

    public boolean marquerLue(int notificationId) {
        return executeUpdate("UPDATE notification SET lu = TRUE WHERE id = ?", notificationId) > 0;
    }

    public int marquerToutesLues(int utilisateurId) {
        return executeUpdate("UPDATE notification SET lu = TRUE WHERE utilisateur_id = ? AND lu = FALSE", utilisateurId);
    }
}
