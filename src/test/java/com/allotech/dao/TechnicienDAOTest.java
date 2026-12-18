package com.allotech.dao;

import com.allotech.model.Technicien;
import com.allotech.util.DatabaseTestSupport;
import com.allotech.util.Validator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TechnicienDAOTest {

    private final TechnicienDAO dao = new TechnicienDAO();

    @BeforeEach
    void init() {
        DatabaseTestSupport.exigerBaseDeDonnees();
    }

    @Test
    void findByIdEtValidationLienGoogleMaps() {
        Technicien hassan = dao.findById(4).orElseThrow();
        assertEquals("Hassan Idrissi", hassan.getNomComplet());
        assertTrue(Validator.estLienGoogleMaps(hassan.getLienLocalisation()));
        assertFalse(Validator.estLienGoogleMaps("http://google.com/maps"));
    }
}
