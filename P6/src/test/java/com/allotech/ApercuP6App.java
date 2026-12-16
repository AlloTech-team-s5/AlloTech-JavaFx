package com.allotech;

import com.allotech.controller.P6Context;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.stage.Stage;

/**
 * Lanceur autonome pour tester visuellement les ecrans du module P6 (Admin & Abonnement).
 */
public class ApercuP6App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        P6Context.setHostServices(getHostServices());
        P6Context.setProviders(() -> 1, () -> 4);

        TabPane onglets = new TabPane();
        onglets.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        onglets.getTabs().addAll(
                new Tab("Dashboard Admin", FXMLLoader.load(getClass().getResource("/fxml/admin/admin_dashboard.fxml"))),
                new Tab("Techniciens à valider", FXMLLoader.load(getClass().getResource("/fxml/admin/validation_techniciens.fxml"))),
                new Tab("Réclamations", FXMLLoader.load(getClass().getResource("/fxml/admin/reclamations_admin.fxml"))),
                new Tab("Utilisateurs", FXMLLoader.load(getClass().getResource("/fxml/admin/utilisateurs_admin.fxml"))),
                new Tab("Paramètres & Plans", FXMLLoader.load(getClass().getResource("/fxml/admin/admin_parametres.fxml"))),
                new Tab("Abonnement Technicien", FXMLLoader.load(getClass().getResource("/fxml/technicien/abonnement_technicien.fxml")))
        );

        stage.setTitle("AlloTech — Aperçu Module P6 (Admin & Abonnement)");
        stage.setScene(new Scene(onglets, 1120, 740));
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
