package com.allotech.service;

import com.allotech.dao.UtilisateurDAO;
import com.allotech.model.Client;
import com.allotech.model.Role;
import com.allotech.model.StatutCompte;
import com.allotech.model.Technicien;
import com.allotech.model.Utilisateur;
import com.allotech.util.DatabaseTestSupport;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AuthServiceTest {

    private final AuthService authService = new AuthService();
    private final UtilisateurDAO dao = new UtilisateurDAO();
    private final List<Integer> aNettoyer = new ArrayList<>();

    @BeforeEach
    void verifierDb() {
        DatabaseTestSupport.exigerBaseDeDonnees();
    }

    @AfterEach
    void nettoyer() {
        for (int id : aNettoyer) {
            dao.delete(id);
        }
    }

    @Test
    void connexionAdminReussitAvecBCrypt() {
        Utilisateur admin = authService.connecter("admin@allotech.ma", "Admin@123");
        assertEquals(Role.ADMIN, admin.getRole());
        assertEquals(StatutCompte.APPROUVE, admin.getStatutCompte());
    }

    @Test
    void connexionEchoueAvecMauvaisMotDePasse() {
        assertThrows(IllegalArgumentException.class,
                () -> authService.connecter("admin@allotech.ma", "MauvaisMdp"));
    }

    @Test
    void inscriptionClientEtConnexionFonctionnent() {
        String email = "cli_" + System.nanoTime() + "@test.ma";
        Client c = authService.inscrireClient(
                "Client Test", email, "0612345678", "Agadir", "Quartier Salam", "Secret123", null);
        aNettoyer.add(c.getId());

        assertTrue(c.getId() > 0);
        assertEquals(StatutCompte.APPROUVE, c.getStatutCompte());

        Utilisateur connecte = authService.connecter(email, "Secret123");
        assertEquals(c.getId(), connecte.getId());
    }

    @Test
    void inscriptionTechnicienCreeEnAttenteEtRefuseDoublonEmail() {
        String email = "tech_" + System.nanoTime() + "@test.ma";
        String cin = "JT" + (System.nanoTime() % 1_000_000L);
        Technicien t = authService.inscrireTechnicien(
                "Tech Test", email, "0622334455", "Casablanca", 1,
                "4 ans", cin, "uploads/cin/test.jpg", "uploads/cv/test.pdf", null, "Secret123");
        aNettoyer.add(t.getId());

        assertEquals(StatutCompte.EN_ATTENTE, t.getStatutCompte());
        assertEquals(1, t.getNombreSoumissions());

        assertThrows(IllegalArgumentException.class, () -> authService.inscrireTechnicien(
                "Autre", email, "0633445566", "Rabat", 1, "2 ans",
                "OT" + (System.nanoTime() % 1_000_000L), "cin.jpg", "cv.pdf", null, "Secret123"));
    }

    @Test
    void renvoiDossierLimiteA3Soumissions() {
        String email = "renvoi_" + System.nanoTime() + "@test.ma";
        String cin = "JR" + (System.nanoTime() % 1_000_000L);
        Technicien t = authService.inscrireTechnicien(
                "Tech Renvoi", email, "0611223344", "Agadir", 1,
                "3 ans", cin, "uploads/cin/a.jpg", "uploads/cv/a.pdf", null, "Secret123");
        aNettoyer.add(t.getId());

        dao.updateStatut(t.getId(), StatutCompte.REFUSE);

        Technicien s2 = authService.renvoyerDossierTechnicien(t.getId(), "uploads/cv/b.pdf", null, null);
        assertEquals(2, s2.getNombreSoumissions());
        assertEquals(StatutCompte.EN_ATTENTE, s2.getStatutCompte());

        dao.updateStatut(t.getId(), StatutCompte.REFUSE);
        Technicien s3 = authService.renvoyerDossierTechnicien(t.getId(), null, null, "uploads/cin/b.jpg");
        assertEquals(3, s3.getNombreSoumissions());

        dao.updateStatut(t.getId(), StatutCompte.REFUSE);
        assertThrows(IllegalArgumentException.class,
                () -> authService.renvoyerDossierTechnicien(t.getId(), "uploads/cv/c.pdf", null, null));
    }
}
