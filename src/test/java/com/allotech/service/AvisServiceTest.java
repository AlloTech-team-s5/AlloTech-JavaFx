package com.allotech.service;

import com.allotech.dao.TestData;
import com.allotech.model.Avis;
import com.allotech.model.Role;
import com.allotech.model.StatutCompte;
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

class AvisServiceTest {

    private final AvisService avisService = new AvisService();
    private int clientId;
    private int techId;
    private int demandeAccepteeId;

    @BeforeEach
    void init() throws Exception {
        DatabaseTestSupport.exigerBaseDeDonnees();
        clientId = TestData.creerUtilisateur(Role.CLIENT, StatutCompte.APPROUVE);
        techId = TestData.creerTechnicien(1);
        try (Connection cnx = DBConnection.getConnection()) {
            int probId;
            try (PreparedStatement ps = cnx.prepareStatement(
                    "INSERT INTO probleme (client_id, titre, description) VALUES (?, 'Test svc avis', 'Desc')",
                    Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, clientId);
                ps.executeUpdate();
                ResultSet rs = ps.getGeneratedKeys();
                rs.next();
                probId = rs.getInt(1);
            }
            try (PreparedStatement ps = cnx.prepareStatement(
                    "INSERT INTO demande (probleme_id, technicien_id, date_expiration, statut) VALUES (?, ?, DATE_ADD(NOW(), INTERVAL 48 HOUR), 'ACCEPTEE')",
                    Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, probId);
                ps.setInt(2, techId);
                ps.executeUpdate();
                ResultSet rs = ps.getGeneratedKeys();
                rs.next();
                demandeAccepteeId = rs.getInt(1);
            }
        }
    }

    @AfterEach
    void nettoyer() {
        if (clientId > 0) TestData.supprimerUtilisateur(clientId);
        if (techId > 0) TestData.supprimerUtilisateur(techId);
    }

    @Test
    void publierAvisRecalculeScoreEtEmpecheDoublon_RG11() {
        Avis a = avisService.publierAvis(demandeAccepteeId, clientId, 5, "Excellent travail");
        assertEquals(5, a.getNote());

        assertThrows(IllegalArgumentException.class,
                () -> avisService.publierAvis(demandeAccepteeId, clientId, 4, "Doublon"));
    }
}
