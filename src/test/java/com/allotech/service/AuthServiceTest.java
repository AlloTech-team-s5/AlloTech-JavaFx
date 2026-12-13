package com.allotech.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.allotech.dao.CategorieDAO;
import com.allotech.dao.TestData;
import com.allotech.dao.UtilisateurDAO;
import com.allotech.model.Categorie;
import com.allotech.model.Client;
import com.allotech.model.Role;
import com.allotech.model.StatutCompte;
import com.allotech.model.Technicien;
import com.allotech.model.Utilisateur;
import com.allotech.util.DBConnection;
import com.allotech.util.DatabaseTestSupport;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

class AuthServiceTest {

    private final AuthService authService = new AuthService();
    private final UtilisateurDAO utilisateurDAO = new UtilisateurDAO();
    private final CategorieDAO categorieDAO = new CategorieDAO();

    private final List<Integer> utilisateursANettoyer = new ArrayList<>();
    private final List<Integer> categoriesANettoyer = new ArrayList<>();

    @BeforeEach
    void avant() {
        DatabaseTestSupport.exigerBaseDeDonnees();
        Session.deconnecter();
    }

    @AfterEach
    void nettoyer() {
        Session.deconnecter();
        for (int id : utilisateursANettoyer) {
            TestData.supprimerUtilisateur(id);
        }
        for (int id : categoriesANettoyer) {
            TestData.supprimerCategorie(id);
        }
    }

    private Categorie creerCategorieTest() {
        Categorie c = categorieDAO.insert(new Categorie("CatAuth_" + System.nanoTime()));
        categoriesANettoyer.add(c.getId());
        return c;
    }

    private String emailUnique() {
        return "auth_" + System.nanoTime() + "@test.ma";
    }

    private String cinUnique() {
        return "CIN" + (System.nanoTime() % 1_000_000_000L);
    }

    @Test
    void inscrireClientCreeUnCompteApprouveAvecMotDePasseHacheBCrypt() {
        String email = emailUnique();
        Client c = authService.inscrireClient(
                "Salma Benali", email, "0612345678", "Casablanca", "Maarif",
                "Secret@123", "Secret@123");
        utilisateursANettoyer.add(c.getId());

        assertTrue(c.getId() > 0);
        assertEquals(Role.CLIENT, c.getRole());
        assertEquals(StatutCompte.APPROUVE, c.getStatutCompte());
        assertNotEquals("Secret@123", c.getMotDePasse());
        assertTrue(BCrypt.checkpw("Secret@123", c.getMotDePasse()));
    }

    @Test
    void inscrireClientRefuseEmailEnDouble_RG1() {
        String email = emailUnique();
        Client c = authService.inscrireClient(
                "Client Un", email, "0612345678", "Agadir", null,
                "Secret@123", "Secret@123");
        utilisateursANettoyer.add(c.getId());

        assertThrows(IllegalArgumentException.class, () ->
                authService.inscrireClient(
                        "Client Deux", email.toUpperCase(), "0612345679", "Agadir", null,
                        "Secret@123", "Secret@123"));
    }

    @Test
    void inscrireClientRefuseSaisieInvalide() {
        assertThrows(IllegalArgumentException.class, () ->
                authService.inscrireClient("Ali", "email_invalide", "0612345678", "Agadir", null,
                        "Secret@123", "Secret@123"));
        assertThrows(IllegalArgumentException.class, () ->
                authService.inscrireClient("Ali", emailUnique(), "12345", "Agadir", null,
                        "Secret@123", "Secret@123"));
        assertThrows(IllegalArgumentException.class, () ->
                authService.inscrireClient("Ali", emailUnique(), "0612345678", "Agadir", null,
                        "court", "court"));
        assertThrows(IllegalArgumentException.class, () ->
                authService.inscrireClient("Ali", emailUnique(), "0612345678", "Agadir", null,
                        "Secret@123", "Autre@123"));
    }

    @Test
    void inscrireTechnicienCreeUnDossierEnAttente_RG2() {
        Categorie cat = creerCategorieTest();
        String email = emailUnique();
        String cin = cinUnique();

        Technicien t = authService.inscrireTechnicien(
                "Yassine Amrani", email, "0622334455", "Agadir",
                cat.getId(), cin, "uploads/cin/test.jpg", "uploads/cv/test.pdf",
                null, "5 ans d'expérience", "Tech@1234", "Tech@1234");
        utilisateursANettoyer.add(t.getId());

        assertTrue(t.getId() > 0);
        assertEquals(Role.TECHNICIEN, t.getRole());
        assertEquals(StatutCompte.EN_ATTENTE, t.getStatutCompte());
        assertEquals(1, t.getNombreSoumissions());
        assertTrue(BCrypt.checkpw("Tech@1234", t.getMotDePasse()));
    }

    @Test
    void inscrireTechnicienRefuseCinEnDouble_RG18() {
        Categorie cat = creerCategorieTest();
        String cin = cinUnique();

        Technicien t1 = authService.inscrireTechnicien(
                "Tech Un", emailUnique(), "0622334455", "Agadir",
                cat.getId(), cin, "uploads/cin/a.jpg", null, null, null,
                "Tech@1234", "Tech@1234");
        utilisateursANettoyer.add(t1.getId());

        assertThrows(IllegalArgumentException.class, () ->
                authService.inscrireTechnicien(
                        "Tech Deux", emailUnique(), "0622334456", "Agadir",
                        cat.getId(), cin.toLowerCase(), "uploads/cin/b.jpg", null, null, null,
                        "Tech@1234", "Tech@1234"));
    }

    @Test
    void connecterReussitEtRemplitLaSession() {
        String email = emailUnique();
        Client c = authService.inscrireClient(
                "Nadia Tazi", email, "0633445566", "Rabat", "Agdal",
                "MonPass@1", "MonPass@1");
        utilisateursANettoyer.add(c.getId());

        Utilisateur connecte = authService.connecter(email, "MonPass@1");
        assertInstanceOf(Client.class, connecte);
        assertEquals(c.getId(), connecte.getId());
        assertEquals(c.getId(), Session.getUtilisateur().getId());
    }

    @Test
    void connecterRefuseMauvaisMotDePasseOuEmailInconnu() {
        String email = emailUnique();
        Client c = authService.inscrireClient(
                "Karim Alaoui", email, "0644556677", "Fès", null,
                "MonPass@1", "MonPass@1");
        utilisateursANettoyer.add(c.getId());

        assertThrows(IllegalArgumentException.class, () -> authService.connecter(email, "FauxPass"));
        assertThrows(IllegalArgumentException.class, () -> authService.connecter("inconnu@test.ma", "MonPass@1"));
    }

    @Test
    void renvoyerDossierTechnicienEstLimiteATroisSoumissions_RG3_RG18() {
        Categorie cat = creerCategorieTest();
        Technicien t = authService.inscrireTechnicien(
                "Omar Idrissi", emailUnique(), "0655667788", "Agadir",
                cat.getId(), cinUnique(), "uploads/cin/v1.jpg", null, null, "Exp 1",
                "Tech@1234", "Tech@1234");
        utilisateursANettoyer.add(t.getId());

        // Soumission 2
        forcerStatutRefuse(t.getId(), "Photo CIN floue");
        Technicien s2 = authService.renvoyerDossierTechnicien(
                t.getId(), cat.getId(), "uploads/cin/v2.jpg", null, null, "Exp 2");
        assertEquals(2, s2.getNombreSoumissions());
        assertEquals(StatutCompte.EN_ATTENTE, s2.getStatutCompte());

        // Soumission 3
        forcerStatutRefuse(t.getId(), "CV manquant");
        Technicien s3 = authService.renvoyerDossierTechnicien(
                t.getId(), cat.getId(), "uploads/cin/v3.jpg", "uploads/cv/v3.pdf", null, "Exp 3");
        assertEquals(3, s3.getNombreSoumissions());
        assertEquals(StatutCompte.EN_ATTENTE, s3.getStatutCompte());

        // 4e tentative bloquee
        forcerStatutRefuse(t.getId(), "Toujours incomplet");
        assertThrows(IllegalArgumentException.class, () ->
                authService.renvoyerDossierTechnicien(
                        t.getId(), cat.getId(), "uploads/cin/v4.jpg", null, null, "Exp 4"));
    }

    @Test
    void supprimerCompteClientSupprimeLUtilisateur_RF7() {
        Client c = authService.inscrireClient(
                "Client Suppr", emailUnique(), "0666778899", "Tanger", null,
                "Pass@1234", "Pass@1234");
        utilisateursANettoyer.add(c.getId());

        authService.supprimerCompteClient(c.getId(), "Pass@1234");
        assertTrue(utilisateurDAO.findById(c.getId()).isEmpty());
    }

    private static void forcerStatutRefuse(int id, String motif) {
        try (Connection cnx = DBConnection.getConnection();
             PreparedStatement p1 = cnx.prepareStatement("UPDATE utilisateur SET statut_compte = 'REFUSE' WHERE id = ?");
             PreparedStatement p2 = cnx.prepareStatement("UPDATE technicien SET motif_refus = ? WHERE id = ?")) {
            p1.setInt(1, id);
            p1.executeUpdate();
            p2.setString(1, motif);
            p2.setInt(2, id);
            p2.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException(e);
        }
    }
}
