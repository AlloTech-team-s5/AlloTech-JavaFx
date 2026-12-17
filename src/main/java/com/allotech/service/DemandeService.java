package com.allotech.service;

import com.allotech.dao.DemandeDAO;
import com.allotech.dao.ProblemeDAO;
import com.allotech.model.Demande;
import com.allotech.model.Probleme;
import com.allotech.model.StatutDemande;
import com.allotech.model.TypeNotification;
import com.allotech.util.AppConfig;
import com.allotech.util.Validator;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Logique metier des problemes et demandes de service (RF12-RF15, RF38, RG6-RG8).
 */
public class DemandeService {

    private final ProblemeDAO problemeDAO;
    private final DemandeDAO demandeDAO;
    private final NotificationService notificationService;
    private ScheduledExecutorService expirationScheduler;

    public DemandeService() {
        this(new ProblemeDAO(), new DemandeDAO(), new NotificationService());
    }

    public DemandeService(ProblemeDAO problemeDAO, DemandeDAO demandeDAO, NotificationService notificationService) {
        this.problemeDAO = problemeDAO;
        this.demandeDAO = demandeDAO;
        this.notificationService = notificationService;
    }

    /**
     * Cree ou reutilise le probleme du jour pour ce titre et envoie la demande au technicien (RG6, RG7).
     */
    public Demande envoyerDemande(int clientId, int technicienId, String titreProbleme, String descriptionProbleme) {
        if (clientId <= 0 || technicienId <= 0) {
            throw new IllegalArgumentException("Client ou technicien invalide.");
        }
        if (!Validator.estNonVide(titreProbleme) || !Validator.longueurEntre(titreProbleme, 3, 150)) {
            throw new IllegalArgumentException("Le titre du problème doit contenir entre 3 et 150 caractères.");
        }
        if (!Validator.estNonVide(descriptionProbleme) || !Validator.longueurEntre(descriptionProbleme, 5, 2000)) {
            throw new IllegalArgumentException("Veuillez décrire votre problème (au moins 5 caractères).");
        }

        String titrePropre = titreProbleme.trim();
        String descPropre = descriptionProbleme.trim();
        int limiteJour = getLimiteParProblemeParJour();
        int delaiHeures = getDelaiExpirationHeures();

        Optional<Probleme> existant = problemeDAO.findByClientAndTitreToday(clientId, titrePropre);
        Probleme probleme;
        if (existant.isPresent()) {
            probleme = existant.get();
            if (demandeDAO.existsByProblemeAndTechnicien(probleme.getId(), technicienId)) {
                throw new IllegalArgumentException(
                        "Vous avez déjà envoyé une demande à ce technicien pour le même problème.");
            }
            long dejaEnvoyees = demandeDAO.countDemandesAujourdHuiPourProbleme(probleme.getId());
            if (dejaEnvoyees >= limiteJour) {
                throw new IllegalArgumentException(
                        "Limite atteinte : au plus " + limiteJour + " demandes par jour pour un même problème.");
            }
        } else {
            probleme = problemeDAO.insert(new Probleme(clientId, titrePropre, descPropre));
        }

        Demande demande = new Demande();
        demande.setProblemeId(probleme.getId());
        demande.setTechnicienId(technicienId);
        demande.setStatut(StatutDemande.EN_ATTENTE);
        demande.setDateExpiration(LocalDateTime.now().plusHours(delaiHeures));
        Demande creee = demandeDAO.insert(demande);

        notificationService.envoyer(
                technicienId,
                TypeNotification.NOUVELLE_DEMANDE,
                "Nouvelle demande reçue : « " + titrePropre + " ».",
                creee.getId());

        return demandeDAO.findById(creee.getId()).orElse(creee);
    }

    public int getDemandesRestantesAujourdHui(int clientId, String titreProbleme) {
        int limite = getLimiteParProblemeParJour();
        if (clientId <= 0 || !Validator.estNonVide(titreProbleme)) {
            return limite;
        }
        long utilisees = demandeDAO.countDemandesAujourdHuiPourClientEtTitre(clientId, titreProbleme.trim());
        return (int) Math.max(0, limite - utilisees);
    }

    public int getLimiteParProblemeParJour() {
        try {
            return Math.max(1, AppConfig.getInt("demande.limite.par.probleme.par.jour", 3));
        } catch (IllegalStateException e) {
            return 3;
        }
    }

    public int getDelaiExpirationHeures() {
        try {
            return Math.max(1, AppConfig.getInt("demande.expiration.heures", 48));
        } catch (IllegalStateException e) {
            return 48;
        }
    }

    public List<Demande> listerDemandesClient(int clientId) {
        expirerDemandesEnRetard();
        return demandeDAO.findByClient(clientId);
    }

    public List<Demande> listerDemandesTechnicien(int technicienId) {
        expirerDemandesEnRetard();
        return demandeDAO.findByTechnicien(technicienId);
    }

    public List<Demande> listerDemandesAccepteesClient(int clientId) {
        return demandeDAO.findByClientAcceptees(clientId);
    }

    public List<Demande> listerDemandesAccepteesSansAvis(int clientId) {
        return demandeDAO.findByClientAccepteesSansAvis(clientId);
    }

    /** Annule une demande tant qu'elle est EN_ATTENTE (RF14, RG8). */
    public void annulerDemande(int demandeId, int clientId) {
        Demande d = demandeDAO.findById(demandeId)
                .orElseThrow(() -> new IllegalArgumentException("Demande introuvable."));
        if (d.getClientId() != clientId) {
            throw new IllegalArgumentException("Vous ne pouvez pas annuler la demande d'un autre client.");
        }
        if (d.getStatut() != StatutDemande.EN_ATTENTE) {
            throw new IllegalArgumentException("Impossible d'annuler : le technicien a déjà répondu ou la demande a expiré.");
        }
        demandeDAO.annulerSiEnAttente(demandeId);
    }

    /**
     * Passe en EXPIREE les demandes sans reponse apres D heures et notifie client et technicien (RF38, RG7).
     */
    public int expirerDemandesEnRetard() {
        List<Demande> expirees = demandeDAO.findEnAttenteExpirees();
        if (expirees.isEmpty()) {
            return 0;
        }
        int nb = demandeDAO.expirerToutesEnRetard();
        for (Demande d : expirees) {
            notificationService.envoyer(
                    d.getClientId(),
                    TypeNotification.DEMANDE_EXPIREE,
                    "Votre demande « " + d.getProblemeTitre() + " » a expiré sans réponse.",
                    d.getId());
            notificationService.envoyer(
                    d.getTechnicienId(),
                    TypeNotification.DEMANDE_EXPIREE,
                    "Une invitation (« " + d.getProblemeTitre() + " ») a expiré.",
                    d.getId());
        }
        return nb;
    }

    /** Lance le thread daemon periodique d'expiration automatique (RF38). */
    public synchronized void demarrerExpirationAutomatique() {
        arreterExpirationAutomatique();
        expirationScheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "allotech-expiration-worker");
            t.setDaemon(true);
            return t;
        });
        expirationScheduler.scheduleAtFixedRate(() -> {
            try {
                expirerDemandesEnRetard();
            } catch (RuntimeException ignored) {
            }
        }, 0, 60, TimeUnit.SECONDS);
    }

    public synchronized void arreterExpirationAutomatique() {
        if (expirationScheduler != null) {
            expirationScheduler.shutdownNow();
            expirationScheduler = null;
        }
    }
}
