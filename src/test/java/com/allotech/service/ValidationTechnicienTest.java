package com.allotech.service;

import com.allotech.dao.TestData;
import com.allotech.dao.UtilisateurDAO;
import com.allotech.model.Role;
import com.allotech.model.StatutCompte;
import com.allotech.model.Technicien;
import com.allotech.util.DBConnection;
import com.allotech.util.DatabaseTestSupport;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ValidationTechnicienTest {

    private final ValidationTechnicienService service = new ValidationTechnicienService();
    private final UtilisateurDAO userDAO = new UtilisateurDAO();
    private final List<Integer> aNettoyer = new ArrayList<>();

    @BeforeEach
    void init() {
        DatabaseTestSupport.exigerBaseDeDonnees();
    }

    @AfterEach
    void nettoyer() {
        for (int id : aNettoyer) {
            TestData.supprimerUtilisateur(id);
        }
    }

    private int creerTechEnAttente(int soumissions) throws Exception {
        int id = TestData.creerUtilisateur(Role.TECHNICIEN, StatutCompte.EN_ATTENTE);
        aNettoyer.add(id);
        try (Connection cnx = DBConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(
                     "INSERT INTO technicien (id, categorie_id, cin, photo_cin, nombre_soumissions) VALUES (?, 1, ?, 'cin.jpg', ?)")) {
            ps.setInt(1, id);
            ps.setString(2, "V" + (System.nanoTime() % 1_000_000_000L));
            ps.setInt(3, soumissions);
            ps.executeUpdate();
        }
        return id;
    }

    @Test
    void validerTechnicienApprouveEtDemarreEssai_RF32() throws Exception {
        int techId = creerTechEnAttente(1);
        service.validerTechnicien(techId);

        Technicien t = userDAO.findTechnicienCompletById(techId).orElseThrow();
        assertEquals(StatutCompte.APPROUVE, t.getStatutCompte());
        assertNotNull(t.getDateApprobation());
        assertTrue(new AbonnementService().getAbonnementActuel(techId).isPresent());
    }

    @Test
    void refusAu3eEnvoiDevientDefinitif_RG3() throws Exception {
        int techId = creerTechEnAttente(3);
        assertThrows(IllegalArgumentException.class, () -> service.refuserPourModification(techId, "  "));

        StatutCompte resultat = service.refuserPourModification(techId, "CIN toujours illisible");
        assertEquals(StatutCompte.REFUSE_DEFINITIF, resultat);
    }
}
