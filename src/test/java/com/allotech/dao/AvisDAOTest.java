package com.allotech.dao;

import com.allotech.model.Avis;
import com.allotech.util.DBConnection;
import com.allotech.util.DatabaseTestSupport;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.*;

class AvisDAOTest {

    private final AvisDAO dao = new AvisDAO();
    private int clientId;
    private int techId;
    private int problemeId;
    private int demandeId;

    @BeforeEach
    void init() throws Exception {
        DatabaseTestSupport.exigerBaseDeDonnees();
        clientId = TestData.creerUtilisateur(com.allotech.model.Role.CLIENT, com.allotech.model.StatutCompte.APPROUVE);
        techId = TestData.creerTechnicien(1);
        try (Connection cnx = DBConnection.getConnection()) {
            try (PreparedStatement ps = cnx.prepareStatement(
                    "INSERT INTO probleme (client_id, titre, description) VALUES (?, 'Test avis', 'Desc')",
                    Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, clientId);
                ps.executeUpdate();
                ResultSet rs = ps.getGeneratedKeys();
                rs.next();
                problemeId = rs.getInt(1);
            }
            try (PreparedStatement ps = cnx.prepareStatement(
                    "INSERT INTO demande (probleme_id, technicien_id, date_expiration, statut) VALUES (?, ?, DATE_ADD(NOW(), INTERVAL 48 HOUR), 'ACCEPTEE')",
                    Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, problemeId);
                ps.setInt(2, techId);
                ps.executeUpdate();
                ResultSet rs = ps.getGeneratedKeys();
                rs.next();
                demandeId = rs.getInt(1);
            }
        }
    }

    @AfterEach
    void nettoyer() {
        if (clientId > 0) TestData.supprimerUtilisateur(clientId);
        if (techId > 0) TestData.supprimerUtilisateur(techId);
    }

    @Test
    void crudAvisEtCalculScoreMoyen() {
        Avis a = dao.insert(new Avis(demandeId, clientId, techId, 4, "Bon travail"));
        assertTrue(a.getId() > 0);
        assertEquals(4.0, dao.calculerMoyenneTechnicien(techId), 0.01);

        a.setNote(5);
        assertTrue(dao.update(a));
        assertEquals(5.0, dao.calculerMoyenneTechnicien(techId), 0.01);

        assertTrue(dao.delete(a.getId()));
    }
}
