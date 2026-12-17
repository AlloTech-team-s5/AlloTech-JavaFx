package com.allotech.service;

import com.allotech.dao.UtilisateurDAO;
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
 * Logique metier d'authentification, inscription, resoumission de dossier technicien
 * et gestion du compte (RF1-RF7, RG1-RG3, RG16, RG18).
 */
public class AuthService {

    private final UtilisateurDAO dao;

    public AuthService() {
        this(new UtilisateurDAO());
    }

    public AuthService(UtilisateurDAO dao) {
        this.dao = dao;
    }

    // ------------------------------------------------------------------ CONNEXION (RF1)

    public Utilisateur connecter(String email, String motDePasse) {
        if (!Validator.estEmailValide(email)) {
            throw new IllegalArgumentException("Veuillez saisir une adresse e-mail valide.");
        }
        if (!Validator.estNonVide(motDePasse)) {
            throw new IllegalArgumentException("Veuillez saisir votre mot de passe.");
        }

        Utilisateur u = dao.findByEmail(email.trim())
                .orElseThrow(() -> new IllegalArgumentException("E-mail ou mot de passe incorrect."));

        boolean motDePasseOk;
        try {
            motDePasseOk = BCrypt.checkpw(motDePasse, u.getMotDePasse());
        } catch (IllegalArgumentException e) {
            motDePasseOk = false;
        }
        if (!motDePasseOk) {
            throw new IllegalArgumentException("E-mail ou mot de passe incorrect.");
        }

        // RG13 : Un compte client suspendu ne peut plus se connecter.
        // Un technicien suspendu/en attente/refuse voit l'ecran de statut (RF4).
        if (u.getRole() == Role.CLIENT && u.getStatutCompte() == StatutCompte.SUSPENDU) {
            throw new IllegalArgumentException("Votre compte est suspendu. Contactez l'administrateur.");
        }
        if (u.getRole() == Role.ADMIN && u.getStatutCompte() == StatutCompte.SUSPENDU) {
            throw new IllegalArgumentException("Ce compte administrateur est suspendu.");
        }

        if (u.getRole() == Role.TECHNICIEN) {
            return dao.findTechnicienCompletById(u.getId()).<Utilisateur>map(t -> t).orElse(u);
        }
        if (u.getRole() == Role.CLIENT) {
            return dao.findClientById(u.getId()).<Utilisateur>map(c -> c).orElse(u);
        }
        return u;
    }

    // ------------------------------------------------------------------ INSCRIPTION CLIENT (RF2)

    public Client inscrireClient(String nomComplet, String email, String telephone,
                                 String ville, String adresse, String motDePasse, String photo) {
        validerChampsCommuns(nomComplet, email, telephone, ville, motDePasse);
        String emailPropre = email.trim().toLowerCase();

        if (dao.existsByEmail(emailPropre)) {
            throw new IllegalArgumentException("Cette adresse e-mail est déjà utilisée.");
        }

        Client c = new Client();
        c.setNomComplet(nomComplet.trim());
        c.setEmail(emailPropre);
        c.setTelephone(telephone.trim());
        c.setVille(ville.trim());
        c.setAdresse(adresse == null ? "" : adresse.trim());
        c.setPhoto(photo);
        c.setMotDePasse(BCrypt.hashpw(motDePasse, BCrypt.gensalt()));
        return dao.inscrireClientTransaction(c);
    }

    // ------------------------------------------------------------------ INSCRIPTION TECHNICIEN (RF3, RG2, RG18)

    public Technicien inscrireTechnicien(String nomComplet, String email, String telephone,
                                         String ville, int categorieId, String experience,
                                         String cin, String photoCin, String cv,
                                         String photo, String motDePasse) {
        validerChampsCommuns(nomComplet, email, telephone, ville, motDePasse);
        if (categorieId <= 0) {
            throw new IllegalArgumentException("Veuillez choisir une catégorie de métier.");
        }
        if (!Validator.estNonVide(cin) || !Validator.longueurEntre(cin, 4, 20)) {
            throw new IllegalArgumentException("Le numéro de CIN est obligatoire (4 à 20 caractères).");
        }
        if (!Validator.estNonVide(photoCin)) {
            throw new IllegalArgumentException("La photo de la CIN est obligatoire pour la vérification.");
        }
        if (!Validator.estNonVide(cv)) {
            throw new IllegalArgumentException("Le CV est obligatoire pour déposer votre dossier.");
        }

        String emailPropre = email.trim().toLowerCase();
        String cinPropre = cin.trim().toUpperCase();

        if (dao.isEmailOuCinRefuseDefinitif(emailPropre, cinPropre)) {
            throw new IllegalArgumentException(
                    "Inscription impossible : cet e-mail ou cette CIN a fait l'objet d'un refus définitif.");
        }
        if (dao.existsByEmail(emailPropre)) {
            throw new IllegalArgumentException("Cette adresse e-mail est déjà utilisée.");
        }
        if (dao.existsByCin(cinPropre)) {
            throw new IllegalArgumentException("Ce numéro de CIN est déjà enregistré.");
        }

        Technicien t = new Technicien();
        t.setNomComplet(nomComplet.trim());
        t.setEmail(emailPropre);
        t.setTelephone(telephone.trim());
        t.setVille(ville.trim());
        t.setCategorieId(categorieId);
        t.setExperience(experience == null ? "" : experience.trim());
        t.setCin(cinPropre);
        t.setPhotoCin(photoCin);
        t.setCv(cv);
        t.setPhoto(photo);
        t.setMotDePasse(BCrypt.hashpw(motDePasse, BCrypt.gensalt()));
        return dao.inscrireTechnicienTransaction(t);
    }

    // ------------------------------------------------------------------ RENVOI DOSSIER (RF5, RG3, RG18)

    public Technicien renvoyerDossierTechnicien(int technicienId, String nouveauCv,
                                                String nouvellePhoto, String nouvelleCin) {
        Technicien tech = dao.findTechnicienCompletById(technicienId)
                .orElseThrow(() -> new IllegalArgumentException("Technicien introuvable."));

        if (tech.getStatutCompte() != StatutCompte.REFUSE) {
            throw new IllegalArgumentException("Seul un dossier refusé pour modification peut être renvoyé.");
        }

        int maxSoumissions = AppConfig.getInt("technicien.soumissions.max", 3);
        if (tech.getNombreSoumissions() >= maxSoumissions) {
            throw new IllegalArgumentException(
                    "Nombre maximal de soumissions (" + maxSoumissions + ") atteint : aucun renvoi possible.");
        }

        if (!Validator.estNonVide(nouveauCv) && !Validator.estNonVide(nouvellePhoto)
                && !Validator.estNonVide(nouvelleCin)) {
            throw new IllegalArgumentException(
                    "Veuillez joindre au moins un document mis à jour (CV, photo ou CIN) avant de renvoyer.");
        }

        dao.renvoyerDossierTechnicien(technicienId, nouveauCv, nouvellePhoto, nouvelleCin);
        return dao.findTechnicienCompletById(technicienId).orElse(tech);
    }

    // ------------------------------------------------------------------ PARAMETRES COMPTE (RF6, RF7)

    public Utilisateur modifierCompteClient(int clientId, String nomComplet, String telephone,
                                            String ville, String adresse, String photo) {
        if (!Validator.estNonVide(nomComplet) || !Validator.longueurEntre(nomComplet, 2, 100)) {
            throw new IllegalArgumentException("Le nom complet doit contenir entre 2 et 100 caractères.");
        }
        if (!Validator.estTelephoneValide(telephone)) {
            throw new IllegalArgumentException("Numéro de téléphone marocain invalide (ex : 0612345678).");
        }
        if (!Validator.estNonVide(ville)) {
            throw new IllegalArgumentException("La ville est obligatoire.");
        }
        dao.updateProfilClient(clientId, nomComplet.trim(), telephone.trim(), ville.trim(),
                adresse == null ? "" : adresse.trim(), photo);
        return dao.findClientById(clientId).orElseThrow();
    }

    public Utilisateur modifierCompteBase(int userId, String nomComplet, String telephone,
                                          String ville, String photo) {
        if (!Validator.estNonVide(nomComplet) || !Validator.longueurEntre(nomComplet, 2, 100)) {
            throw new IllegalArgumentException("Le nom complet doit contenir entre 2 et 100 caractères.");
        }
        if (!Validator.estTelephoneValide(telephone)) {
            throw new IllegalArgumentException("Numéro de téléphone marocain invalide (ex : 0612345678).");
        }
        dao.updateProfilBase(userId, nomComplet.trim(), telephone.trim(),
                ville == null ? "" : ville.trim(), photo);
        Optional<Utilisateur> u = dao.findById(userId);
        if (u.isPresent() && u.get().getRole() == Role.TECHNICIEN) {
            return dao.findTechnicienCompletById(userId).<Utilisateur>map(t -> t).orElse(u.get());
        }
        return u.orElseThrow();
    }

    public void changerMotDePasse(int userId, String ancienMotDePasse, String nouveauMotDePasse) {
        if (!Validator.estNonVide(ancienMotDePasse) || !Validator.estNonVide(nouveauMotDePasse)) {
            throw new IllegalArgumentException("Veuillez renseigner l'ancien et le nouveau mot de passe.");
        }
        if (nouveauMotDePasse.length() < 8) {
            throw new IllegalArgumentException("Le nouveau mot de passe doit contenir au moins 8 caractères.");
        }
        Utilisateur u = dao.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur introuvable."));
        if (!BCrypt.checkpw(ancienMotDePasse, u.getMotDePasse())) {
            throw new IllegalArgumentException("L'ancien mot de passe est incorrect.");
        }
        dao.updateMotDePasse(userId, BCrypt.hashpw(nouveauMotDePasse, BCrypt.gensalt()));
    }

    public void supprimerCompteClient(int clientId) {
        Utilisateur u = dao.findById(clientId)
                .orElseThrow(() -> new IllegalArgumentException("Compte introuvable."));
        if (u.getRole() != Role.CLIENT) {
            throw new IllegalArgumentException("Seul un compte client peut être supprimé depuis les paramètres.");
        }
        dao.delete(clientId);
    }

    public Technicien rechargerTechnicien(int technicienId) {
        return dao.findTechnicienCompletById(technicienId)
                .orElseThrow(() -> new IllegalArgumentException("Technicien introuvable."));
    }

    // ------------------------------------------------------------------ VALIDATIONS

    private static void validerChampsCommuns(String nomComplet, String email, String telephone,
                                             String ville, String motDePasse) {
        if (!Validator.estNonVide(nomComplet) || !Validator.longueurEntre(nomComplet, 2, 100)) {
            throw new IllegalArgumentException("Le nom complet doit contenir entre 2 et 100 caractères.");
        }
        if (!Validator.estEmailValide(email)) {
            throw new IllegalArgumentException("L'adresse e-mail n'est pas valide.");
        }
        if (!Validator.estTelephoneValide(telephone)) {
            throw new IllegalArgumentException("Numéro de téléphone marocain invalide (ex : 0612345678 ou +212612345678).");
        }
        if (!Validator.estNonVide(ville)) {
            throw new IllegalArgumentException("La ville est obligatoire.");
        }
        if (!Validator.estNonVide(motDePasse) || motDePasse.length() < 6) {
            throw new IllegalArgumentException("Le mot de passe doit contenir au moins 6 caractères.");
        }
    }
}
