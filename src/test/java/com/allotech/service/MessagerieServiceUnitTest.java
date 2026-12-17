package com.allotech.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

class MessagerieServiceUnitTest {

    @Test
    void validationMessagesEtMontantsOffre() {
        MessagerieService service = new MessagerieService(null, null, null, null);
        assertThrows(IllegalArgumentException.class, () -> service.envoyerMessage(0, 1, "Bonjour"));
        assertThrows(IllegalArgumentException.class, () -> service.envoyerMessage(1, 0, "Bonjour"));
        assertThrows(IllegalArgumentException.class, () -> service.envoyerMessage(1, 1, "   "));

        assertThrows(IllegalArgumentException.class, () -> service.proposerOffre(0, 100));
        assertThrows(IllegalArgumentException.class, () -> service.proposerOffre(1, 0));
        assertThrows(IllegalArgumentException.class, () -> service.proposerOffre(1, -50));
    }
}
