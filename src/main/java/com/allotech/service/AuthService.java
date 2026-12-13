package com.allotech.service;

import com.allotech.dao.CategorieDAO;
import com.allotech.dao.UtilisateurDAO;
import com.allotech.model.Categorie;
import com.allotech.model.Client;
import com.allotech.model.Role;
import com.allotech.model.StatutCompte;
import com.allotech.model.Technicien;
import com.allotech.model.Utilisateur;
import com.allotech.util.AppConfig;
import com.allotech.util.Validator;
import org.mindrot.jbcrypt.BCrypt;

import java.util.Optional;

/**
 * Service d'authentification et de gestion des comptes (RF1 a RF7, RG1, RG2, RG3, RG18).
 */
public class AuthService {

    private static final int MOT_DE_PASSE_MIN = 8;
    private static final int SOUMISSIONS_MAX_DEFAUT = 3;

    private final UtilisateurDAO utilisateurDAO;
    private final CategorieDAO categorieDAO;

    public AuthService() {
        this(new UtilisateurDAO(), new CategorieDAO());
    }

    public AuthService(UtilisateurDAO utilisateurDAO, CategorieDAO categorieDAO) {
        this.utilisateurDAO = utilisateurDAO;
        this.categorieDAO = categorieDAO;
    }

    public Utilisateur connecter(String email, String motDePasse) {
        if (!Validator.estNonVide(email) || !Validator.estNonVide(motDePasse)) {
            throw new IllegalArgumentException("Veuillez saisir votre adresse e-mail et votre mot de passe.");
        }

        Optional<Utilisateur> trouve = utilisateurDAO.findByEmail(email.trim());
        if (trouve.isEmpty()) {
            throw new IllegalArgumentException("E-mail ou mot de passe incorrect.");
        }

        Utilisateur utilisateur = trouve.get();
        if (!BCrypt.checkpw(motDePasse, utilisateur.getMotDePasse())) {
            throw new IllegalArgumentException("E-mail ou mot de passe incorrect.");
        }

        Session.setUtilisateur(utilisateur);
        return utilisateur;
    }

    public Client inscrireClient(String nomComplet, String email, String telephone,
                                 String ville, String adresse,
                                 String motDePasse, String confirmationMdp) {
        verifierChampsCommuns(nomComplet, email, telephone, ville, motDePasse, confirmationMdp);

        String emailPropre = email.trim();
        if (utilisateurDAO.emailExiste(emailPropre)) {
            throw new IllegalArgumentException("Un compte existe déjà avec cette adresse e-mail.");
        }

        Client client = new Client();
        client.setNomComplet(nomComplet.trim());
        client.setEmail(emailPropre);
        client.setTelephone(telephone.trim());
        client.setVille(ville.trim());
        client.setAdresse(Validator.estNonVide(adresse) ? adresse.trim() : null);
        client.setMotDePasse(BCrypt.hashpw(motDePasse, BCrypt.gensalt()));
        return utilisateurDAO.insertClient(client);
    }

    public Technicien inscrireTechnicien(String nomComplet, String email, String telephone,
                                         String ville, int categorieId, String cin,
                                         String photoCin, String cv, String photoProfil,
                                         String experience, String motDePasse, String confirmationMdp) {
        verifierChampsCommuns(nomComplet, email, telephone, ville, motDePasse, confirmationMdp);

        if (categorieId <= 0) {
            throw new IllegalArgumentException("Veuillez sélectionner une catégorie de métier.");
        }
        Optional<Categorie> categorie = categorieDAO.findById(categorieId);
        if (categorie.isEmpty() || !categorie.get().isActif()) {
            throw new IllegalArgumentException("La catégorie choisie est invalide ou désactivée.");
        }
        if (!Validator.estNonVide(cin) || !Validator.longueurEntre(cin, 4, 20)) {
            throw new IllegalArgumentException("Le numéro de CIN est obligatoire (4 à 20 caractères).");
        }
        if (!Validator.estNonVide(photoCin)) {
            throw new IllegalArgumentException("La photo de la CIN est obligatoire pour la vérification.");
        }

        String emailPropre = email.trim();
        String cinPropre = cin.trim().toUpperCase();
        if (utilisateurDAO.emailExiste(emailPropre)) {
            throw new IllegalArgumentException("Un compte existe déjà avec cette adresse e-mail.");
        }
        if (utilisateurDAO.cinExiste(cinPropre)) {
            throw new IllegalArgumentException("Ce numéro de CIN est déjà enregistré.");
        }

        Technicien tech = new Technicien();
        tech.setNomComplet(nomComplet.trim());
        tech.setEmail(emailPropre);
        tech.setTelephone(telephone.trim());
        tech.setVille(ville.trim());
        tech.setPhoto(Validator.estNonVide(photoProfil) ? photoProfil.trim() : null);
        tech.setCategorieId(categorieId);
        tech.setCin(cinPropre);
        tech.setPhotoCin(photoCin.trim());
        tech.setCv(Validator.estNonVide(cv) ? cv.trim() : null);
        tech.setExperience(Validator.estNonVide(experience) ? experience.trim() : null);
        tech.setMotDePasse(BCrypt.hashpw(motDePasse, BCrypt.gensalt()));

        return utilisateurDAO.insertTechnicien(tech);
    }

    public Technicien renvoyerDossierTechnicien(int technicienId, int categorieId, String photoCin,
                                                 String cv, String photoProfil, String experience) {
        Utilisateur u = utilisateurDAO.findById(technicienId)
                .orElseThrow(() -> new IllegalArgumentException("Compte technicien introuvable."));
        if (!(u instanceof Technicien tech)) {
            throw new IllegalArgumentException("Ce compte n'est pas un compte technicien.");
        }
        if (tech.getStatutCompte() != StatutCompte.REFUSE) {
            throw new IllegalArgumentException("Seul un dossier refusé pour modification peut être renvoyé.");
        }

        int maxSoumissions = getMaxSoumissions();
        if (tech.getNombreSoumissions() >= maxSoumissions) {
            throw new IllegalArgumentException(
                    "Nombre maximal de soumissions atteint (" + maxSoumissions + ").");
        }

        if (categorieId <= 0) {
            throw new IllegalArgumentException("Veuillez sélectionner une catégorie de métier.");
        }
        if (!Validator.estNonVide(photoCin)) {
            throw new IllegalArgumentException("La photo de la CIN est obligatoire.");
        }

        tech.setCategorieId(categorieId);
        tech.setPhotoCin(photoCin.trim());
        tech.setCv(Validator.estNonVide(cv) ? cv.trim() : null);
        if (Validator.estNonVide(photoProfil)) {
            tech.setPhoto(photoProfil.trim());
        }
        tech.setExperience(Validator.estNonVide(experience) ? experience.trim() : null);

        utilisateurDAO.resoumettreDossierTechnicien(tech);
        tech.setStatutCompte(StatutCompte.EN_ATTENTE);
        tech.setMotifRefus(null);
        tech.setNombreSoumissions(tech.getNombreSoumissions() + 1);

        if (Session.getUtilisateur() != null && Session.getUtilisateur().getId() == tech.getId()) {
            Session.setUtilisateur(tech);
        }
        return tech;
    }

    public int getMaxSoumissions() {
        try {
            return AppConfig.getInt("technicien.soumissions.max", SOUMISSIONS_MAX_DEFAUT);
        } catch (IllegalStateException e) {
            return SOUMISSIONS_MAX_DEFAUT;
        }
    }

    public Utilisateur modifierProfil(int utilisateurId, String nomComplet, String telephone,
                                      String ville, String adresse, String photo) {
        Utilisateur u = utilisateurDAO.findById(utilisateurId)
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur introuvable."));

        if (!Validator.estNonVide(nomComplet) || !Validator.longueurEntre(nomComplet, 2, 100)) {
            throw new IllegalArgumentException("Le nom complet doit contenir entre 2 et 100 caractères.");
        }
        if (!Validator.estTelephoneValide(telephone)) {
            throw new IllegalArgumentException("Numéro de téléphone marocain invalide.");
        }
        if (!Validator.estNonVide(ville)) {
            throw new IllegalArgumentException("La ville est obligatoire.");
        }

        u.setNomComplet(nomComplet.trim());
        u.setTelephone(telephone.trim());
        u.setVille(ville.trim());
        if (Validator.estNonVide(photo)) {
            u.setPhoto(photo.trim());
        }
        if (u instanceof Client client) {
            client.setAdresse(Validator.estNonVide(adresse) ? adresse.trim() : null);
        }

        utilisateurDAO.updateProfil(u);
        if (Session.getUtilisateur() != null && Session.getUtilisateur().getId() == u.getId()) {
            Session.setUtilisateur(u);
        }
        return u;
    }

    public void changerMotDePasse(int utilisateurId, String ancienMotDePasse,
                                  String nouveauMotDePasse, String confirmation) {
        Utilisateur u = utilisateurDAO.findById(utilisateurId)
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur introuvable."));

        if (!Validator.estNonVide(ancienMotDePasse) || !BCrypt.checkpw(ancienMotDePasse, u.getMotDePasse())) {
            throw new IllegalArgumentException("L'ancien mot de passe est incorrect.");
        }
        verifierMotDePasse(nouveauMotDePasse, confirmation);

        String hash = BCrypt.hashpw(nouveauMotDePasse, BCrypt.gensalt());
        utilisateurDAO.updateMotDePasse(utilisateurId, hash);
        u.setMotDePasse(hash);
        if (Session.getUtilisateur() != null && Session.getUtilisateur().getId() == u.getId()) {
            Session.setUtilisateur(u);
        }
    }

    public void supprimerCompteClient(int clientId, String motDePasse) {
        Utilisateur u = utilisateurDAO.findById(clientId)
                .orElseThrow(() -> new IllegalArgumentException("Compte introuvable."));
        if (u.getRole() != Role.CLIENT) {
            throw new IllegalArgumentException("Seul un compte client peut être supprimé ici.");
        }
        if (!Validator.estNonVide(motDePasse) || !BCrypt.checkpw(motDePasse, u.getMotDePasse())) {
            throw new IllegalArgumentException("Mot de passe incorrect.");
        }
        utilisateurDAO.delete(clientId);
        if (Session.getUtilisateur() != null && Session.getUtilisateur().getId() == clientId) {
            Session.deconnecter();
        }
    }

    private static void verifierChampsCommuns(String nomComplet, String email, String telephone,
                                              String ville, String motDePasse, String confirmationMdp) {
        if (!Validator.estNonVide(nomComplet) || !Validator.longueurEntre(nomComplet, 2, 100)) {
            throw new IllegalArgumentException("Le nom complet doit contenir entre 2 et 100 caractères.");
        }
        if (!Validator.estEmailValide(email)) {
            throw new IllegalArgumentException("L'adresse e-mail n'est pas valide.");
        }
        if (!Validator.estTelephoneValide(telephone)) {
            throw new IllegalArgumentException("Numéro de téléphone marocain invalide (ex : 0612345678).");
        }
        if (!Validator.estNonVide(ville)) {
            throw new IllegalArgumentException("La ville est obligatoire.");
        }
        verifierMotDePasse(motDePasse, confirmationMdp);
    }

    private static void verifierMotDePasse(String motDePasse, String confirmation) {
        if (!Validator.estNonVide(motDePasse) || motDePasse.length() < MOT_DE_PASSE_MIN) {
            throw new IllegalArgumentException(
                    "Le mot de passe doit contenir au moins " + MOT_DE_PASSE_MIN + " caractères.");
        }
        if (!motDePasse.equals(confirmation)) {
            throw new IllegalArgumentException("Les mots de passe ne correspondent pas.");
        }
    }
}
