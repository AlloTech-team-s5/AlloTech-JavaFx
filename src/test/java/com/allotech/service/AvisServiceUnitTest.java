package com.allotech.service;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AvisServiceUnitTest {

    @Test
    void calculMoyenneArrondieDeuxDecimales() {
        assertEquals(0.0, AvisService.calculerMoyenne(List.of()));
        assertEquals(4.33, AvisService.calculerMoyenne(List.of(4, 5, 4)));
        assertEquals(5.0, AvisService.calculerMoyenne(List.of(5, 5)));
    }

    @Test
    void validationsAvisSansBaseDeDonnees() {
        AvisService service = new AvisService(null, null);
        assertThrows(IllegalArgumentException.class, () -> service.ajouterAvis(1, 2, 3, 0, "Trop bas"));
        assertThrows(IllegalArgumentException.class, () -> service.ajouterAvis(1, 2, 3, 6, "Trop haut"));
        assertThrows(IllegalArgumentException.class, () -> service.ajouterAvis(0, 2, 3, 5, "Demande invalide"));
    }
}
