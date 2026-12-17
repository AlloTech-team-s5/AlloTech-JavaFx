package com.allotech;

import com.allotech.controller.SceneNavigator;
import com.allotech.util.AlertUtil;
import com.allotech.util.DBConnection;
import com.allotech.util.DataAccessException;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.stage.Stage;

import java.lang.reflect.Method;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * Point d'entree principal de l'application desktop AlloTech (P2).
 * Remplace la version provisoire P1 conformement aux instructions du README.
 */
public class MainApp extends Application {

    private Object expirationServiceInstance;

    @Override
    public void start(Stage fenetre) {
        if (!verifierBaseDeDonnees()) {
            Platform.exit();
            return;
        }

        demarrerExpirationAutomatiqueSiDisponible();
        SceneNavigator.init(fenetre, getHostServices());
        SceneNavigator.allerVersConnexion();
    }

    @Override
    public void stop() {
        SceneNavigator.arreterServices();
        arreterExpirationAutomatiqueSiDisponible();
    }

    /**
     * Active le thread d'expiration automatique P3 (RF38/RG7) sans creer de couplage dur
     * si le module P3 est absent dans une branche isolee.
     */
    private void demarrerExpirationAutomatiqueSiDisponible() {
        try {
            Class<?> clazz = Class.forName("com.allotech.service.DemandeService");
            expirationServiceInstance = clazz.getDeclaredConstructor().newInstance();
            Method startMethod = clazz.getMethod("demarrerExpirationAutomatique");
            startMethod.invoke(expirationServiceInstance);
        } catch (Exception ignored) {
        }
    }

    private void arreterExpirationAutomatiqueSiDisponible() {
        if (expirationServiceInstance != null) {
            try {
                Method stopMethod = expirationServiceInstance.getClass().getMethod("arreterExpirationAutomatique");
                stopMethod.invoke(expirationServiceInstance);
            } catch (Exception ignored) {
            }
        }
    }

    private boolean verifierBaseDeDonnees() {
        try (Connection cnx = DBConnection.getConnection()) {
            return cnx.isValid(2);
        } catch (DataAccessException e) {
            AlertUtil.erreur(e);
        } catch (IllegalStateException e) {
            AlertUtil.erreur(e.getMessage());
        } catch (SQLException e) {
            AlertUtil.erreur("Erreur de base de données : " + e.getMessage());
        }
        return false;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
