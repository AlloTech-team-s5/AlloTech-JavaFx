package com.allotech.service;

import com.allotech.dao.ReclamationDAO;
import com.allotech.dao.ValidationTechnicienDAO;
import com.allotech.model.Reclamation;
import com.allotech.model.StatutCompte;
import com.allotech.model.StatutReclamation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ReclamationServiceUnitTest {

    private FakeReclamationDAO recDao;
    private FakeValidationDAO valDao;
    private ReclamationService service;

    private static class FakeReclamationDAO extends ReclamationDAO {
        final Map<Integer, Reclamation> store = new HashMap<>();
        int seq = 0;

        @Override
        public Reclamation insert(Reclamation rec) {
            rec.setId(++seq);
            store.put(rec.getId(), rec);
            return rec;
        }

        @Override
        public Optional<Reclamation> findById(int id) {
            return Optional.ofNullable(store.get(id));
        }

        @Override
        public boolean traiter(int reclamationId, int adminId, StatutReclamation nouveauStatut, String decision) {
            Reclamation r = store.get(reclamationId);
            if (r == null) {
                return false;
            }
            r.setAdminId(adminId);
            r.setStatut(nouveauStatut);
            r.setDecision(decision);
            return true;
        }
    }

    private static class FakeValidationDAO extends ValidationTechnicienDAO {
        final Map<Integer, StatutCompte> statuts = new HashMap<>();

        @Override
        public boolean changerStatutUtilisateur(int userId, StatutCompte statut) {
            statuts.put(userId, statut);
            return true;
        }
    }

    @BeforeEach
    void setUp() {
        recDao = new FakeReclamationDAO();
        valDao = new FakeValidationDAO();
        service = new ReclamationService(recDao, valDao, null);
    }

    @Test
    void signalementExigeMotifEtActionsAdminRejetAvertirSuspendre_RG12_RF34() {
        assertThrows(IllegalArgumentException.class, () -> service.signaler(2, 4, "   ", null));

        Reclamation r1 = service.signaler(2, 4, "Retard important", "Pas venu à l'heure");
        assertEquals(StatutReclamation.EN_ATTENTE, r1.getStatut());

        service.rejeter(r1.getId(), 1);
        assertEquals(StatutReclamation.REJETEE, r1.getStatut());

        Reclamation r2 = service.signaler(2, 4, "Non-respect du devis", null);
        service.suspendreTechnicien(r2.getId(), 1, "Supplément abusif");
        assertEquals(StatutReclamation.TRAITEE, r2.getStatut());
        assertEquals(StatutCompte.SUSPENDU, valDao.statuts.get(4));

        // Deja traitee -> refuse double traitement
        assertThrows(IllegalStateException.class, () -> service.avertir(r2.getId(), 1, "Autre"));
    }
}
