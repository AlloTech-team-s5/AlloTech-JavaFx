package com.allotech.model;

import org.junit.jupiter.api.Test;

import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DisponibiliteTest {

    @Test
    void validationHeuresDebutEtFin() {
        Disponibilite valide = new Disponibilite(1, JourSemaine.LUNDI, LocalTime.of(8, 0), LocalTime.of(17, 0));
        assertTrue(valide.estValide());

        Disponibilite egales = new Disponibilite(1, JourSemaine.LUNDI, LocalTime.of(9, 0), LocalTime.of(9, 0));
        assertFalse(egales.estValide());

        Disponibilite inversees = new Disponibilite(1, JourSemaine.LUNDI, LocalTime.of(18, 0), LocalTime.of(8, 0));
        assertFalse(inversees.estValide());
    }

    @Test
    void detectionChevauchementCreneaux() {
        Disponibilite matin = new Disponibilite(1, JourSemaine.MARDI, LocalTime.of(8, 0), LocalTime.of(12, 0));
        Disponibilite chevauchant = new Disponibilite(1, JourSemaine.MARDI, LocalTime.of(11, 0), LocalTime.of(15, 0));
        Disponibilite consecutif = new Disponibilite(1, JourSemaine.MARDI, LocalTime.of(12, 0), LocalTime.of(17, 0));
        Disponibilite autreJour = new Disponibilite(1, JourSemaine.JEUDI, LocalTime.of(9, 0), LocalTime.of(11, 0));

        assertTrue(matin.chevauche(chevauchant));
        assertTrue(chevauchant.chevauche(matin));
        assertFalse(matin.chevauche(consecutif));
        assertFalse(matin.chevauche(autreJour));
    }
}
