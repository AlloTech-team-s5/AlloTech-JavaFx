package com.allotech.service;

import com.allotech.dao.DemandeDAO;
import com.allotech.dao.ProblemeDAO;
import com.allotech.dao.TestData;
import com.allotech.model.Demande;
import com.allotech.model.Role;
import com.allotech.model.StatutCompte;
import com.allotech.model.StatutDemande;
import com.allotech.util.DatabaseTestSupport;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DemandeServiceTest {

    private final DemandeService service = new DemandeService();
    private final DemandeDAO demandeDAO = new DemandeDAO();
    private final ProblemeDAO problemeDAO = new ProblemeDAO();

    private int clientId;
    private final List<Integer> techs = new ArrayList<>();
    private final List<Integer> problemes = new ArrayList<>();

    @BeforeEach
    void init() {
        DatabaseTestSupport.exigerBaseDeDonnees();
        clientId = TestData.creerUtilisateur(Role.CLIENT, StatutCompte.APPROUVE);
        for (int i = 0; i < 4; i++) {
            techs.add(TestData.creerTechnicien(1));
        }
    }

    @AfterEach
    void nettoyer() {
        for (int pId : problemes) {
            problemeDAO.delete(pId);
        }
        if (clientId > 0) {
            TestData.supprimerUtilisateur(clientId);
        }
        for (int tId : techs) {
            TestData.supprimerUtilisateur(tId);
        }
    }

    @Test
    void envoyerDemandeRespecteLimiteJourEtDoublon_RG6() {
        String titre = "Fuite test " + System.nanoTime();
        Demande d1 = service.envoyerDemande(clientId, techs.get(0), titre, "Description complete du probleme");
        problemes.add(d1.getProblemeId());
        assertEquals(StatutDemande.EN_ATTENTE, d1.getStatut());

        // Meme probleme au meme technicien -> interdit
        assertThrows(IllegalArgumentException.class,
                () -> service.envoyerDemande(clientId, techs.get(0), titre, "Description complete"));

        service.envoyerDemande(clientId, techs.get(1), titre, "Description complete");
        service.envoyerDemande(clientId, techs.get(2), titre, "Description complete");

        // 4e demande le meme jour pour le meme probleme -> interdit (limite = 3)
        assertThrows(IllegalArgumentException.class,
                () -> service.envoyerDemande(clientId, techs.get(3), titre, "Description complete"));
    }

    @Test
    void annulerDemandeEnAttenteFonctionne_RG8() {
        String titre = "Annul test " + System.nanoTime();
        Demande d = service.envoyerDemande(clientId, techs.get(0), titre, "Description complete");
        problemes.add(d.getProblemeId());

        service.annulerDemande(d.getId(), clientId);
        Demande relue = demandeDAO.findById(d.getId()).orElseThrow();
        assertEquals(StatutDemande.ANNULEE, relue.getStatut());

        assertThrows(IllegalArgumentException.class, () -> service.annulerDemande(d.getId(), clientId));
    }
}
