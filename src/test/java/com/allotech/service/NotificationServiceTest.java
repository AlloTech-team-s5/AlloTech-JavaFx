package com.allotech.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.allotech.dao.NotificationDAO;
import com.allotech.model.Notification;
import com.allotech.model.TypeNotification;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

class NotificationServiceTest {

    private static class FakeNotificationDAO extends NotificationDAO {
        final List<Notification> store = new ArrayList<>();
        int seq = 0;

        @Override
        public Notification insert(Notification n) {
            n.setId(++seq);
            store.add(n);
            return n;
        }

        @Override
        public List<Integer> findAdminIds() {
            return List.of(1, 2);
        }

        @Override
        public long countNonLues(int utilisateurId) {
            return store.stream().filter(n -> n.getUtilisateurId() == utilisateurId && !n.isLu()).count();
        }
    }

    @Test
    void creerValideLesArgumentsEtTronqueUnMessageLong() {
        FakeNotificationDAO dao = new FakeNotificationDAO();
        NotificationService service = new NotificationService(dao);

        assertThrows(IllegalArgumentException.class,
                () -> service.creer(0, TypeNotification.NOUVEL_AVIS, "ok", null));
        assertThrows(IllegalArgumentException.class,
                () -> service.creer(1, null, "ok", null));
        assertThrows(IllegalArgumentException.class,
                () -> service.creer(1, TypeNotification.NOUVEL_AVIS, "   ", null));

        Notification n = service.creer(5, TypeNotification.NOUVEL_AVIS, "x".repeat(600), 99);
        assertEquals(500, n.getMessage().length());
        assertTrue(n.getMessage().endsWith("..."));
        assertEquals(1, service.compterNonLues(5));
    }

    @Test
    void notifierAdminsEnvoieATousLesAdminsActifs() {
        FakeNotificationDAO dao = new FakeNotificationDAO();
        NotificationService service = new NotificationService(dao);

        service.notifierAdmins(TypeNotification.SIGNALEMENT, "Nouveau signalement client", 42);
        assertEquals(2, dao.store.size());
        assertEquals(1, dao.store.get(0).getUtilisateurId());
        assertEquals(2, dao.store.get(1).getUtilisateurId());
    }
}
