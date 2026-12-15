package com.allotech.dao;

import com.allotech.model.Message;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class MessageDAOTest {

    private static final String DB_URL = "jdbc:mysql://localhost:3306/allotech?useSSL=false&serverTimezone=UTC";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "";

    private MessageDAO messageDAO;
    private int categorieId;
    private int clientId;
    private int technicienId;
    private int problemeId;
    private int demandeId;
    private int conversationId;

    @BeforeEach
    void setUp() {
        messageDAO = new MessageDAO();
        String suffix = String.valueOf(System.nanoTime());

        try (Connection cnx = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)) {
            categorieId = insertCategorie(cnx, "CatMsg_" + suffix);
            clientId = insertClient(cnx, "client_msg_" + suffix + "@test.ma", "Agadir");
            technicienId = insertTechnicien(cnx, "tech_msg_" + suffix + "@test.ma", "CIN_" + suffix, categorieId, "Agadir");
            problemeId = insertProbleme(cnx, clientId, "Fuite robinet", "Test DAO message");
            demandeId = insertDemande(cnx, problemeId, technicienId, "ACCEPTEE", 120.0);
            conversationId = insertConversation(cnx, demandeId);
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur préparation MessageDAOTest", e);
        }
    }

    @AfterEach
    void tearDown() {
        try (Connection cnx = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)) {
            try (PreparedStatement ps = cnx.prepareStatement("DELETE FROM message WHERE conversation_id = ?")) {
                ps.setInt(1, conversationId);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = cnx.prepareStatement("DELETE FROM conversation WHERE id = ?")) {
                ps.setInt(1, conversationId);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = cnx.prepareStatement("DELETE FROM demande WHERE id = ?")) {
                ps.setInt(1, demandeId);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = cnx.prepareStatement("DELETE FROM probleme WHERE id = ?")) {
                ps.setInt(1, problemeId);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = cnx.prepareStatement("DELETE FROM technicien WHERE id = ?")) {
                ps.setInt(1, technicienId);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = cnx.prepareStatement("DELETE FROM client WHERE id = ?")) {
                ps.setInt(1, clientId);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = cnx.prepareStatement("DELETE FROM utilisateur WHERE id IN (?, ?)")) {
                ps.setInt(1, clientId);
                ps.setInt(2, technicienId);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = cnx.prepareStatement("DELETE FROM categorie WHERE id = ?")) {
                ps.setInt(1, categorieId);
                ps.executeUpdate();
            }
        } catch (SQLException ignored) {
        }
    }

    @Test
    void insertEtFindById() {
        Message msg = new Message(conversationId, clientId, "Bonjour, quand pouvez-vous passer ?", LocalDateTime.now(), false);
        Message inserted = messageDAO.insert(msg);

        assertNotNull(inserted);
        assertTrue(inserted.getId() > 0);

        Optional<Message> found = messageDAO.findById(inserted.getId());
        assertTrue(found.isPresent());
        assertEquals(conversationId, found.get().getConversationId());
        assertEquals(clientId, found.get().getExpediteurId());
        assertEquals("Bonjour, quand pouvez-vous passer ?", found.get().getContenu());
        assertFalse(found.get().isLu());
    }

    @Test
    void findByConversationId() {
        messageDAO.insert(new Message(conversationId, clientId, "Message 1", LocalDateTime.now(), false));
        messageDAO.insert(new Message(conversationId, technicienId, "Message 2", LocalDateTime.now(), false));

        List<Message> messages = messageDAO.findByConversationId(conversationId);
        assertEquals(2, messages.size());
    }

    @Test
    void marquerCommeLuEtDeleteMessage() {
        Message msg = messageDAO.insert(new Message(conversationId, clientId, "À lire", LocalDateTime.now(), false));
        msg.marquerCommeLu();

        assertTrue(messageDAO.update(msg));
        Optional<Message> updated = messageDAO.findById(msg.getId());
        assertTrue(updated.isPresent());
        assertTrue(updated.get().isLu());

        assertTrue(messageDAO.delete(msg.getId()));
        assertTrue(messageDAO.findById(msg.getId()).isEmpty());
    }

    private int insertCategorie(Connection cnx, String nom) throws SQLException {
        String sql = "INSERT INTO categorie (nom, actif) VALUES (?, TRUE)";
        try (PreparedStatement ps = cnx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, nom);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    private int insertClient(Connection cnx, String email, String ville) throws SQLException {
        String sql = "INSERT INTO utilisateur (nom_complet, email, mot_de_passe, ville, role, statut_compte) VALUES ('Client Msg', ?, '$2a$10$hash', ?, 'CLIENT', 'APPROUVE')";
        int userId;
        try (PreparedStatement ps = cnx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, email);
            ps.setString(2, ville);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                userId = rs.getInt(1);
            }
        }
        try (PreparedStatement ps = cnx.prepareStatement("INSERT INTO client (id, adresse) VALUES (?, 'Adresse Msg')")) {
            ps.setInt(1, userId);
            ps.executeUpdate();
        }
        return userId;
    }

    private int insertTechnicien(Connection cnx, String email, String cin, int catId, String ville) throws SQLException {
        String sqlUser = "INSERT INTO utilisateur (nom_complet, email, mot_de_passe, ville, role, statut_compte) VALUES ('Tech Msg', ?, '$2a$10$hash', ?, 'TECHNICIEN', 'APPROUVE')";
        int userId;
        try (PreparedStatement ps = cnx.prepareStatement(sqlUser, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, email);
            ps.setString(2, ville);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                userId = rs.getInt(1);
            }
        }
        String sqlTech = "INSERT INTO technicien (id, categorie_id, cin, photo_cin, score_moyenne, nombre_soumissions) VALUES (?, ?, ?, 'cin.png', 0.00, 1)";
        try (PreparedStatement ps = cnx.prepareStatement(sqlTech)) {
            ps.setInt(1, userId);
            ps.setInt(2, catId);
            ps.setString(3, cin);
            ps.executeUpdate();
        }
        return userId;
    }

    private int insertProbleme(Connection cnx, int cliId, String titre, String desc) throws SQLException {
        String sql = "INSERT INTO probleme (client_id, titre, description) VALUES (?, ?, ?)";
        try (PreparedStatement ps = cnx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, cliId);
            ps.setString(2, titre);
            ps.setString(3, desc);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    private int insertDemande(Connection cnx, int probId, int techId, String statut, Double prixConvenu) throws SQLException {
        String sql = "INSERT INTO demande (probleme_id, technicien_id, date_expiration, statut, prix_convenu) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = cnx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, probId);
            ps.setInt(2, techId);
            ps.setObject(3, LocalDateTime.now().plusHours(24));
            ps.setString(4, statut);
            ps.setDouble(5, prixConvenu);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    private int insertConversation(Connection cnx, int demId) throws SQLException {
        String sql = "INSERT INTO conversation (demande_id, date_creation) VALUES (?, ?)";
        try (PreparedStatement ps = cnx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, demId);
            ps.setObject(2, LocalDateTime.now());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }
}