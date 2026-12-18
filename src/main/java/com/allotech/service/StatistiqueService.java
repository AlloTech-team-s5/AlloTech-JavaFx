package com.allotech.service;

import com.allotech.dao.BaseDAO;
import com.allotech.model.DashboardStats;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

/**
 * Calcul des indicateurs multidimensionnels, jeux de donnees graphiques JavaFX
 * et export de rapports dynamiques (RF30, Iteration 3).
 */
public class StatistiqueService extends BaseDAO {

    public enum Periode {
        JOUR(1, "Aujourd'hui"),
        SEMAINE(7, "7 derniers jours"),
        MOIS(30, "30 derniers jours"),
        ANNEE(365, "Cette année");

        private final int jours;
        private final String libelle;

        Periode(int jours, String libelle) {
            this.jours = jours;
            this.libelle = libelle;
        }

        public int getJours() { return jours; }
        public String getLibelle() { return libelle; }
    }

    public StatistiqueService() {
        super("les statistiques");
    }

    public DashboardStats chargerStatistiques(Periode periode) {
        DashboardStats s = new DashboardStats();
        int jours = periode == null ? 30 : periode.getJours();

        s.setTotalClients(count("SELECT COUNT(*) FROM utilisateur WHERE role = 'CLIENT'"));
        s.setTotalTechniciens(count("SELECT COUNT(*) FROM utilisateur WHERE role = 'TECHNICIEN'"));
        s.setTotalUtilisateurs(s.getTotalClients() + s.getTotalTechniciens());
        s.setArtisansVerifies(count(
                "SELECT COUNT(*) FROM utilisateur WHERE role = 'TECHNICIEN' AND statut_compte = 'APPROUVE'"));

        double revenus = queryOne(
                "SELECT COALESCE(SUM(p.prix), 0) FROM abonnement a "
                        + "JOIN plan_abonnement p ON a.plan_id = p.id "
                        + "WHERE a.periode_gratuite = FALSE "
                        + "AND a.date_debut >= DATE_SUB(CURDATE(), INTERVAL ? DAY)",
                rs -> rs.getDouble(1),
                jours).orElse(0.0);
        s.setRevenusAbonnements(revenus);

        s.setSignalementsATraiter(count("SELECT COUNT(*) FROM reclamation WHERE statut = 'EN_ATTENTE'"));
        s.setDemandesPeriode(count(
                "SELECT COUNT(*) FROM demande WHERE date_creation >= DATE_SUB(NOW(), INTERVAL ? DAY)", jours));

        queryList("SELECT statut, COUNT(*) AS total FROM demande GROUP BY statut", rs -> {
            s.getDemandesParStatut().put(rs.getString("statut"), rs.getLong("total"));
            return null;
        });

        queryList(
                "SELECT cat.nom, COUNT(t.id) AS total FROM categorie cat "
                        + "LEFT JOIN technicien t ON t.categorie_id = cat.id "
                        + "WHERE cat.actif = TRUE GROUP BY cat.id, cat.nom ORDER BY total DESC, cat.nom ASC LIMIT 6",
                rs -> {
                    s.getTechniciensParCategorie().put(rs.getString("nom"), rs.getLong("total"));
                    return null;
                });

        return s;
    }

    /**
     * Exporte un rapport dynamique CSV ou HTML lisible directement dans Excel / navigateur.
     */
    public void exporterRapport(File fichier, Periode periode, DashboardStats stats) throws IOException {
        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
        if (fichier.getName().toLowerCase().endsWith(".html")) {
            StringBuilder html = new StringBuilder();
            html.append("<!DOCTYPE html><html lang='fr'><head><meta charset='UTF-8'>")
                    .append("<title>Rapport AlloTech</title>")
                    .append("<style>body{font-family:Segoe UI,Arial,sans-serif;background:#F4F4F6;color:#24192C;padding:32px;}")
                    .append(".card{background:#fff;border-radius:16px;padding:24px;max-width:860px;margin:auto;box-shadow:0 6px 20px rgba(53,28,77,.1);}")
                    .append("h1{color:#351C4D;} table{width:100%;border-collapse:collapse;margin-top:16px;}")
                    .append("th,td{padding:10px 12px;border-bottom:1px solid #E5E5E5;text-align:left;}")
                    .append("th{background:#351C4D;color:#fff;}</style></head><body><div class='card'>")
                    .append("<h1>AlloTech — Rapport d'activité (").append(periode.getLibelle()).append(")</h1>")
                    .append("<p>Généré le ").append(date).append("</p>")
                    .append("<table><tr><th>Indicateur</th><th>Valeur</th></tr>")
                    .append("<tr><td>Utilisateurs inscrits</td><td>").append(stats.getTotalUtilisateurs())
                    .append(" (").append(stats.getTotalClients()).append(" clients, ")
                    .append(stats.getTotalTechniciens()).append(" techniciens)</td></tr>")
                    .append("<tr><td>Artisans vérifiés (CIN validée)</td><td>").append(stats.getArtisansVerifies()).append("</td></tr>")
                    .append("<tr><td>Revenus abonnements</td><td>").append(String.format("%.2f DH", stats.getRevenusAbonnements())).append("</td></tr>")
                    .append("<tr><td>Signalements à traiter</td><td>").append(stats.getSignalementsATraiter()).append("</td></tr>")
                    .append("<tr><td>Demandes sur la période</td><td>").append(stats.getDemandesPeriode()).append("</td></tr>")
                    .append("</table><h2>Répartition des demandes par statut</h2><table><tr><th>Statut</th><th>Nombre</th></tr>");
            for (Map.Entry<String, Long> e : stats.getDemandesParStatut().entrySet()) {
                html.append("<tr><td>").append(e.getKey()).append("</td><td>").append(e.getValue()).append("</td></tr>");
            }
            html.append("</table><h2>Techniciens par catégorie</h2><table><tr><th>Catégorie</th><th>Nombre</th></tr>");
            for (Map.Entry<String, Long> e : stats.getTechniciensParCategorie().entrySet()) {
                html.append("<tr><td>").append(e.getKey()).append("</td><td>").append(e.getValue()).append("</td></tr>");
            }
            html.append("</table></div></body></html>");
            Files.writeString(fichier.toPath(), html.toString(), StandardCharsets.UTF_8);
            return;
        }

        StringBuilder csv = new StringBuilder();
        csv.append("Indicateur;Valeur\n");
        csv.append("Periode;").append(periode.getLibelle()).append("\n");
        csv.append("Date generation;").append(date).append("\n");
        csv.append("Utilisateurs inscrits;").append(stats.getTotalUtilisateurs()).append("\n");
        csv.append("Clients;").append(stats.getTotalClients()).append("\n");
        csv.append("Techniciens;").append(stats.getTotalTechniciens()).append("\n");
        csv.append("Artisans verifies;").append(stats.getArtisansVerifies()).append("\n");
        csv.append("Revenus abonnements (DH);").append(String.format("%.2f", stats.getRevenusAbonnements())).append("\n");
        csv.append("Signalements en attente;").append(stats.getSignalementsATraiter()).append("\n");
        csv.append("Demandes periode;").append(stats.getDemandesPeriode()).append("\n\n");
        csv.append("Statut demande;Total\n");
        for (Map.Entry<String, Long> e : stats.getDemandesParStatut().entrySet()) {
            csv.append(e.getKey()).append(";").append(e.getValue()).append("\n");
        }
        csv.append("\nCategorie;Techniciens\n");
        for (Map.Entry<String, Long> e : stats.getTechniciensParCategorie().entrySet()) {
            csv.append(e.getKey()).append(";").append(e.getValue()).append("\n");
        }
        Files.writeString(fichier.toPath(), csv.toString(), StandardCharsets.UTF_8);
    }
}
