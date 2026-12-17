package com.allotech.dao;

import com.allotech.model.Categorie;
import com.allotech.model.PhotoTravail;
import com.allotech.model.Role;
import com.allotech.model.StatutCompte;
import com.allotech.model.StatutDemande;
import com.allotech.model.TechnicienProfilInfo;
import com.allotech.util.DBConnection;
import com.allotech.util.DatabaseTestSupport;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TechnicienDAOTest {

    private final TechnicienDAO techDAO = new TechnicienDAO();
    private final PhotoTravailDAO photoDAO = new PhotoTravailDAO();
    private final CategorieDAO catDAO = new CategorieDAO();

    private int catId;
    private int techId;
    private int clientId;

    @BeforeEach
    void avant() {
        DatabaseTestSupport.exigerBaseDeDonnees();
        Categorie c = catDAO.insert(new Categorie("CatTech_" + System.nanoTime()));
        catId = c.getId();
        techId = TestData.creerTechnicien(catId);
        clientId = TestData.creerUtilisateur(Role.CLIENT, StatutCompte.APPROUVE);
    }

    @AfterEach
    void nettoyer() {
        if (clientId > 0) {
            TestData.supprimerUtilisateur(clientId);
        }
        if (techId > 0) {
            TestData.supprimerUtilisateur(techId);
        }
        if (catId > 0) {
            TestData.supprimerCategorie(catId);
        }
    }

    @Test
    void miseAJourProfilLienGoogleMapsEtGaleriePhotos() {
        boolean ok = techDAO.updateProfilPro(
                techId,
                "Hassan Pro",
                "Agadir",
                "9 ans plomberie",
                "uploads/cv/hassan.pdf",
                "uploads/photos/hassan.jpg",
                "https://www.google.com/maps/place/Agadir"
        );
        assertTrue(ok);

        TechnicienProfilInfo profil = techDAO.findProfilById(techId).orElseThrow();
        assertEquals("Hassan Pro", profil.getNomComplet());
        assertEquals("https://www.google.com/maps/place/Agadir", profil.getLienLocalisation());

        PhotoTravail photo = photoDAO.insert(new PhotoTravail(techId, "uploads/travaux/salle_bain.jpg", "Rénovation salle de bain"));
        assertTrue(photo.getId() > 0);
        assertEquals(1, photoDAO.findByTechnicienId(techId).size());
        assertTrue(photoDAO.delete(photo.getId()));
    }

    @Test
    void accepterInvitationCreeConversationEtRefuserEnregistreMotif() throws Exception {
        int dem1 = creerDemandeEnAttente("Fuite lavabo");
        int dem2 = creerDemandeEnAttente("Chauffe-eau");

        assertTrue(techDAO.accepterInvitation(dem1, techId));
        assertEquals(StatutDemande.ACCEPTEE, techDAO.trouverInvitationParId(dem1).orElseThrow().getStatut());

        try (Connection cnx = DBConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement("SELECT COUNT(*) FROM conversation WHERE demande_id = ?")) {
            ps.setInt(1, dem1);
            try (ResultSet rs = ps.executeQuery()) {
                assertTrue(rs.next());
                assertEquals(1, rs.getInt(1));
            }
        }

        assertTrue(techDAO.refuserInvitation(dem2, techId, "Trop loin"));
        assertEquals(StatutDemande.REFUSEE, techDAO.trouverInvitationParId(dem2).orElseThrow().getStatut());
        assertEquals("Trop loin", techDAO.trouverInvitationParId(dem2).orElseThrow().getMotifRefus());
    }

    private int creerDemandeEnAttente(String titre) throws Exception {
        try (Connection cnx = DBConnection.getConnection()) {
            int probId;
            try (PreparedStatement p1 = cnx.prepareStatement(
                    "INSERT INTO probleme (client_id, titre, description) VALUES (?, ?, 'Desc')",
                    Statement.RETURN_GENERATED_KEYS)) {
                p1.setInt(1, clientId);
                p1.setString(2, titre);
                p1.executeUpdate();
                try (ResultSet rs = p1.getGeneratedKeys()) {
                    rs.next();
                    probId = rs.getInt(1);
                }
            }
            try (PreparedStatement p2 = cnx.prepareStatement(
                    "INSERT INTO demande (probleme_id, technicien_id, date_expiration, statut) VALUES (?, ?, ?, 'EN_ATTENTE')",
                    Statement.RETURN_GENERATED_KEYS)) {
                p2.setInt(1, probId);
                p2.setInt(2, techId);
                p2.setObject(3, LocalDateTime.now().plusHours(48));
                p2.executeUpdate();
                try (ResultSet rs = p2.getGeneratedKeys()) {
                    rs.next();
                    return rs.getInt(1);
                }
            }
        }
    }
}
