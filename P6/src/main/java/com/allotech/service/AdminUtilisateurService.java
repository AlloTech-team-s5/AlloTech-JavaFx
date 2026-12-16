package com.allotech.service;

import com.allotech.dao.ValidationTechnicienDAO;
import com.allotech.model.Role;
import com.allotech.model.StatutCompte;
import com.allotech.model.UtilisateurAdminVue;

import java.util.List;

/**
 * Gestion administrative des utilisateurs (recherche, suspension reversible, suppression, RF35, RG13).
 */
public class AdminUtilisateurService {

    private final ValidationTechnicienDAO dao;

    public AdminUtilisateurService() {
        this(new ValidationTechnicienDAO());
    }

    public AdminUtilisateurService(ValidationTechnicienDAO dao) {
        this.dao = dao;
    }

    public List<UtilisateurAdminVue> rechercher(String motCle, Role roleOuNull) {
        return dao.rechercherUtilisateurs(motCle, roleOuNull);
    }

    public void suspendre(int userId, int adminCourantId) {
        verifierNonAdmin(userId, adminCourantId, "suspendre");
        dao.changerStatutUtilisateur(userId, StatutCompte.SUSPENDU);
    }

    public void reactiver(int userId) {
        Role role = dao.findRoleUtilisateur(userId)
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur introuvable."));
        if (role == Role.ADMIN) {
            throw new IllegalArgumentException("Un compte administrateur ne nécessite pas de réactivation.");
        }
        dao.changerStatutUtilisateur(userId, StatutCompte.APPROUVE);
    }

    public void supprimer(int userId, int adminCourantId) {
        verifierNonAdmin(userId, adminCourantId, "supprimer");
        if (!dao.supprimerUtilisateur(userId)) {
            throw new IllegalArgumentException("Utilisateur introuvable.");
        }
    }

    private void verifierNonAdmin(int userId, int adminCourantId, String action) {
        if (userId == adminCourantId) {
            throw new IllegalArgumentException("Vous ne pouvez pas " + action + " votre propre compte administrateur.");
        }
        Role role = dao.findRoleUtilisateur(userId)
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur introuvable."));
        if (role == Role.ADMIN) {
            throw new IllegalArgumentException("Impossible de " + action + " un compte administrateur.");
        }
    }
}
