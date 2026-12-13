package com.allotech;

import com.allotech.controller.SceneNavigator;
import com.allotech.util.AlertUtil;
import com.allotech.util.DBConnection;
import com.allotech.util.DataAccessException;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Point d'entree de l'application AlloTech (lancement : {@code mvn javafx:run}).
 */
public class MainApp extends Application {

    @Override
    public void start(Stage fenetre) {
        if (!verifierBaseDeDonnees()) {
            Platform.exit();
            return;
        }
        SceneNavigator.init(fenetre);
        SceneNavigator.allerVersConnexion();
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
