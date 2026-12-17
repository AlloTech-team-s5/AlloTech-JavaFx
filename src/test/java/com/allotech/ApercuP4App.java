package com.allotech;

import com.allotech.controller.P4Context;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.stage.Stage;

/**
 * Lanceur autonome pour tester visuellement les ecrans du module P4 (Espace Technicien).
 */
public class ApercuP4App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        P4Context.setHostServices(getHostServices());
        P4Context.setTechnicienIdProvider(() -> 4);

        TabPane onglets = new TabPane();
        onglets.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        Tab tabProfil = new Tab("Mon profil professionnel",
                FXMLLoader.load(getClass().getResource("/fxml/technicien/profil_technicien_pro.fxml")));
        Tab tabInvitations = new Tab("Invitations reçues",
                FXMLLoader.load(getClass().getResource("/fxml/technicien/invitations_technicien.fxml")));

        onglets.getTabs().addAll(tabProfil, tabInvitations);

        stage.setTitle("AlloTech — Aperçu Module P4 (Technicien)");
        stage.setScene(new Scene(onglets, 1100, 740));
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
