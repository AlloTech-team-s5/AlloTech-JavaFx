package com.allotech.service;

import com.allotech.dao.DisponibiliteDAO;
import com.allotech.dao.PhotoTravailDAO;
import com.allotech.dao.TechnicienDAO;
import com.allotech.model.Disponibilite;
import com.allotech.model.InvitationDemande;
import com.allotech.model.JourSemaine;
import com.allotech.model.StatutDemande;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TechnicienServiceUnitTest {

    private FakeTechnicienDAO techDao;
    private FakeDisponibiliteDAO dispoDao;
    private TechnicienService service;

    private static class FakeTechnicienDAO extends TechnicienDAO {
        final Map<Integer, InvitationDemande> invitations = new HashMap<>();
        String dernierLien;

        @Override
        public boolean updateProfilPro(int technicienId, String nomComplet, String ville,
                                       String experience, String cv, String photo, String lienLocalisation) {
            dernierLien = lienLocalisation;
            return true;
        }

        @Override
        public Optional<InvitationDemande> trouverInvitationParId(int demandeId) {
            return Optional.ofNullable(invitations.get(demandeId));
        }

        @Override
        public boolean accepterInvitation(int demandeId, int technicienId) {
            InvitationDemande inv = invitations.get(demandeId);
            if (inv == null || inv.getTechnicienId() != technicienId || inv.getStatut() != StatutDemande.EN_ATTENTE) {
                return false;
            }
            inv.setStatut(StatutDemande.ACCEPTEE);
            return true;
        }

        @Override
        public boolean refuserInvitation(int demandeId, int technicienId, String motif) {
            InvitationDemande inv = invitations.get(demandeId);
            if (inv == null || inv.getTechnicienId() != technicienId || inv.getStatut() != StatutDemande.EN_ATTENTE) {
                return false;
            }
            inv.setStatut(StatutDemande.REFUSEE);
            inv.setMotifRefus(motif);
            return true;
        }
    }

    private static class FakeDisponibiliteDAO extends DisponibiliteDAO {
        final List<Disponibilite> slots = new ArrayList<>();

        @Override
        public List<Disponibilite> findByTechnicienAndJour(int technicienId, JourSemaine jour) {
            return slots.stream().filter(d -> d.getTechnicienId() == technicienId && d.getJourSemaine() == jour).toList();
        }

        @Override
        public Disponibilite insert(Disponibilite d) {
            d.setId(slots.size() + 1);
            slots.add(d);
            return d;
        }

        @Override
        public void remplacerPourTechnicien(int technicienId, List<Disponibilite> creneaux) {
            slots.clear();
            slots.addAll(creneaux);
        }
    }

    @BeforeEach
    void setUp() {
        techDao = new FakeTechnicienDAO();
        dispoDao = new FakeDisponibiliteDAO();
        service = new TechnicienService(techDao, dispoDao, new PhotoTravailDAO(), null);
    }

    @Test
    void validationLienGoogleMapsLorsMiseAJourProfil() {
        assertThrows(IllegalArgumentException.class, () ->
                service.mettreAJourProfil(4, "Hassan Idrissi", "Agadir", "8 ans", null, null, "http://google.com/maps/agadir"));
        assertThrows(IllegalArgumentException.class, () ->
                service.mettreAJourProfil(4, "Hassan Idrissi", "Agadir", "8 ans", null, null, "https://exemple.com/fake"));

        service.mettreAJourProfil(4, "Hassan Idrissi", "Agadir", "8 ans", null, null, "https://maps.app.goo.gl/agadir123");
        assertEquals("https://maps.app.goo.gl/agadir123", techDao.dernierLien);
    }

    @Test
    void horairesRefusentChevauchementEtHeuresInvalides() {
        service.ajouterDisponibilite(new Disponibilite(4, JourSemaine.LUNDI, LocalTime.of(8, 0), LocalTime.of(12, 0)));
        assertThrows(IllegalArgumentException.class, () ->
                service.ajouterDisponibilite(new Disponibilite(4, JourSemaine.LUNDI, LocalTime.of(11, 30), LocalTime.of(15, 0))));
        assertThrows(IllegalArgumentException.class, () ->
                service.enregistrerTableauHoraires(4, List.of(
                        new Disponibilite(4, JourSemaine.MARDI, LocalTime.of(14, 0), LocalTime.of(9, 0))
                )));
    }

    @Test
    void accepterEtRefuserInvitationAvecMotifObligatoire() {
        InvitationDemande inv1 = new InvitationDemande();
        inv1.setDemandeId(10);
        inv1.setClientId(2);
        inv1.setTechnicienId(4);
        inv1.setTitreProbleme("Fuite d'eau");
        inv1.setStatut(StatutDemande.EN_ATTENTE);
        techDao.invitations.put(10, inv1);

        assertThrows(IllegalArgumentException.class, () -> service.refuserInvitation(10, 4, "   "));

        service.refuserInvitation(10, 4, "Indisponible cette semaine");
        assertEquals(StatutDemande.REFUSEE, inv1.getStatut());
        assertEquals("Indisponible cette semaine", inv1.getMotifRefus());

        InvitationDemande inv2 = new InvitationDemande();
        inv2.setDemandeId(11);
        inv2.setClientId(2);
        inv2.setTechnicienId(4);
        inv2.setTitreProbleme("Chauffe-eau");
        inv2.setStatut(StatutDemande.EN_ATTENTE);
        techDao.invitations.put(11, inv2);

        service.accepterInvitation(11, 4);
        assertEquals(StatutDemande.ACCEPTEE, inv2.getStatut());
        assertTrue(inv2.getStatut() == StatutDemande.ACCEPTEE);
    }
}
