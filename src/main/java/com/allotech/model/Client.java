package com.allotech.model;

/**
 * Compte client (table {@code client}, herite de {@link Utilisateur}).
 */
public class Client extends Utilisateur {

    private String adresse;

    public Client() {
        super(Role.CLIENT, StatutCompte.APPROUVE);
    }

    public String getAdresse() {
        return adresse;
    }

    public void setAdresse(String adresse) {
        this.adresse = adresse;
    }
}
