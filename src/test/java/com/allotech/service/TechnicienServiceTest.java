package com.allotech.service;

import com.allotech.dao.TestData;
import com.allotech.model.Disponibilite;
import com.allotech.model.JourSemaine;
import com.allotech.model.Technicien;
import com.allotech.util.DatabaseTestSupport;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TechnicienServiceTest {

    private final TechnicienService service = new TechnicienService();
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
    void enregistrerProfilRejetteLienMapsInvalideEtChevauchement() {
        assertThrows(IllegalArgumentException.class, () -> service.enregistrerProfilEtHoraires(
                techId, "Nom Valide", "Agadir", "5 ans", "cv.pdf",
                "https://evil.com/maps", null, List.of()));

        List<Disponibilite> chevauchants = List.of(
                new Disponibilite(techId, JourSemaine.MARDI, LocalTime.of(9, 0), LocalTime.of(13, 0)),
                new Disponibilite(techId, JourSemaine.MARDI, LocalTime.of(12, 0), LocalTime.of(15, 0))
        );
        assertThrows(IllegalArgumentException.class, () -> service.enregistrerProfilEtHoraires(
                techId, "Nom Valide", "Agadir", "5 ans", "cv.pdf",
                "https://www.google.com/maps/place/Agadir", null, chevauchants));

        Technicien maj = service.enregistrerProfilEtHoraires(
                techId, "Nom Valide", "Agadir", "5 ans", "cv.pdf",
                "https://www.google.com/maps/place/Agadir", null,
                List.of(new Disponibilite(techId, JourSemaine.MARDI, LocalTime.of(9, 0), LocalTime.of(17, 0))));
        assertEquals("Agadir", maj.getVille());
        assertEquals(1, service.listerDisponibilites(techId).size());
    }
}
