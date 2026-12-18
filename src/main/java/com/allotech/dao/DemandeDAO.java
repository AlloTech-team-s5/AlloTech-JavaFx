package com.allotech.dao;

import com.allotech.model.Demande;
import com.allotech.model.StatutDemande;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Acces MySQL a la table {@code demande} (jointures client, technicien, probleme, conversation).
 */
public class DemandeDAO extends BaseDAO {

    private static final String SELECT_ENRICHI =
            "SELECT d.*, p.client_id, p.titre AS probleme_titre, p.description AS probleme_description, "
                    + "uc.nom_complet AS client_nom, uc.photo AS client_photo, "
                    + "ut.nom_complet AS technicien_nom, ut.photo AS technicien_photo, "
                    + "cat.nom AS categorie_nom, conv.id AS conversation_id "
                    + "FROM demande d "
                    + "JOIN probleme p ON d.probleme_id = p.id "
                    + "JOIN utilisateur uc ON p.client_id = uc.id "
                    + "JOIN technicien t ON d.technicien_id = t.id "
                    + "JOIN utilisateur ut ON t.id = ut.id "
                    + "JOIN categorie cat ON t.categorie_id = cat.id "
                    + "LEFT JOIN conversation conv ON conv.demande_id = d.id ";

    private static final RowMapper<Demande> MAPPER = rs -> {
        Demande d = new Demande();
        d.setId(rs.getInt("id"));
        d.setProblemeId(rs.getInt("probleme_id"));
        d.setTechnicienId(rs.getInt("technicien_id"));
        d.setDateCreation(getDateTime(rs, "date_creation"));
        d.setDateExpiration(getDateTime(rs, "date_expiration"));
        d.setDateReponse(getDateTime(rs, "date_reponse"));
        d.setStatut(getEnum(rs, "statut", StatutDemande.class));
        d.setMotifRefus(rs.getString("motif_refus"));
        d.setPrixConvenu(getDoubleOrNull(rs, "prix_convenu"));
        d.setClientId(rs.getInt("client_id"));
        d.setClientNom(rs.getString("client_nom"));
        d.setClientPhoto(rs.getString("client_photo"));
        d.setTechnicienNom(rs.getString("technicien_nom"));
        d.setTechnicienPhoto(rs.getString("technicien_photo"));
        d.setCategorieNom(rs.getString("categorie_nom"));
        d.setProblemeTitre(rs.getString("probleme_titre"));
        d.setProblemeDescription(rs.getString("probleme_description"));
        d.setConversationId(getIntegerOrNull(rs, "conversation_id"));
        return d;
    };

    public DemandeDAO() {
        super("les demandes");
    }

    public Optional<Demande> findById(int id) {
        return queryOne(SELECT_ENRICHI + "WHERE d.id = ?", MAPPER, id);
    }

    public List<Demande> findByClient(int clientId) {
        return queryList(SELECT_ENRICHI + "WHERE p.client_id = ? ORDER BY d.date_creation DESC, d.id DESC",
                MAPPER, clientId);
    }

    public List<Demande> findByClientAccepteesSansAvis(int clientId) {
        return queryList(
                SELECT_ENRICHI + "WHERE p.client_id = ? AND d.statut = 'ACCEPTEE' "
                        + "AND NOT EXISTS (SELECT 1 FROM avis a WHERE a.demande_id = d.id) "
                        + "ORDER BY d.date_creation DESC",
                MAPPER, clientId);
    }

    public List<Demande> findByClientAcceptees(int clientId) {
        return queryList(
                SELECT_ENRICHI + "WHERE p.client_id = ? AND d.statut = 'ACCEPTEE' ORDER BY d.date_creation DESC",
                MAPPER, clientId);
    }

    public List<Demande> findByTechnicien(int technicienId) {
        return queryList(SELECT_ENRICHI + "WHERE d.technicien_id = ? ORDER BY d.date_creation DESC, d.id DESC",
                MAPPER, technicienId);
    }

    public List<Demande> findEnAttenteExpirees() {
        return queryList(
                SELECT_ENRICHI + "WHERE d.statut = 'EN_ATTENTE' AND d.date_expiration <= NOW()",
                MAPPER);
    }

    public boolean existsByProblemeAndTechnicien(int problemeId, int technicienId) {
        return exists(
                "SELECT COUNT(*) FROM demande WHERE probleme_id = ? AND technicien_id = ?",
                problemeId, technicienId);
    }

    public long countDemandesAujourdHuiPourProbleme(int problemeId) {
        return count(
                "SELECT COUNT(*) FROM demande WHERE probleme_id = ? AND DATE(date_creation) = CURDATE()",
                problemeId);
    }

    public long countDemandesAujourdHuiPourClientEtTitre(int clientId, String titre) {
        return count(
                "SELECT COUNT(*) FROM demande d JOIN probleme p ON d.probleme_id = p.id "
                        + "WHERE p.client_id = ? AND LOWER(TRIM(p.titre)) = LOWER(TRIM(?)) "
                        + "AND DATE(d.date_creation) = CURDATE()",
                clientId, titre);
    }

    public long countDemandesParPeriode(int jours) {
        return count(
                "SELECT COUNT(*) FROM demande WHERE date_creation >= DATE_SUB(NOW(), INTERVAL ? DAY)",
                Math.max(1, jours));
    }

    public long countDemandesAujourdhui() {
        return count("SELECT COUNT(*) FROM demande WHERE DATE(date_creation) = CURDATE()");
    }

    public Demande insert(Demande d) {
        int id = executeInsert(
                "INSERT INTO demande (probleme_id, technicien_id, date_expiration, statut) VALUES (?, ?, ?, ?)",
                d.getProblemeId(), d.getTechnicienId(), d.getDateExpiration(), d.getStatut());
        d.setId(id);
        return d;
    }

    public boolean updateStatut(int demandeId, StatutDemande statut, String motifRefus, LocalDateTime dateReponse) {
        return executeUpdate(
                "UPDATE demande SET statut = ?, motif_refus = ?, date_reponse = ? WHERE id = ?",
                statut, motifRefus, dateReponse, demandeId) > 0;
    }

    public boolean annulerSiEnAttente(int demandeId) {
        return executeUpdate(
                "UPDATE demande SET statut = 'ANNULEE', date_reponse = NOW() WHERE id = ? AND statut = 'EN_ATTENTE'",
                demandeId) > 0;
    }

    public int expirerToutesEnRetard() {
        return executeUpdate(
                "UPDATE demande SET statut = 'EXPIREE' WHERE statut = 'EN_ATTENTE' AND date_expiration <= NOW()");
    }

    public boolean delete(int id) {
        return executeUpdate("DELETE FROM demande WHERE id = ?", id) > 0;
    }
}
