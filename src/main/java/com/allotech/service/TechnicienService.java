package com.allotech.service;

import com.allotech.dao.BaseDAO;
import com.allotech.dao.DisponibiliteDAO;
import com.allotech.dao.PhotoTravailDAO;
import com.allotech.dao.TechnicienDAO;
import com.allotech.model.Disponibilite;
import com.allotech.model.PhotoTravail;
import com.allotech.model.StatutDemande;
import com.allotech.model.Technicien;
import com.allotech.model.TypeNotification;
import com.allotech.util.FileStorageUtil;
import com.allotech.util.Validator;

import java.util.List;

/**
 * Logique metier de l'espace Technicien (RF20-RF26, RG9, RG10, RG15).
 */
public class TechnicienService {

    private final TechnicienDAO technicienDAO;
    private final DisponibiliteDAO disponibiliteDAO;
    private final PhotoTravailDAO photoDAO;
    private final NotificationService notificationService;
    private final InvitationDecisionDAO decisionDAO = new InvitationDecisionDAO();

    public TechnicienService() {
        this(new TechnicienDAO(), new DisponibiliteDAO(), new PhotoTravailDAO(), new NotificationService());
    }

    public TechnicienService(TechnicienDAO technicienDAO, DisponibiliteDAO disponibiliteDAO,
                             PhotoTravailDAO photoDAO, NotificationService notificationService) {
        this.technicienDAO = technicienDAO;
        this.disponibiliteDAO = disponibiliteDAO;
        this.photoDAO = photoDAO;
        this.notificationService = notificationService;
    }

    public Technicien chargerProfil(int technicienId) {
        return technicienDAO.findById(technicienId)
                .orElseThrow(() -> new IllegalArgumentException("Profil technicien introuvable."));
    }

    public Technicien enregistrerProfilEtHoraires(int technicienId, String nomComplet, String ville,
                                                  String experience, String cv, String lienLocalisation,
                                                  String photo, List<Disponibilite> horaires) {
        if (!Validator.estNonVide(nomComplet) || !Validator.longueurEntre(nomComplet, 2, 100)) {
            throw new IllegalArgumentException("Le nom complet est obligatoire (2 à 100 caractères).");
        }
        if (!Validator.estNonVide(ville)) {
            throw new IllegalArgumentException("La ville est obligatoire.");
        }
        if (Validator.estNonVide(lienLocalisation) && !Validator.estLienGoogleMaps(lienLocalisation)) {
            throw new IllegalArgumentException(
                    "Le lien de localisation doit être une URL Google Maps valide en HTTPS (ex : https://www.google.com/maps/place/Agadir).");
        }

        if (horaires != null) {
            for (int i = 0; i < horaires.size(); i++) {
                Disponibilite a = horaires.get(i);
                if (a.getHeureDebut() == null || a.getHeureFin() == null || !a.getHeureFin().isAfter(a.getHeureDebut())) {
                    throw new IllegalArgumentException(
                            "Horaire invalide pour " + a.getJourSemaine().getLibelle() + " : l'heure de fin doit dépasser l'heure de début.");
                }
                for (int j = i + 1; j < horaires.size(); j++) {
                    if (a.chevauche(horaires.get(j))) {
                        throw new IllegalArgumentException(
                                "Chevauchement d'horaires détecté pour " + a.getJourSemaine().getLibelle() + ".");
                    }
                }
            }
        }

        technicienDAO.updateProfilProfessionnel(
                technicienId, nomComplet.trim(), ville.trim(),
                experience == null ? "" : experience.trim(),
                cv,
                Validator.estNonVide(lienLocalisation) ? lienLocalisation.trim() : null,
                photo);

        if (horaires != null) {
            disponibiliteDAO.remplacerHorairesTechnicien(technicienId, horaires);
        }
        return chargerProfil(technicienId);
    }

    public List<Disponibilite> listerDisponibilites(int technicienId) {
        return disponibiliteDAO.findByTechnicien(technicienId);
    }

    public List<PhotoTravail> listerPhotos(int technicienId) {
        return photoDAO.findByTechnicien(technicienId);
    }

    public PhotoTravail ajouterPhotoTravail(int technicienId, String chemin, String description) {
        if (!Validator.estNonVide(chemin)) {
            throw new IllegalArgumentException("Veuillez choisir une image valide.");
        }
        String desc = Validator.estNonVide(description) ? description.trim() : "Réalisation";
        return photoDAO.insert(new PhotoTravail(technicienId, chemin, desc));
    }

    public void supprimerPhotoTravail(int photoId) {
        photoDAO.findById(photoId).ifPresent(p -> {
            photoDAO.delete(photoId);
            FileStorageUtil.supprimerFichier(p.getChemin());
        });
    }

    // ------------------------------------------------------------------ INVITATIONS (RF23-RF25, RG9, RG10)

    /**
     * Accepte une demande EN_ATTENTE, ouvre la conversation client/technicien (RG10) et notifie le client.
     */
    public int accepterDemande(int demandeId, int technicienId) {
        DemandeInfo info = decisionDAO.trouverDemande(demandeId)
                .orElseThrow(() -> new IllegalArgumentException("Demande introuvable."));
        if (info.technicienId != technicienId) {
            throw new IllegalArgumentException("Cette invitation ne vous est pas destinée.");
        }
        if (info.statut != StatutDemande.EN_ATTENTE) {
            throw new IllegalArgumentException("Cette demande n'est plus en attente.");
        }
        int convId = decisionDAO.accepterEtCreerConversation(demandeId);
        notificationService.envoyer(
                info.clientId,
                TypeNotification.DEMANDE_ACCEPTEE,
                "Votre demande « " + info.titre + " » a été acceptée ! La messagerie est ouverte.",
                demandeId);
        return convId;
    }

    /**
     * Refuse une demande EN_ATTENTE avec un motif obligatoire (RG9) et notifie le client.
     */
    public void refuserDemande(int demandeId, int technicienId, String motif) {
        if (!Validator.estNonVide(motif)) {
            throw new IllegalArgumentException("Un motif de refus est obligatoire (RG9).");
        }
        DemandeInfo info = decisionDAO.trouverDemande(demandeId)
                .orElseThrow(() -> new IllegalArgumentException("Demande introuvable."));
        if (info.technicienId != technicienId) {
            throw new IllegalArgumentException("Cette invitation ne vous est pas destinée.");
        }
        if (info.statut != StatutDemande.EN_ATTENTE) {
            throw new IllegalArgumentException("Cette demande n'est plus en attente.");
        }
        decisionDAO.refuser(demandeId, motif.trim());
        notificationService.envoyer(
                info.clientId,
                TypeNotification.DEMANDE_REFUSEE,
                "Votre demande « " + info.titre + " » a été refusée : " + motif.trim(),
                demandeId);
    }

    /** DAO interne transactionnel pour eviter le couplage direct avec P5/P3. */
    private static class InvitationDecisionDAO extends BaseDAO {
        InvitationDecisionDAO() {
            super("les invitations");
        }

        java.util.Optional<DemandeInfo> trouverDemande(int demandeId) {
            return queryOne(
                    "SELECT d.id, d.technicien_id, d.statut, p.client_id, p.titre "
                            + "FROM demande d JOIN probleme p ON d.probleme_id = p.id WHERE d.id = ?",
                    rs -> new DemandeInfo(
                            rs.getInt("id"),
                            rs.getInt("technicien_id"),
                            rs.getInt("client_id"),
                            getEnum(rs, "statut", StatutDemande.class),
                            rs.getString("titre")
                    ), demandeId);
        }

        int accepterEtCreerConversation(int demandeId) {
            return inTransaction(cnx -> {
                executeUpdate(cnx,
                        "UPDATE demande SET statut = 'ACCEPTEE', date_reponse = NOW(), motif_refus = NULL WHERE id = ?",
                        demandeId);
                Integer existante = queryOne(cnx,
                        "SELECT id FROM conversation WHERE demande_id = ?",
                        rs -> rs.getInt("id"), demandeId).orElse(null);
                if (existante != null) {
                    return existante;
                }
                return executeInsert(cnx, "INSERT INTO conversation (demande_id) VALUES (?)", demandeId);
            });
        }

        void refuser(int demandeId, String motif) {
            executeUpdate(
                    "UPDATE demande SET statut = 'REFUSEE', motif_refus = ?, date_reponse = NOW() WHERE id = ?",
                    motif, demandeId);
        }
    }

    private record DemandeInfo(int id, int technicienId, int clientId, StatutDemande statut, String titre) {}
}
