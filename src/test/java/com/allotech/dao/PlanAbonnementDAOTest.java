package com.allotech.dao;

import com.allotech.model.PlanAbonnement;
import com.allotech.util.DataAccessException;
import com.allotech.util.DatabaseTestSupport;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PlanAbonnementDAOTest {

    private final PlanAbonnementDAO dao = new PlanAbonnementDAO();
    private final List<Integer> aSupprimer = new ArrayList<>();

    @BeforeEach
    void init() {
        DatabaseTestSupport.exigerBaseDeDonnees();
    }

    @AfterEach
    void nettoyer() {
        for (int id : aSupprimer) {
            try {
                dao.delete(id);
            } catch (DataAccessException ignored) {
            }
        }
    }

    @Test
    void crudPlanAbonnement() {
        PlanAbonnement p = dao.insert(new PlanAbonnement("Plan_Test_" + System.nanoTime(), 150.0, 30, true));
        aSupprimer.add(p.getId());
        assertTrue(p.getId() > 0);

        p.setPrix(200.0);
        assertTrue(dao.update(p));
        assertEquals(200.0, dao.findById(p.getId()).orElseThrow().getPrix(), 0.01);

        assertTrue(dao.updateActif(p.getId(), false));
        assertFalse(dao.findById(p.getId()).orElseThrow().isActif());
    }
}
