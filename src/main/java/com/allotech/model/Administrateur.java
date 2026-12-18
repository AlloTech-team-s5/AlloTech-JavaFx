package com.allotech.model;

import java.time.LocalDateTime;

/**
 * Utilisateur Administrateur (role {@code ADMIN}, cree directement en base - RG16).
 */
public class Administrateur extends Utilisateur {

    public Administrateur() {
        setRole(Role.ADMIN);
        setStatutCompte(StatutCompte.APPROUVE);
    }

    public Administrateur(int id, String nomComplet, String email, String motDePasse,
                          String telephone, String ville, String photo,
                          StatutCompte statutCompte, LocalDateTime dateInscription) {
        super(id, nomComplet, email, motDePasse, telephone, ville, photo, Role.ADMIN, statutCompte, dateInscription);
    }
}
