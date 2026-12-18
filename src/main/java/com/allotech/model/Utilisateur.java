package com.allotech.model;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Modele de base d'un utilisateur AlloTech (table {@code utilisateur}).
 */
public class Utilisateur {

    private int id;
    private String nomComplet;
    private String email;
    private String motDePasse;
    private String telephone;
    private String ville;
    private String photo;
    private Role role;
    private StatutCompte statutCompte;
    private LocalDateTime dateInscription;

    public Utilisateur() {
    }

    public Utilisateur(int id, String nomComplet, String email, String motDePasse,
                       String telephone, String ville, String photo,
                       Role role, StatutCompte statutCompte, LocalDateTime dateInscription) {
        this.id = id;
        this.nomComplet = nomComplet;
        this.email = email;
        this.motDePasse = motDePasse;
        this.telephone = telephone;
        this.ville = ville;
        this.photo = photo;
        this.role = role;
        this.statutCompte = statutCompte;
        this.dateInscription = dateInscription;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNomComplet() { return nomComplet; }
    public void setNomComplet(String nomComplet) { this.nomComplet = nomComplet; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getMotDePasse() { return motDePasse; }
    public void setMotDePasse(String motDePasse) { this.motDePasse = motDePasse; }

    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }

    public String getVille() { return ville; }
    public void setVille(String ville) { this.ville = ville; }

    public String getPhoto() { return photo; }
    public void setPhoto(String photo) { this.photo = photo; }

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }

    public StatutCompte getStatutCompte() { return statutCompte; }
    public void setStatutCompte(StatutCompte statutCompte) { this.statutCompte = statutCompte; }

    public LocalDateTime getDateInscription() { return dateInscription; }
    public void setDateInscription(LocalDateTime dateInscription) { this.dateInscription = dateInscription; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Utilisateur)) return false;
        Utilisateur that = (Utilisateur) o;
        return id != 0 && id == that.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return nomComplet != null ? nomComplet : "";
    }
}
