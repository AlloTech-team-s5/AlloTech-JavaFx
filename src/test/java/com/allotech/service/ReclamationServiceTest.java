package com.allotech.service;

import com.allotech.dao.ReclamationDAO;
import com.allotech.dao.TestData;
import com.allotech.dao.UtilisateurDAO;
import com.allotech.model.Reclamation;
import com.allotech.model.Role;
import com.allotech.model.StatutCompte;
import com.allotech.model.StatutReclamation;
import com.allotech.util.DatabaseTestSupport;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ReclamationServiceTest {

    private final ReclamationService service = new ReclamationService();
    private final ReclamationDAO dao = new ReclamationDAO();
    private final UtilisateurDAO userDAO = new UtilisateurDAO();
    private int clientId;
    private int techId;

    @BeforeEach
    void init() {
        DatabaseTestSupport.exigerBaseDeDonnees();
        clientId = TestData.creerUtilisateur(Role.CLIENT, StatutCompte.APPROUVE);
        techId = TestData.creerTechnicien(1);
    }

    @AfterEach
    void nettoyer() {
        if (clientId > 0) TestData.supprimerUtilisateur(clientId);
        if (techId > 0) TestData.supprimerUtilisateur(techId);
    }

    @Test
    void signalementEtSuspensionReversible_RG12_RG13() {
        assertThrows(IllegalArgumentException.class,
                () -> service.deposerReclamation(clientId, techId, " ", "Desc"));

        Reclamation r = service.deposerReclamation(clientId, techId, "Retard non justifié", "Details");
        assertEquals(StatutReclamation.EN_ATTENTE, r.getStatut());

        service.suspendreTechnicien(r.getId(), 1);
        assertEquals(StatutCompte.SUSPENDU, userDAO.findById(techId).orElseThrow().getStatutCompte());
        assertEquals(StatutReclamation.TRAITEE, dao.findById(r.getId()).orElseThrow().getStatut());

        new ValidationTechnicienService().reactiverUtilisateur(techId);
        assertEquals(StatutCompte.APPROUVE, userDAO.findById(techId).orElseThrow().getStatutCompte());
    }
}
