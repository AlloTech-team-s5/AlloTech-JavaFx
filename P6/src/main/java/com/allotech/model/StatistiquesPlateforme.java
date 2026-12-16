package com.allotech.model;

/**
 * Indicateurs cles du tableau de bord administrateur (RF30).
 */
public record StatistiquesPlateforme(
        long totalUtilisateurs,
        long totalClients,
        long totalTechniciens,
        long artisansVerifies,
        double revenusAbonnements,
        long signalementsATraiter,
        long demandesPeriode,
        long demandesAujourdhui
) {
}
