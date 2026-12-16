package com.allotech.service;

import com.allotech.dao.StatistiqueDAO;
import com.allotech.model.StatistiquesPlateforme;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Calcul des indicateurs du tableau de bord administrateur (RF30).
 */
public class StatistiqueService {

    public enum Periode {
        JOUR("Jour"),
        SEMAINE("Semaine"),
        MOIS("Mois"),
        ANNEE("Année"),
        TOUT("Tout");

        private final String libelle;

        Periode(String libelle) {
            this.libelle = libelle;
        }

        public String getLibelle() {
            return libelle;
        }
    }

    private final StatistiqueDAO dao;

    public StatistiqueService() {
        this(new StatistiqueDAO());
    }

    public StatistiqueService(StatistiqueDAO dao) {
        this.dao = dao;
    }

    public StatistiquesPlateforme calculer(Periode periode) {
        LocalDateTime debut = debutPour(periode);
        return dao.calculer(debut);
    }

    static LocalDateTime debutPour(Periode periode) {
        if (periode == null || periode == Periode.TOUT) {
            return null;
        }
        LocalDate aujourdHui = LocalDate.now();
        return switch (periode) {
            case JOUR -> aujourdHui.atStartOfDay();
            case SEMAINE -> aujourdHui.minusDays(7).atStartOfDay();
            case MOIS -> aujourdHui.withDayOfMonth(1).atStartOfDay();
            case ANNEE -> aujourdHui.withDayOfYear(1).atStartOfDay();
            case TOUT -> null;
        };
    }
}
