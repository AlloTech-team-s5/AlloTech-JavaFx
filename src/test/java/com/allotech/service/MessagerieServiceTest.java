package com.allotech.service;

import com.allotech.dao.TestData;
import com.allotech.model.Offre;
import com.allotech.model.Role;
import com.allotech.model.StatutCompte;
import com.allotech.model.StatutOffre;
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

class MessagerieServiceTest {

    private final MessagerieService service = new MessagerieService();
    private int clientId;
    private int techId;
    private int demandeId;
    private int convId;

    @BeforeEach
    void init() throws Exception {
        DatabaseTestSupport.exigerBaseDeDonnees();
        clientId = TestData.creerUtilisateur(Role.CLIENT, StatutCompte.APPROUVE);
        techId = TestData.creerTechnicien(1);
        try (Connection cnx = DBConnection.getConnection()) {
            int probId;
            try (PreparedStatement ps = cnx.prepareStatement(
                    "INSERT INTO probleme (client_id, titre, description) VALUES (?, 'Test msg', 'Desc')",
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
                demandeId = rs.getInt(1);
            }
            try (PreparedStatement ps = cnx.prepareStatement(
                    "INSERT INTO conversation (demande_id) VALUES (?)",
                    Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, demandeId);
                ps.executeUpdate();
                ResultSet rs = ps.getGeneratedKeys();
                rs.next();
                convId = rs.getInt(1);
            }
        }
    }

    @AfterEach
    void nettoyer() {
        if (clientId > 0) TestData.supprimerUtilisateur(clientId);
        if (techId > 0) TestData.supprimerUtilisateur(techId);
    }

    @Test
    void offreUniqueEtVerrouillagePrix_RG17() {
        assertThrows(IllegalArgumentException.class, () -> service.proposerPrix(convId, clientId, -50));

        Offre o1 = service.proposerPrix(convId, clientId, 300);
        assertEquals(StatutOffre.PROPOSEE, o1.getStatut());

        Offre o2 = service.proposerPrix(convId, clientId, 350);
        assertEquals(350.0, o2.getMontant(), 0.01);

        service.accepterOffre(o2.getId(), techId);
        assertThrows(IllegalArgumentException.class, () -> service.proposerPrix(convId, clientId, 400));
    }
}
