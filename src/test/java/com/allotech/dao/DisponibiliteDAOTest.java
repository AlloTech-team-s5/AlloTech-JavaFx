package com.allotech.dao;

import com.allotech.model.Disponibilite;
import com.allotech.model.JourSemaine;
import com.allotech.util.DatabaseTestSupport;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DisponibiliteDAOTest {

    private final DisponibiliteDAO dao = new DisponibiliteDAO();
    private int techId;

    @BeforeEach
    void init() {
        DatabaseTestSupport.exigerBaseDeDonnees();
        techId = TestData.creerTechnicien(1);
    }

    @AfterEach
    void nettoyer() {
        if (techId > 0) {
            TestData.supprimerUtilisateur(techId);
        }
    }

    @Test
    void crudDisponibiliteEtDetectionChevauchement() {
        Disponibilite d = dao.insert(new Disponibilite(techId, JourSemaine.LUNDI,
                LocalTime.of(8, 30), LocalTime.of(12, 30)));
        assertTrue(d.getId() > 0);

        List<Disponibilite> liste = dao.findByTechnicien(techId);
        assertEquals(1, liste.size());

        d.setHeureFin(LocalTime.of(17, 0));
        assertTrue(dao.update(d));
        assertEquals(LocalTime.of(17, 0), dao.findById(d.getId()).orElseThrow().getHeureFin());

        Disponibilite chevauchant = new Disponibilite(techId, JourSemaine.LUNDI,
                LocalTime.of(16, 0), LocalTime.of(19, 0));
        assertTrue(d.chevauche(chevauchant));

        assertTrue(dao.delete(d.getId()));
        assertTrue(dao.findByTechnicien(techId).isEmpty());
    }
}
