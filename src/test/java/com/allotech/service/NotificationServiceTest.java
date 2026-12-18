package com.allotech.service;

import com.allotech.dao.TestData;
import com.allotech.model.Notification;
import com.allotech.model.Role;
import com.allotech.model.StatutCompte;
import com.allotech.model.TypeNotification;
import com.allotech.util.DatabaseTestSupport;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class NotificationServiceTest {

    private final NotificationService service = new NotificationService();
    private int userId;

    @BeforeEach
    void init() {
        DatabaseTestSupport.exigerBaseDeDonnees();
        userId = TestData.creerUtilisateur(Role.CLIENT, StatutCompte.APPROUVE);
    }

    @AfterEach
    void nettoyer() {
        if (userId > 0) {
            TestData.supprimerUtilisateur(userId);
        }
    }

    @Test
    void envoiComptageEtMarquageLu() {
        Notification n = service.envoyer(userId, TypeNotification.DEMANDE_ACCEPTEE, "Votre demande a été acceptée", 12);
        assertNotNull(n);
        assertTrue(n.getId() > 0);
        assertEquals(1L, service.compterNonLues(userId));

        List<Notification> liste = service.lister(userId);
        assertEquals(1, liste.size());
        assertFalse(liste.get(0).isLu());

        service.marquerToutesLues(userId);
        assertEquals(0L, service.compterNonLues(userId));
    }
}
