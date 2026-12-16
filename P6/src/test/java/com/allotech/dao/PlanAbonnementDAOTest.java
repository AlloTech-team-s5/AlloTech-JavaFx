package com.allotech.dao;

import com.allotech.model.PlanAbonnement;
import com.allotech.service.PlanAbonnementService;
import com.allotech.util.DatabaseTestSupport;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlanAbonnementDAOTest {

    private final PlanAbonnementDAO dao = new PlanAbonnementDAO();
    private final PlanAbonnementService service = new PlanAbonnementService(dao);
    private final List<Integer> aNettoyer = new ArrayList<>();

    @BeforeEach
    void avant() {
        DatabaseTestSupport.exigerBaseDeDonnees();
    }

    @AfterEach
    void nettoyer() {
        for (int id : aNettoyer) {
            dao.delete(id);
        }
    }

    @Test
    void crudCompletPlanAbonnement() {
        String nom = "PlanTest_" + System.nanoTime();
        PlanAbonnement plan = service.ajouter(nom, 199.0, 30);
        aNettoyer.add(plan.getId());

        assertTrue(plan.getId() > 0);
        assertTrue(plan.isActif());
        assertEquals(199.0, dao.findById(plan.getId()).orElseThrow().getPrix(), 0.01);

        PlanAbonnement modif = service.modifier(plan.getId(), nom + "_VIP", 299.0, 60, false);
        assertFalse(modif.isActif());
        assertEquals(60, dao.findById(plan.getId()).orElseThrow().getDureeJours());

        service.activer(plan.getId());
        assertTrue(dao.findAllActifs().contains(plan));

        assertTrue(service.supprimerOuDesactiver(plan.getId()));
        assertTrue(dao.findById(plan.getId()).isEmpty());
        aNettoyer.clear();
    }
}
