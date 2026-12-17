package com.allotech.service;

import com.allotech.dao.DisponibiliteDAO;
import com.allotech.dao.PhotoTravailDAO;
import com.allotech.dao.TechnicienDAO;
import com.allotech.model.Disponibilite;
import com.allotech.model.InvitationDemande;
import com.allotech.model.PhotoTravail;
import com.allotech.model.StatutDemande;
import com.allotech.model.TechnicienProfilInfo;
import com.allotech.model.TypeNotification;
import com.allotech.util.Validator;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Logique metier de l'espace technicien (RF20-RF25, RG9, RG10, RG15).
 */
public class TechnicienService {

    private final TechnicienDAO technicienDAO;
    private final DisponibiliteDAO disponibiliteDAO;
    private final PhotoTravailDAO photoTravailDAO;
    private final NotificationService notificationService;

    public TechnicienService() {
        this(new TechnicienDAO(), new DisponibiliteDAO(), new PhotoTravailDAO(), new NotificationService());
    }

    public TechnicienService(TechnicienDAO technicienDAO, DisponibiliteDAO disponibiliteDAO,
                             PhotoTravailDAO photoTravailDAO, NotificationService notificationService) {
        this.technicienDAO = technicienDAO;
        this.disponibiliteDAO = disponibiliteDAO;
        this.photoTravailDAO = photoTravailDAO;
        this.notificationService = notificationService;
    }

    public TechnicienProfilInfo chargerProfil(int technicienId) {
        return technicienDAO.findProfilById(technicienId)
                .orElseThrow(() -> new IllegalArgumentException("Profil technicien introuvable."));
    }

    public void mettreAJourProfil(int technicienId, String nomComplet, String ville,
                                    String experience, String cv, String photo, String lienLocalisation) {
        if (!Validator.estNonVide(nomComplet) || !Validator.longueurEntre(nomComplet, 2, 100)) {
            throw new IllegalArgumentException("Le nom complet doit contenir entre 2 et 100 caractères.");
        }
        if (!Validator.estNonVide(ville)) {
            throw new IllegalArgumentException("La ville est obligatoire.");
        }
        String lienNettoye = null;
        if (Validator.estNonVide(lienLocalisation)) {
            if (!Validator.estLienGoogleMaps(lienLocalisation)) {
                throw new IllegalArgumentException(
                        "Le lien Google Maps est invalide (ex : https://www.google.com/maps/place/... ou https://maps.app.goo.gl/...).");
            }
            lienNettoye = lienLocalisation.trim();
        }
        String expNettoyee = Validator.estNonVide(experience) ? experience.trim() : null;
        String cvNettoye = Validator.estNonVide(cv) ? cv.trim() : null;
        String photoNettoyee = Validator.estNonVide(photo) ? photo.trim() : null;

        boolean maj = technicienDAO.updateProfilPro(
                technicienId, nomComplet.trim(), ville.trim(), expNettoyee, cvNettoye, photoNettoyee, lienNettoye);
        if (!maj) {
            throw new IllegalArgumentException("Impossible de mettre à jour ce profil technicien.");
        }
    }

    public List<Disponibilite> listerDisponibilites(int technicienId) {
        return disponibiliteDAO.findByTechnicienId(technicienId);
    }

    public Disponibilite ajouterDisponibilite(Disponibilite nouveau) {
        if (nouveau == null || !nouveau.estValide()) {
            throw new IllegalArgumentException("Le créneau est invalide : l'heure de fin doit être après l'heure de début.");
        }
        List<Disponibilite> existants = disponibiliteDAO.findByTechnicienAndJour(
                nouveau.getTechnicienId(), nouveau.getJourSemaine());
        for (Disponibilite existant : existants) {
            if (existant.chevauche(nouveau)) {
                throw new IllegalArgumentException(
                        "Ce créneau chevauche un horaire déjà enregistré pour " + nouveau.getJourSemaine().getLibelle() + ".");
            }
        }
        return disponibiliteDAO.insert(nouveau);
    }

    public void enregistrerTableauHoraires(int technicienId, List<Disponibilite> creneaux) {
        if (technicienId <= 0) {
            throw new IllegalArgumentException("Technicien invalide.");
        }
        if (creneaux != null) {
            for (int i = 0; i < creneaux.size(); i++) {
                Disponibilite d = creneaux.get(i);
                if (!d.estValide()) {
                    throw new IllegalArgumentException(
                            "Horaire invalide pour " + (d.getJourSemaine() != null ? d.getJourSemaine().getLibelle() : "ce jour")
                                    + " : l'heure de fin doit être strictement après l'heure de début.");
                }
                for (int j = i + 1; j < creneaux.size(); j++) {
                    if (d.chevauche(creneaux.get(j))) {
                        throw new IllegalArgumentException(
                                "Deux créneaux se chevauchent pour " + d.getJourSemaine().getLibelle() + ".");
                    }
                }
            }
        }
        disponibiliteDAO.remplacerPourTechnicien(technicienId, creneaux == null ? List.of() : creneaux);
    }

    public boolean supprimerDisponibilite(int id) {
        return disponibiliteDAO.delete(id);
    }

    public List<PhotoTravail> listerPhotosTravaux(int technicienId) {
        return photoTravailDAO.findByTechnicienId(technicienId);
    }

    public PhotoTravail ajouterPhotoTravail(int technicienId, String chemin, String description) {
        if (technicienId <= 0) {
            throw new IllegalArgumentException("Technicien invalide.");
        }
        if (!Validator.estNonVide(chemin)) {
            throw new IllegalArgumentException("Le fichier photo est obligatoire.");
        }
        String desc = Validator.estNonVide(description) ? description.trim() : null;
        return photoTravailDAO.insert(new PhotoTravail(technicienId, chemin.trim(), desc));
    }

    public boolean supprimerPhotoTravail(int photoId, int technicienId) {
        PhotoTravail photo = photoTravailDAO.findById(photoId)
                .orElseThrow(() -> new IllegalArgumentException("Photo introuvable."));
        if (photo.getTechnicienId() != technicienId) {
            throw new IllegalArgumentException("Vous ne pouvez supprimer que vos propres photos.");
        }
        return photoTravailDAO.delete(photoId);
    }

    public int expirerInvitationsEnRetard() {
        LocalDateTime maintenant = LocalDateTime.now();
        List<InvitationDemande> aExpirer = technicienDAO.listerAExpirerAvant(maintenant);
        int nb = technicienDAO.expirerDemandesAvant(maintenant);
        if (nb > 0 && aExpirer != null) {
            for (InvitationDemande inv : aExpirer) {
                notifierSafe(inv.getClientId(), TypeNotification.DEMANDE_EXPIREE,
                        "Votre demande « " + inv.getTitreProbleme() + " » a expiré.", inv.getDemandeId());
                notifierSafe(inv.getTechnicienId(), TypeNotification.DEMANDE_EXPIREE,
                        "L'invitation « " + inv.getTitreProbleme() + " » a expiré.", inv.getDemandeId());
            }
        }
        return nb;
    }

    public List<InvitationDemande> listerInvitations(int technicienId) {
        try {
            expirerInvitationsEnRetard();
        } catch (RuntimeException ignored) {
        }
        return technicienDAO.listerInvitations(technicienId);
    }

    public void accepterInvitation(int demandeId, int technicienId) {
        InvitationDemande inv = technicienDAO.trouverInvitationParId(demandeId)
                .orElseThrow(() -> new IllegalArgumentException("Invitation introuvable."));
        if (inv.getTechnicienId() != technicienId) {
            throw new IllegalArgumentException("Cette invitation ne vous est pas destinée.");
        }
        if (inv.getStatut() != StatutDemande.EN_ATTENTE) {
            throw new IllegalStateException("Seule une invitation en attente peut être acceptée.");
        }
        if (!technicienDAO.accepterInvitation(demandeId, technicienId)) {
            throw new IllegalStateException("Cette invitation n'est plus en attente.");
        }
        notifierSafe(inv.getClientId(), TypeNotification.DEMANDE_ACCEPTEE,
                "Votre demande « " + inv.getTitreProbleme() + " » a été acceptée. Vous pouvez maintenant discuter.", demandeId);
    }

    public void refuserInvitation(int demandeId, int technicienId, String motif) {
        if (!Validator.estNonVide(motif)) {
            throw new IllegalArgumentException("Le motif du refus est obligatoire.");
        }
        InvitationDemande inv = technicienDAO.trouverInvitationParId(demandeId)
                .orElseThrow(() -> new IllegalArgumentException("Invitation introuvable."));
        if (inv.getTechnicienId() != technicienId) {
            throw new IllegalArgumentException("Cette invitation ne vous est pas destinée.");
        }
        if (inv.getStatut() != StatutDemande.EN_ATTENTE) {
            throw new IllegalStateException("Seule une invitation en attente peut être refusée.");
        }
        String motifPropre = motif.trim();
        if (!technicienDAO.refuserInvitation(demandeId, technicienId, motifPropre)) {
            throw new IllegalStateException("Cette invitation n'est plus en attente.");
        }
        notifierSafe(inv.getClientId(), TypeNotification.DEMANDE_REFUSEE,
                "Votre demande « " + inv.getTitreProbleme() + " » a été refusée. Motif : " + motifPropre, demandeId);
    }

    private void notifierSafe(int userId, TypeNotification type, String message, Integer refId) {
        if (notificationService != null && userId > 0) {
            try {
                notificationService.creer(userId, type, message, refId);
            } catch (RuntimeException ignored) {
            }
        }
    }
}
