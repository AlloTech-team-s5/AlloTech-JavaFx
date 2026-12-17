package com.allotech.dao;

import com.allotech.model.Message;
import com.allotech.util.DatabaseTestSupport;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MessageDAOTest {

    private final MessageDAO dao = new MessageDAO();

    @BeforeEach
    void init() {
        DatabaseTestSupport.exigerBaseDeDonnees();
    }

    @Test
    void litMessagesPrechargesDeLaConversation1() {
        List<Message> messages = dao.findByConversation(1);
        assertTrue(messages.size() >= 2);
        assertNotNull(messages.get(0).getExpediteurNom());
    }
}
