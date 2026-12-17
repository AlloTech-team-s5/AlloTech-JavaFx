package com.allotech.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.allotech.model.Notification;
import com.allotech.model.Role;
import com.allotech.model.StatutCompte;
import com.allotech.model.TypeNotification;
import com.allotech.util.DatabaseTestSupport;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class NotificationDAOTest {

    private final NotificationDAO dao = new NotificationDAO();
    private int userId;

    @BeforeEach
    void avant() {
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
    void crudEtComptageNonLues() {
        Notification n1 = dao.insert(new Notification(userId, TypeNotification.DEMANDE_ACCEPTEE, "Demande acceptee", 10));
        Notification n2 = dao.insert(new Notification(userId, TypeNotification.NOUVELLE_OFFRE, "Offre 250 DH", 11));

        assertTrue(n1.getId() > 0);
        assertEquals(2, dao.countNonLues(userId));

        List<Notification> liste = dao.findByUtilisateurId(userId);
        assertEquals(2, liste.size());

        assertTrue(dao.marquerCommeLue(n1.getId()));
        assertEquals(1, dao.countNonLues(userId));
        assertTrue(dao.findById(n1.getId()).orElseThrow().isLu());
        assertFalse(dao.findById(n2.getId()).orElseThrow().isLu());

        assertEquals(1, dao.marquerToutesCommeLues(userId));
        assertEquals(0, dao.countNonLues(userId));

        assertTrue(dao.delete(n1.getId()));
        assertTrue(dao.findById(n1.getId()).isEmpty());
    }
}
