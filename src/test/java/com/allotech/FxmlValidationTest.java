package com.allotech;

import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;

import javax.xml.parsers.DocumentBuilderFactory;
import java.io.InputStream;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Verifie que tous les ecrans FXML de P1 a P6 existent, sont du XML valide
 * et referencent des controleurs Java existants.
 */
class FxmlValidationTest {

    private static final List<String> VUES = List.of(
            "/fxml/common/connexion.fxml",
            "/fxml/common/inscription.fxml",
            "/fxml/common/statut_technicien.fxml",
            "/fxml/common/parametres_client.fxml",
            "/fxml/common/parametres_technicien.fxml",
            "/fxml/client/client_shell.fxml",
            "/fxml/client/recherche.fxml",
            "/fxml/client/profil_technicien_public.fxml",
            "/fxml/client/messagerie_client.fxml",
            "/fxml/client/avis_client.fxml",
            "/fxml/technicien/technicien_shell.fxml",
            "/fxml/technicien/profil_technicien_pro.fxml",
            "/fxml/technicien/invitations_technicien.fxml",
            "/fxml/technicien/avis_technicien.fxml",
            "/fxml/technicien/abonnement_technicien.fxml",
            "/fxml/admin/admin_shell.fxml",
            "/fxml/admin/admin_dashboard.fxml",
            "/fxml/admin/validation_techniciens.fxml",
            "/fxml/admin/reclamations_admin.fxml",
            "/fxml/admin/utilisateurs_admin.fxml",
            "/fxml/admin/admin_parametres.fxml",
            "/fxml/admin/categories_panel.fxml"
    );

    @Test
    void toutesLesVuesFxmlEtControleursSontValides() throws Exception {
        DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
        dbf.setNamespaceAware(true);

        for (String vue : VUES) {
            try (InputStream is = FxmlValidationTest.class.getResourceAsStream(vue)) {
                assertNotNull(is, "FXML manquant : " + vue);
                Document doc = dbf.newDocumentBuilder().parse(is);
                String controller = doc.getDocumentElement().getAttribute("fx:controller");
                assertNotNull(controller, "fx:controller manquant dans " + vue);
                assertFalse(controller.isBlank(), "fx:controller vide dans " + vue);
                Class.forName(controller);
            }
        }
        assertNotNull(FxmlValidationTest.class.getResource("/css/allotech.css"));
    }
}
