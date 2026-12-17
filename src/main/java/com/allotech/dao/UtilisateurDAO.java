package com.allotech.dao;

import com.allotech.model.Administrateur;
import com.allotech.model.Client;
import com.allotech.model.Role;
import com.allotech.model.StatutCompte;
import com.allotech.model.Technicien;
import com.allotech.model.Utilisateur;

import java.util.List;
import java.util.Optional;

/**
 * Acces MySQL pour les utilisateurs, clients, techniciens et administrateurs.
 */
public class UtilisateurDAO extends BaseDAO {

    private static final RowMapper<Utilisateur> USER_MAPPER = rs -> new Utilisateur(
            rs.getInt("id"),
            rs.getString("nom_complet"),
            rs.getString("email"),
            rs.getString("mot_de_passe"),
            rs.getString("telephone"),
            rs.getString("ville"),
            rs.getString("photo"),
            getEnum(rs, "role", Role.class),
            getEnum(rs, "statut_compte", StatutCompte.class),
            getDateTime(rs, "date_inscription")
    );

    private static final RowMapper<Client> CLIENT_MAPPER = rs -> new Client(
            rs.getInt("id"),
            rs.getString("nom_complet"),
            rs.getString("email"),
            rs.getString("mot_de_passe"),
            rs.getString("telephone"),
            rs.getString("ville"),
            rs.getString("photo"),
            getEnum(rs, "statut_compte", StatutCompte.class),
            getDateTime(rs, "date_inscription"),
            rs.getString("adresse")
    );

    private static final RowMapper<Technicien> TECHNICIEN_MAPPER = rs -> new Technicien(
            rs.getInt("id"),
            rs.getString("nom_complet"),
            rs.getString("email"),
            rs.getString("mot_de_passe"),
            rs.getString("telephone"),
            rs.getString("ville"),
            rs.getString("photo"),
            getEnum(rs, "statut_compte", StatutCompte.class),
            getDateTime(rs, "date_inscription"),
            rs.getInt("categorie_id"),
            rs.getString("categorie_nom"),
            rs.getString("cin"),
            rs.getString("photo_cin"),
            rs.getString("cv"),
            rs.getString("experience"),
            rs.getString("lien_localisation"),
            rs.getDouble("score_moyenne"),
            rs.getString("motif_refus"),
            rs.getInt("nombre_soumissions"),
            getDate(rs, "date_approbation")
    );

    public UtilisateurDAO() {
        super("les utilisateurs");
    }

    // ------------------------------------------------------------------ LECTURE

    public Optional<Utilisateur> findById(int id) {
        return queryOne("SELECT * FROM utilisateur WHERE id = ?", USER_MAPPER, id);
    }

    public Optional<Utilisateur> findByEmail(String email) {
        return queryOne("SELECT * FROM utilisateur WHERE LOWER(email) = LOWER(?)", USER_MAPPER, email);
    }

    public Optional<Client> findClientById(int id) {
        return queryOne(
                "SELECT u.*, c.adresse FROM utilisateur u JOIN client c ON u.id = c.id WHERE u.id = ?",
                CLIENT_MAPPER, id);
    }

    public Optional<Technicien> findTechnicienCompletById(int id) {
        return queryOne(
                "SELECT u.*, t.categorie_id, cat.nom AS categorie_nom, t.cin, t.photo_cin, t.cv, "
                        + "t.experience, t.lien_localisation, t.score_moyenne, t.motif_refus, "
                        + "t.nombre_soumissions, t.date_approbation "
                        + "FROM utilisateur u "
                        + "JOIN technicien t ON u.id = t.id "
                        + "JOIN categorie cat ON t.categorie_id = cat.id "
                        + "WHERE u.id = ?",
                TECHNICIEN_MAPPER, id);
    }

    public Optional<Administrateur> findAdminById(int id) {
        return queryOne("SELECT * FROM utilisateur WHERE id = ? AND role = 'ADMIN'",
                rs -> new Administrateur(
                        rs.getInt("id"),
                        rs.getString("nom_complet"),
                        rs.getString("email"),
                        rs.getString("mot_de_passe"),
                        rs.getString("telephone"),
                        rs.getString("ville"),
                        rs.getString("photo"),
                        getEnum(rs, "statut_compte", StatutCompte.class),
                        getDateTime(rs, "date_inscription")
                ), id);
    }

    public boolean existsByEmail(String email) {
        return exists("SELECT COUNT(*) FROM utilisateur WHERE LOWER(email) = LOWER(?)", email);
    }

    public boolean existsByCin(String cin) {
        return exists("SELECT COUNT(*) FROM technicien WHERE UPPER(cin) = UPPER(?)", cin);
    }

    public boolean isEmailOuCinRefuseDefinitif(String email, String cin) {
        if (exists("SELECT COUNT(*) FROM utilisateur WHERE LOWER(email) = LOWER(?) AND statut_compte = 'REFUSE_DEFINITIF'",
                email)) {
            return true;
        }
        if (cin != null && !cin.trim().isEmpty()) {
            return exists(
                    "SELECT COUNT(*) FROM utilisateur u JOIN technicien t ON u.id = t.id "
                            + "WHERE UPPER(t.cin) = UPPER(?) AND u.statut_compte = 'REFUSE_DEFINITIF'",
                    cin.trim());
        }
        return false;
    }

    public List<Utilisateur> findAll() {
        return queryList("SELECT * FROM utilisateur ORDER BY date_inscription DESC, id DESC", USER_MAPPER);
    }

    public List<Utilisateur> searchUtilisateurs(String motCle, Role roleFiltre) {
        String pattern = "%" + (motCle == null ? "" : motCle.trim()) + "%";
        if (roleFiltre != null) {
            return queryList(
                    "SELECT * FROM utilisateur WHERE role = ? "
                            + "AND (nom_complet LIKE ? OR email LIKE ? OR CAST(id AS CHAR) LIKE ?) "
                            + "ORDER BY date_inscription DESC, id DESC",
                    USER_MAPPER, roleFiltre, pattern, pattern, pattern);
        }
        return queryList(
                "SELECT * FROM utilisateur WHERE role <> 'ADMIN' "
                        + "AND (nom_complet LIKE ? OR email LIKE ? OR CAST(id AS CHAR) LIKE ?) "
                        + "ORDER BY date_inscription DESC, id DESC",
                USER_MAPPER, pattern, pattern, pattern);
    }

    public long countAllNonAdmin() {
        return count("SELECT COUNT(*) FROM utilisateur WHERE role <> 'ADMIN'");
    }

    public long countByRole(Role role) {
        return count("SELECT COUNT(*) FROM utilisateur WHERE role = ?", role);
    }

    public long countTechniciensApprouves() {
        return count("SELECT COUNT(*) FROM utilisateur WHERE role = 'TECHNICIEN' AND statut_compte = 'APPROUVE'");
    }

    // ------------------------------------------------------------------ INSCRIPTIONS

    public Client inscrireClientTransaction(Client client) {
        int id = inTransaction(cnx -> {
            int userId = executeInsert(cnx,
                    "INSERT INTO utilisateur (nom_complet, email, mot_de_passe, telephone, ville, photo, role, statut_compte) "
                            + "VALUES (?, ?, ?, ?, ?, ?, 'CLIENT', 'APPROUVE')",
                    client.getNomComplet(), client.getEmail(), client.getMotDePasse(),
                    client.getTelephone(), client.getVille(), client.getPhoto());
            executeUpdate(cnx, "INSERT INTO client (id, adresse) VALUES (?, ?)", userId, client.getAdresse());
            return userId;
        });
        client.setId(id);
        client.setStatutCompte(StatutCompte.APPROUVE);
        return client;
    }

    public Technicien inscrireTechnicienTransaction(Technicien tech) {
        int id = inTransaction(cnx -> {
            int userId = executeInsert(cnx,
                    "INSERT INTO utilisateur (nom_complet, email, mot_de_passe, telephone, ville, photo, role, statut_compte) "
                            + "VALUES (?, ?, ?, ?, ?, ?, 'TECHNICIEN', 'EN_ATTENTE')",
                    tech.getNomComplet(), tech.getEmail(), tech.getMotDePasse(),
                    tech.getTelephone(), tech.getVille(), tech.getPhoto());
            executeUpdate(cnx,
                    "INSERT INTO technicien (id, categorie_id, cin, photo_cin, cv, experience, lien_localisation, "
                            + "score_moyenne, motif_refus, nombre_soumissions, date_approbation) "
                            + "VALUES (?, ?, ?, ?, ?, ?, ?, 0.00, NULL, 1, NULL)",
                    userId, tech.getCategorieId(), tech.getCin(), tech.getPhotoCin(),
                    tech.getCv(), tech.getExperience(), tech.getLienLocalisation());
            return userId;
        });
        tech.setId(id);
        tech.setStatutCompte(StatutCompte.EN_ATTENTE);
        tech.setNombreSoumissions(1);
        return tech;
    }

    public boolean renvoyerDossierTechnicien(int technicienId, String nouveauCv, String nouvellePhoto, String nouvelleCin) {
        return inTransaction(cnx -> {
            if (nouvellePhoto != null && !nouvellePhoto.isEmpty()) {
                executeUpdate(cnx, "UPDATE utilisateur SET photo = ?, statut_compte = 'EN_ATTENTE' WHERE id = ?",
                        nouvellePhoto, technicienId);
            } else {
                executeUpdate(cnx, "UPDATE utilisateur SET statut_compte = 'EN_ATTENTE' WHERE id = ?", technicienId);
            }
            int updated = executeUpdate(cnx,
                    "UPDATE technicien SET "
                            + "cv = COALESCE(?, cv), "
                            + "photo_cin = COALESCE(?, photo_cin), "
                            + "motif_refus = NULL, "
                            + "nombre_soumissions = nombre_soumissions + 1 "
                            + "WHERE id = ?",
                    nouveauCv, nouvelleCin, technicienId);
            return updated > 0;
        });
    }

    // ------------------------------------------------------------------ MISES A JOUR

    public boolean updateProfilClient(int id, String nomComplet, String telephone, String ville, String adresse, String photo) {
        return inTransaction(cnx -> {
            int u = executeUpdate(cnx,
                    "UPDATE utilisateur SET nom_complet = ?, telephone = ?, ville = ?, photo = ? WHERE id = ?",
                    nomComplet, telephone, ville, photo, id);
            executeUpdate(cnx, "UPDATE client SET adresse = ? WHERE id = ?", adresse, id);
            return u > 0;
        });
    }

    public boolean updateProfilBase(int id, String nomComplet, String telephone, String ville, String photo) {
        return executeUpdate(
                "UPDATE utilisateur SET nom_complet = ?, telephone = ?, ville = ?, photo = ? WHERE id = ?",
                nomComplet, telephone, ville, photo, id) > 0;
    }

    public boolean updateMotDePasse(int id, String nouveauHash) {
        return executeUpdate("UPDATE utilisateur SET mot_de_passe = ? WHERE id = ?", nouveauHash, id) > 0;
    }

    public boolean updateStatut(int id, StatutCompte nouveauStatut) {
        return executeUpdate("UPDATE utilisateur SET statut_compte = ? WHERE id = ?", nouveauStatut, id) > 0;
    }

    public boolean delete(int id) {
        return executeUpdate("DELETE FROM utilisateur WHERE id = ?", id) > 0;
    }
}
