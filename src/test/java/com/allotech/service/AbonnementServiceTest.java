package com.allotech.service;

import com.allotech.dao.PlanAbonnementDAO;
import com.allotech.dao.TestData;
import com.allotech.model.Abonnement;
import com.allotech.model.PlanAbonnement;
import com.allotech.model.StatutAbonnement;
import com.allotech.util.DatabaseTestSupport;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AbonnementServiceTest {

    private final AbonnementService service = new AbonnementService();
    private final PlanAbonnementDAO planDAO = new PlanAbonnementDAO();
    private int techId;
    private int planId;

    @BeforeEach
    void init() {
        DatabaseTestSupport.exigerBaseDeDonnees();
        techId = TestData.creerTechnicien(1);
        PlanAbonnement plan = service.ajouterPlan("Plan_Svc_" + System.nanoTime(), 250.0, 30);
        planId = plan.getId();
    }

    @AfterEach
    void nettoyer() {
        if (techId > 0) TestData.supprimerUtilisateur(techId);
        if (planId > 0) {
            try {
                planDAO.delete(planId);
            } catch (Exception ignored) {
            }
        }
    }

    @Test
    void souscriptionSimuleeActivePlanEtEmpecheSuppressionPlanUtilise_RG14() {
        Abonnement ab = service.souscrirePlanSimule(techId, planId);
        assertEquals(StatutAbonnement.ACTIF, ab.getStatut());
        assertFalse(ab.isPeriodeGratuite());

        // Plan utilise -> desactive au lieu d'etre supprime
        assertFalse(service.supprimerOuDesactiverPlan(planId));
        assertFalse(planDAO.findById(planId).orElseThrow().isActif());
    }
}
