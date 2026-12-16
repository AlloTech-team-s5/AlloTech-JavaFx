package com.allotech.service;

import com.allotech.dao.AbonnementDAO;
import com.allotech.dao.PlanAbonnementDAO;
import com.allotech.model.Abonnement;
import com.allotech.model.PlanAbonnement;
import com.allotech.model.StatutAbonnement;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AbonnementServiceUnitTest {

    private FakeAbonnementDAO abDao;
    private FakePlanDAO planDao;
    private AbonnementService abService;
    private PlanAbonnementService planService;

    private static class FakeAbonnementDAO extends AbonnementDAO {
        final List<Abonnement> store = new ArrayList<>();

        @Override
        public Optional<Abonnement> findActiveByTechnicienId(int technicienId) {
            return store.stream().filter(a -> a.getTechnicienId() == technicienId && a.estActif()).findFirst();
        }

        @Override
        public int cloturerActifs(int technicienId) {
            int n = 0;
            for (Abonnement a : store) {
                if (a.getTechnicienId() == technicienId && (a.getStatut() == StatutAbonnement.ESSAI || a.getStatut() == StatutAbonnement.ACTIF)) {
                    a.setStatut(StatutAbonnement.EXPIRE);
                    n++;
                }
            }
            return n;
        }

        @Override
        public Abonnement insert(Abonnement ab) {
            ab.setId(store.size() + 1);
            store.add(ab);
            return ab;
        }
    }

    private static class FakePlanDAO extends PlanAbonnementDAO {
        final List<PlanAbonnement> plans = new ArrayList<>();

        @Override
        public Optional<PlanAbonnement> findById(int id) {
            return plans.stream().filter(p -> p.getId() == id).findFirst();
        }

        @Override
        public long countAbonnements(int planId) {
            return planId == 2 ? 3 : 0;
        }

        @Override
        public boolean updateActif(int id, boolean actif) {
            findById(id).ifPresent(p -> p.setActif(actif));
            return true;
        }

        @Override
        public boolean delete(int id) {
            return plans.removeIf(p -> p.getId() == id);
        }
    }

    @BeforeEach
    void setUp() {
        abDao = new FakeAbonnementDAO();
        planDao = new FakePlanDAO();
        planDao.plans.add(new PlanAbonnement(1, "Standard", 250.0, 30, true));
        planDao.plans.add(new PlanAbonnement(2, "PRO", 400.0, 30, true));
        planDao.plans.add(new PlanAbonnement(3, "Archive", 100.0, 30, false));

        abService = new AbonnementService(abDao, planDao);
        planService = new PlanAbonnementService(planDao);
    }

    @Test
    void paiementSimuleClotureEssaiEtActiveNouveauPlan_RF29() {
        Abonnement essai = abService.demarrerEssaiGratuit(4);
        assertEquals(StatutAbonnement.ESSAI, essai.getStatut());

        Abonnement actif = abService.souscrirePlan(4, 1);
        assertEquals(StatutAbonnement.ACTIF, actif.getStatut());
        assertFalse(actif.isPeriodeGratuite());
        assertEquals(LocalDate.now().plusDays(30), actif.getDateFin());
        assertEquals(StatutAbonnement.EXPIRE, essai.getStatut());

        // Plan desactive refuse
        assertThrows(IllegalStateException.class, () -> abService.souscrirePlan(4, 3));
    }

    @Test
    void planUtiliseEstDesactiveJamaisSupprime_RG14() {
        assertFalse(planService.supprimerOuDesactiver(2));
        assertFalse(planDao.findById(2).orElseThrow().isActif());

        assertTrue(planService.supprimerOuDesactiver(1));
        assertTrue(planDao.findById(1).isEmpty());
    }
}
