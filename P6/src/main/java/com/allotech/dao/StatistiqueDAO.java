package com.allotech.dao;

import com.allotech.model.StatistiquesPlateforme;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Calcul des statistiques globales de la plateforme pour le tableau de bord admin (RF30).
 */
public class StatistiqueDAO extends BaseDAO {

    public StatistiqueDAO() {
        super("les statistiques");
    }

    public StatistiquesPlateforme calculer(LocalDateTime debutPeriodeOuNull) {
        long totalUsers;
        long totalClients;
        long totalTechs;
        if (debutPeriodeOuNull == null) {
            totalUsers = count("SELECT COUNT(*) FROM utilisateur WHERE role <> 'ADMIN'");
            totalClients = count("SELECT COUNT(*) FROM utilisateur WHERE role = 'CLIENT'");
            totalTechs = count("SELECT COUNT(*) FROM utilisateur WHERE role = 'TECHNICIEN'");
        } else {
            totalUsers = count("SELECT COUNT(*) FROM utilisateur WHERE role <> 'ADMIN' AND date_inscription >= ?", debutPeriodeOuNull);
            totalClients = count("SELECT COUNT(*) FROM utilisateur WHERE role = 'CLIENT' AND date_inscription >= ?", debutPeriodeOuNull);
            totalTechs = count("SELECT COUNT(*) FROM utilisateur WHERE role = 'TECHNICIEN' AND date_inscription >= ?", debutPeriodeOuNull);
        }

        long artisansVerifies = count(
                "SELECT COUNT(*) FROM utilisateur WHERE role = 'TECHNICIEN' AND statut_compte = 'APPROUVE'"
        );

        double revenus;
        if (debutPeriodeOuNull == null) {
            revenus = queryOne(
                    "SELECT COALESCE(SUM(p.prix), 0.0) FROM abonnement a "
                            + "JOIN plan_abonnement p ON p.id = a.plan_id WHERE a.periode_gratuite = FALSE",
                    rs -> rs.getDouble(1)
            ).orElse(0.0);
        } else {
            LocalDate dateDebut = debutPeriodeOuNull.toLocalDate();
            revenus = queryOne(
                    "SELECT COALESCE(SUM(p.prix), 0.0) FROM abonnement a "
                            + "JOIN plan_abonnement p ON p.id = a.plan_id "
                            + "WHERE a.periode_gratuite = FALSE AND a.date_debut >= ?",
                    rs -> rs.getDouble(1),
                    dateDebut
            ).orElse(0.0);
        }

        long signalementsATraiter = count("SELECT COUNT(*) FROM reclamation WHERE statut = 'EN_ATTENTE'");

        long demandesPeriode = debutPeriodeOuNull == null
                ? count("SELECT COUNT(*) FROM demande")
                : count("SELECT COUNT(*) FROM demande WHERE date_creation >= ?", debutPeriodeOuNull);

        long demandesAujourdhui = count("SELECT COUNT(*) FROM demande WHERE DATE(date_creation) = CURDATE()");

        return new StatistiquesPlateforme(
                totalUsers,
                totalClients,
                totalTechs,
                artisansVerifies,
                revenus,
                signalementsATraiter,
                demandesPeriode,
                demandesAujourdhui
        );
    }
}
