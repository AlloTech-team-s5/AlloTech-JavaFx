package com.allotech.dao;

import com.allotech.model.Categorie;
import com.allotech.model.Disponibilite;
import com.allotech.model.JourSemaine;
import com.allotech.util.DatabaseTestSupport;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DisponibiliteDAOTest {

    private final DisponibiliteDAO dao = new DisponibiliteDAO();
    private final CategorieDAO categorieDAO = new CategorieDAO();
    private int catId;
    private int techId;

    @BeforeEach
    void avant() {
        DatabaseTestSupport.exigerBaseDeDonnees();
        Categorie c = categorieDAO.insert(new Categorie("CatDispo_" + System.nanoTime()));
        catId = c.getId();
        techId = TestData.creerTechnicien(catId);
    }

    @AfterEach
    void nettoyer() {
        if (techId > 0) {
            TestData.supprimerUtilisateur(techId);
        }
        if (catId > 0) {
            TestData.supprimerCategorie(catId);
        }
    }

    @Test
    void crudEtRemplacementTableauHoraires() {
        Disponibilite d = dao.insert(new Disponibilite(techId, JourSemaine.LUNDI, LocalTime.of(8, 0), LocalTime.of(12, 30)));
        assertTrue(d.getId() > 0);
        assertEquals(1, dao.findByTechnicienId(techId).size());

        d.setHeureFin(LocalTime.of(17, 0));
        assertTrue(dao.update(d));
        assertEquals(LocalTime.of(17, 0), dao.findById(d.getId()).orElseThrow().getHeureFin());

        dao.remplacerPourTechnicien(techId, List.of(
                new Disponibilite(techId, JourSemaine.MARDI, LocalTime.of(9, 0), LocalTime.of(18, 0)),
                new Disponibilite(techId, JourSemaine.SAMEDI, LocalTime.of(8, 30), LocalTime.of(13, 0))
        ));
        List<Disponibilite> nouveaux = dao.findByTechnicienId(techId);
        assertEquals(2, nouveaux.size());

        assertTrue(dao.delete(nouveaux.get(0).getId()));
        assertFalse(dao.findById(nouveaux.get(0).getId()).isPresent());
    }
}
