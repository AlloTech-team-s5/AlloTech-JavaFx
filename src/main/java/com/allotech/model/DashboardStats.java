package com.allotech.model;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Indicateurs statistiques et jeux de donnees graphiques du tableau de bord Admin (RF30).
 */
public class DashboardStats {

    private long totalUtilisateurs;
    private long totalClients;
    private long totalTechniciens;
    private long artisansVerifies;
    private double revenusAbonnements;
    private long signalementsATraiter;
    private long demandesPeriode;
    private final Map<String, Long> demandesParStatut = new LinkedHashMap<>();
    private final Map<String, Long> techniciensParCategorie = new LinkedHashMap<>();

    public long getTotalUtilisateurs() { return totalUtilisateurs; }
    public void setTotalUtilisateurs(long totalUtilisateurs) { this.totalUtilisateurs = totalUtilisateurs; }

    public long getTotalClients() { return totalClients; }
    public void setTotalClients(long totalClients) { this.totalClients = totalClients; }

    public long getTotalTechniciens() { return totalTechniciens; }
    public void setTotalTechniciens(long totalTechniciens) { this.totalTechniciens = totalTechniciens; }

    public long getArtisansVerifies() { return artisansVerifies; }
    public void setArtisansVerifies(long artisansVerifies) { this.artisansVerifies = artisansVerifies; }

    public double getRevenusAbonnements() { return revenusAbonnements; }
    public void setRevenusAbonnements(double revenusAbonnements) { this.revenusAbonnements = revenusAbonnements; }

    public long getSignalementsATraiter() { return signalementsATraiter; }
    public void setSignalementsATraiter(long signalementsATraiter) { this.signalementsATraiter = signalementsATraiter; }

    public long getDemandesPeriode() { return demandesPeriode; }
    public void setDemandesPeriode(long demandesPeriode) { this.demandesPeriode = demandesPeriode; }

    public Map<String, Long> getDemandesParStatut() { return demandesParStatut; }
    public Map<String, Long> getTechniciensParCategorie() { return techniciensParCategorie; }
}
