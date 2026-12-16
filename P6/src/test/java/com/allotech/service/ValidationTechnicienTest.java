package com.allotech.service;

import com.allotech.dao.AbonnementDAO;
import com.allotech.dao.CategorieDAO;
import com.allotech.dao.PlanAbonnementDAO;
import com.allotech.dao.TestData;
import com.allotech.dao.ValidationTechnicienDAO;
import com.allotech.model.Abonnement;
import com.allotech.model.Categorie;
import com.allotech.model.DossierTechnicien;
import com.allotech.model.Role;
import com.allotech.model.StatutAbonnement;
import com.allotech.model.StatutCompte;
import com.allotech.util.DBConnection;
import com.allotech.util.DatabaseTestSupport;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ValidationTechnicienTest {

    @Nested
    class TestsUnitaires {

        private FakeValidationDAO fakeDao;
        private FakeAbonnementDAO fakeAbDao;
        private ValidationTechnicienService service;

        private static class FakeValidationDAO extends ValidationTechnicienDAO {
            final Map<Integer, DossierTechnicien> store = new HashMap<>();

            @Override
            public Optional<DossierTechnicien> findDossierById(int technicienId) {
                return Optional.ofNullable(store.get(technicienId));
            }

            @Override
            public boolean validerTechnicien(int technicienId) {
                DossierTechnicien d = store.get(technicienId);
                if (d == null) {
                    return false;
                }
                d.setStatutCompte(StatutCompte.APPROUVE);
                d.setMotifRefus(null);
                return true;
            }

            @Override
            public boolean refuserTechnicien(int technicienId, StatutCompte nouveauStatut, String motif) {
                DossierTechnicien d = store.get(technicienId);
                if (d == null) {
                    return false;
                }
                d.setStatutCompte(nouveauStatut);
                d.setMotifRefus(motif);
                return true;
            }
        }

        private static class FakeAbonnementDAO extends AbonnementDAO {
            final List<Abonnement> inseres = new ArrayList<>();

            @Override
            public Optional<Abonnement> findActiveByTechnicienId(int technicienId) {
                return inseres.stream().filter(a -> a.getTechnicienId() == technicienId && a.estActif()).findFirst();
            }

            @Override
            public Abonnement insert(Abonnement ab) {
                ab.setId(inseres.size() + 1);
                inseres.add(ab);
                return ab;
            }
        }

        @BeforeEach
        void setUp() {
            fakeDao = new FakeValidationDAO();
            fakeAbDao = new FakeAbonnementDAO();
            service = new ValidationTechnicienService(fakeDao, new AbonnementService(fakeAbDao, new PlanAbonnementDAO()));
        }

        @Test
        void validationDemarreEssaiGratuitUnMois_RF32_RG4() {
            DossierTechnicien d = creerDossier(10, 1);
            fakeDao.store.put(10, d);

            service.validerTechnicien(10);
            assertEquals(StatutCompte.APPROUVE, d.getStatutCompte());
            assertEquals(1, fakeAbDao.inseres.size());
            assertEquals(StatutAbonnement.ESSAI, fakeAbDao.inseres.get(0).getStatut());
            assertTrue(fakeAbDao.inseres.get(0).isPeriodeGratuite());
        }

        @Test
        void refusExigeUnMotifEtDevientDefinitifAuBoutDe3Soumissions_RG3() {
            DossierTechnicien d = creerDossier(20, 1);
            fakeDao.store.put(20, d);

            assertThrows(IllegalArgumentException.class, () -> service.refuserPourModification(20, "  "));
            assertThrows(IllegalArgumentException.class, () -> service.refuserDefinitivement(20, null));

            assertEquals(StatutCompte.REFUSE, service.refuserPourModification(20, "CIN floue"));
            assertEquals("CIN floue", d.getMotifRefus());

            // 3e soumission refusee -> devient automatiquement REFUSE_DEFINITIF
            d.setStatutCompte(StatutCompte.EN_ATTENTE);
            d.setNombreSoumissions(3);
            assertEquals(StatutCompte.REFUSE_DEFINITIF, service.refuserPourModification(20, "Toujours illisible"));
        }

        private DossierTechnicien creerDossier(int id, int soumissions) {
            DossierTechnicien d = new DossierTechnicien();
            d.setId(id);
            d.setNomComplet("Tech Test");
            d.setStatutCompte(StatutCompte.EN_ATTENTE);
            d.setNombreSoumissions(soumissions);
            return d;
        }
    }

    @Nested
    class TestsIntegrationMySQL {

        private final ValidationTechnicienService service = new ValidationTechnicienService();
        private final AbonnementDAO abonnementDAO = new AbonnementDAO();
        private final CategorieDAO categorieDAO = new CategorieDAO();
        private int catId;
        private int techId;

        @BeforeEach
        void avant() {
            DatabaseTestSupport.exigerBaseDeDonnees();
            Categorie c = categorieDAO.insert(new Categorie("CatVal_" + System.nanoTime()));
            catId = c.getId();
            techId = TestData.creerUtilisateur(Role.TECHNICIEN, StatutCompte.EN_ATTENTE);
            try (Connection cnx = DBConnection.getConnection();
                 PreparedStatement ps = cnx.prepareStatement(
                         "INSERT INTO technicien (id, categorie_id, cin, photo_cin) VALUES (?, ?, ?, 'cin.jpg')")) {
                ps.setInt(1, techId);
                ps.setInt(2, catId);
                ps.setString(3, "V" + (System.nanoTime() % 1_000_000_000L));
                ps.executeUpdate();
            } catch (SQLException e) {
                throw new IllegalStateException(e);
            }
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
        void validerEnBaseDemarreEssaiGratuit() {
            service.validerTechnicien(techId);
            Optional<Abonnement> ab = abonnementDAO.findActiveByTechnicienId(techId);
            assertTrue(ab.isPresent());
            assertEquals(StatutAbonnement.ESSAI, ab.get().getStatut());
            assertTrue(ab.get().isPeriodeGratuite());
        }
    }
}
