package com.allotech.model;

import java.time.LocalDateTime;

/**
 * Utilisateur Client (table {@code client}, meme {@code id} que {@code utilisateur}).
 */
public class Client extends Utilisateur {

    private String adresse;

    public Client() {
        setRole(Role.CLIENT);
        setStatutCompte(StatutCompte.APPROUVE);
    }

    public Client(int id, String nomComplet, String email, String motDePasse,
                  String telephone, String ville, String photo,
                  StatutCompte statutCompte, LocalDateTime dateInscription, String adresse) {
        super(id, nomComplet, email, motDePasse, telephone, ville, photo, Role.CLIENT, statutCompte, dateInscription);
        this.adresse = adresse;
    }

    public String getAdresse() { return adresse; }
    public void setAdresse(String adresse) { this.adresse = adresse; }
}
