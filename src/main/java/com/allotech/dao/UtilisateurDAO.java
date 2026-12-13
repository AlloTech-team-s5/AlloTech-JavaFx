package com.allotech.dao;

import com.allotech.model.Administrateur;
import com.allotech.model.Client;
import com.allotech.model.Role;
import com.allotech.model.StatutCompte;
import com.allotech.model.Technicien;
import com.allotech.model.Utilisateur;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

/**
 * Acces MySQL pour les tables {@code utilisateur}, {@code client} et {@code technicien}.
 */
public class UtilisateurDAO extends BaseDAO {

    private static final String SELECT_BASE =
            "SELECT u.id, u.nom_complet, u.email, u.mot_de_passe, u.telephone, u.ville, u.photo, "
                    + "u.role, u.statut_compte, u.date_inscription, "
                    + "c.adresse, "
                    + "t.categorie_id, t.cin, t.photo_cin, t.cv, t.experience, t.lien_localisation, "
                    + "t.score_moyenne, t.motif_refus, t.nombre_soumissions, t.date_approbation "
                    + "FROM utilisateur u "
                    + "LEFT JOIN client c ON u.id = c.id "
                    + "LEFT JOIN technicien t ON u.id = t.id ";

    private static final RowMapper<Utilisateur> MAPPER = UtilisateurDAO::mapperUtilisateur;

    public UtilisateurDAO() {
        super("les utilisateurs");
    }

    public Optional<Utilisateur> findById(int id) {
        return queryOne(SELECT_BASE + "WHERE u.id = ?", MAPPER, id);
    }

    public Optional<Utilisateur> findByEmail(String email) {
        return queryOne(SELECT_BASE + "WHERE LOWER(u.email) = LOWER(?)", MAPPER, email);
    }

    public boolean emailExiste(String email) {
        return exists("SELECT COUNT(*) FROM utilisateur WHERE LOWER(email) = LOWER(?)", email);
    }

    public boolean cinExiste(String cin) {
        return exists("SELECT COUNT(*) FROM technicien WHERE UPPER(cin) = UPPER(?)", cin);
    }

    public Client insertClient(Client client) {
        int id = inTransaction(cnx -> {
            int nouveauId = executeInsert(cnx,
                    "INSERT INTO utilisateur (nom_complet, email, mot_de_passe, telephone, ville, photo, role, statut_compte) "
                            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                    client.getNomComplet(),
                    client.getEmail(),
                    client.getMotDePasse(),
                    client.getTelephone(),
                    client.getVille(),
                    client.getPhoto(),
                    Role.CLIENT,
                    StatutCompte.APPROUVE);
            executeUpdate(cnx,
                    "INSERT INTO client (id, adresse) VALUES (?, ?)",
                    nouveauId, client.getAdresse());
            return nouveauId;
        });
        client.setId(id);
        client.setRole(Role.CLIENT);
        client.setStatutCompte(StatutCompte.APPROUVE);
        return client;
    }

    public Technicien insertTechnicien(Technicien tech) {
        int id = inTransaction(cnx -> {
            int nouveauId = executeInsert(cnx,
                    "INSERT INTO utilisateur (nom_complet, email, mot_de_passe, telephone, ville, photo, role, statut_compte) "
                            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                    tech.getNomComplet(),
                    tech.getEmail(),
                    tech.getMotDePasse(),
                    tech.getTelephone(),
                    tech.getVille(),
                    tech.getPhoto(),
                    Role.TECHNICIEN,
                    StatutCompte.EN_ATTENTE);
            executeUpdate(cnx,
                    "INSERT INTO technicien (id, categorie_id, cin, photo_cin, cv, experience, lien_localisation, nombre_soumissions) "
                            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                    nouveauId,
                    tech.getCategorieId(),
                    tech.getCin(),
                    tech.getPhotoCin(),
                    tech.getCv(),
                    tech.getExperience(),
                    tech.getLienLocalisation(),
                    1);
            return nouveauId;
        });
        tech.setId(id);
        tech.setRole(Role.TECHNICIEN);
        tech.setStatutCompte(StatutCompte.EN_ATTENTE);
        tech.setNombreSoumissions(1);
        return tech;
    }

    public boolean updateProfil(Utilisateur utilisateur) {
        return inTransaction(cnx -> {
            int maj = executeUpdate(cnx,
                    "UPDATE utilisateur SET nom_complet = ?, telephone = ?, ville = ?, photo = ? WHERE id = ?",
                    utilisateur.getNomComplet(),
                    utilisateur.getTelephone(),
                    utilisateur.getVille(),
                    utilisateur.getPhoto(),
                    utilisateur.getId());
            if (utilisateur instanceof Client client) {
                executeUpdate(cnx,
                        "UPDATE client SET adresse = ? WHERE id = ?",
                        client.getAdresse(),
                        client.getId());
            }
            return maj > 0;
        });
    }

    public boolean updateMotDePasse(int id, String nouveauHash) {
        return executeUpdate(
                "UPDATE utilisateur SET mot_de_passe = ? WHERE id = ?",
                nouveauHash, id) > 0;
    }

    public boolean resoumettreDossierTechnicien(Technicien tech) {
        return inTransaction(cnx -> {
            executeUpdate(cnx,
                    "UPDATE utilisateur SET statut_compte = ?, photo = ? WHERE id = ?",
                    StatutCompte.EN_ATTENTE, tech.getPhoto(), tech.getId());
            int maj = executeUpdate(cnx,
                    "UPDATE technicien SET categorie_id = ?, photo_cin = ?, cv = ?, experience = ?, "
                            + "motif_refus = NULL, nombre_soumissions = nombre_soumissions + 1 WHERE id = ?",
                    tech.getCategorieId(),
                    tech.getPhotoCin(),
                    tech.getCv(),
                    tech.getExperience(),
                    tech.getId());
            return maj > 0;
        });
    }

    public boolean delete(int id) {
        return executeUpdate("DELETE FROM utilisateur WHERE id = ?", id) > 0;
    }

    private static Utilisateur mapperUtilisateur(ResultSet rs) throws SQLException {
        Role role = getEnum(rs, "role", Role.class);
        Utilisateur u;
        if (role == Role.CLIENT) {
            Client c = new Client();
            c.setAdresse(rs.getString("adresse"));
            u = c;
        } else if (role == Role.TECHNICIEN) {
            Technicien t = new Technicien();
            Integer catId = getIntegerOrNull(rs, "categorie_id");
            t.setCategorieId(catId != null ? catId : 0);
            t.setCin(rs.getString("cin"));
            t.setPhotoCin(rs.getString("photo_cin"));
            t.setCv(rs.getString("cv"));
            t.setExperience(rs.getString("experience"));
            t.setLienLocalisation(rs.getString("lien_localisation"));
            Double score = getDoubleOrNull(rs, "score_moyenne");
            t.setScoreMoyenne(score != null ? score : 0.0);
            t.setMotifRefus(rs.getString("motif_refus"));
            Integer soumissions = getIntegerOrNull(rs, "nombre_soumissions");
            t.setNombreSoumissions(soumissions != null ? soumissions : 1);
            t.setDateApprobation(getDate(rs, "date_approbation"));
            u = t;
        } else {
            u = new Administrateur();
        }

        u.setId(rs.getInt("id"));
        u.setNomComplet(rs.getString("nom_complet"));
        u.setEmail(rs.getString("email"));
        u.setMotDePasse(rs.getString("mot_de_passe"));
        u.setTelephone(rs.getString("telephone"));
        u.setVille(rs.getString("ville"));
        u.setPhoto(rs.getString("photo"));
        u.setRole(role);
        u.setStatutCompte(getEnum(rs, "statut_compte", StatutCompte.class));
        u.setDateInscription(getDateTime(rs, "date_inscription"));
        return u;
    }
}
