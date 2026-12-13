package com.allotech.model;

/**
 * Compte administrateur (cree directement en base, role ADMIN).
 */
public class Administrateur extends Utilisateur {

    public Administrateur() {
        super(Role.ADMIN, StatutCompte.APPROUVE);
    }
}
