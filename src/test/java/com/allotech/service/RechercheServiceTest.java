package com.allotech.service;

import com.allotech.model.TechnicienApercu;
import com.allotech.util.DatabaseTestSupport;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RechercheServiceTest {

    private final RechercheService service = new RechercheService();

    @BeforeEach
    void init() {
        DatabaseTestSupport.exigerBaseDeDonnees();
    }

    @Test
    void rechercheNRetourneQueTechniciensApprouvesAvecAbonnementActif_RG5() {
        List<TechnicienApercu> agadirFirst = service.rechercher(null, null, null, 0, "Agadir");
        assertFalse(agadirFirst.isEmpty());
        // Hassan et Karim sont a Agadir, Omar a Casablanca
        assertEquals("Agadir", agadirFirst.get(0).getVille());

        // Nabil (id=7, EN_ATTENTE), Rachid (id=8, REFUSE), Samir (id=9, SUSPENDU), Driss (id=10, REFUSE_DEFINITIF) ne doivent pas apparaitre
        assertTrue(agadirFirst.stream().noneMatch(t -> t.getId() == 7 || t.getId() == 8 || t.getId() == 9 || t.getId() == 10));
    }
}
