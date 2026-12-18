package com.allotech.controller;

import com.allotech.MainApp;
import com.allotech.model.Notification;
import com.allotech.model.Role;
import com.allotech.model.StatutCompte;
import com.allotech.model.Utilisateur;
import com.allotech.service.NotificationService;
import com.allotech.service.Session;
import com.allotech.util.AlertUtil;
import javafx.application.HostServices;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Navigateur central de l'application AlloTech (P2).
 * Gere les changements de scenes, le shell par role, les notifications et les liens externes.
 */
public final class SceneNavigator {

    public static final String CSS_PATH = "/css/allotech.css";
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private static Stage primaryStage;
    private static HostServices hostServices;
    private static ShellController activeShell;
    private static final NotificationService NOTIFICATION_SERVICE = new NotificationService();

    private SceneNavigator() {
    }

    public static void init(Stage stage, HostServices services) {
        primaryStage = stage;
        hostServices = services;
        primaryStage.setTitle("AlloTech — Plateforme de mise en relation Clients / Techniciens");
        primaryStage.setMinWidth(1120);
        primaryStage.setMinHeight(720);
    }

    public static void setActiveShell(ShellController shell) {
        activeShell = shell;
    }

    public static void allerVersConnexion() {
        arreterServices();
        Session.deconnecter();
        activeShell = null;
        chargerScene("/fxml/common/connexion.fxml", 1180, 760);
    }

    public static void allerVersInscription() {
        chargerScene("/fxml/common/inscription.fxml", 1180, 760);
    }

    public static void allerVersStatutTechnicien() {
        chargerScene("/fxml/common/statut_technicien.fxml", 1180, 760);
    }

    /**
     * Redirige l'utilisateur connecte vers son espace selon son role et son statut (RF1, RF4).
     */
    public static void redirigerApresConnexion(Utilisateur utilisateur) {
        Session.connecter(utilisateur);
        if (utilisateur.getRole() == Role.ADMIN) {
            chargerScene("/fxml/admin/admin_shell.fxml", 1320, 820);
            return;
        }
        if (utilisateur.getRole() == Role.CLIENT) {
            chargerScene("/fxml/client/client_shell.fxml", 1320, 820);
            return;
        }
        if (utilisateur.getRole() == Role.TECHNICIEN) {
            if (utilisateur.getStatutCompte() == StatutCompte.APPROUVE) {
                chargerScene("/fxml/technicien/technicien_shell.fxml", 1320, 820);
            } else {
                allerVersStatutTechnicien();
            }
        }
    }

    public static void naviguerContenu(String fxmlPath, String navKey) {
        if (activeShell != null) {
            activeShell.chargerContenu(fxmlPath, navKey);
        }
    }

    public static void rafraichirShellUtilisateur() {
        if (activeShell != null) {
            activeShell.rafraichirEnteteUtilisateur();
        }
    }

    public static void demarrerNotifications(Utilisateur utilisateur, Runnable onBadgeRefresh) {
        if (utilisateur == null) {
            return;
        }
        NOTIFICATION_SERVICE.demarrerPolling(utilisateur.getId(), count -> {
            if (activeShell != null) {
                activeShell.mettreAJourBadgeNotifications(count);
            }
            if (onBadgeRefresh != null) {
                onBadgeRefresh.run();
            }
        });
    }

    public static void arreterServices() {
        NOTIFICATION_SERVICE.arreterPolling();
    }

    public static void ouvrirLienExterne(String url) {
        if (url == null || url.trim().isEmpty()) {
            AlertUtil.info("Aucun lien disponible.");
            return;
        }
        if (hostServices != null) {
            hostServices.showDocument(url.trim());
        } else {
            AlertUtil.info("Lien : " + url.trim());
        }
    }

    public static void afficherSupportDialog() {
        AlertUtil.info("Support AlloTech\n\n"
                + "Besoin d'aide ? Contactez notre équipe :\n"
                + "• E-mail : support@allotech.ma\n"
                + "• Téléphone : +212 5 28 00 00 00\n"
                + "• Horaires : Lundi - Samedi, 08h30 - 18h30");
    }

    public static void afficherFenetreNotifications(Utilisateur utilisateur) {
        if (utilisateur == null) {
            return;
        }
        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        if (primaryStage != null) {
            dialog.initOwner(primaryStage);
        }
        dialog.setTitle("Notifications — AlloTech");

        Label titre = new Label("Mes notifications");
        titre.getStyleClass().add("titre-carte");

        Button btnToutLire = new Button("Tout marquer comme lu");
        btnToutLire.getStyleClass().add("bouton-secondaire");

        HBox top = new HBox(12, titre, btnToutLire);
        top.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(titre, Priority.ALWAYS);

        ListView<Notification> liste = new ListView<>();
        liste.setPrefSize(520, 360);
        liste.setPlaceholder(new Label("Aucune notification pour le moment."));
        liste.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Notification item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                    setText(null);
                    return;
                }
                Label lblType = new Label(item.getType() != null ? item.getType().getLibelle() : "Notification");
                lblType.getStyleClass().add(item.isLu() ? "badge-neutre" : "badge-violet");

                String dateStr = item.getDateEnvoi() != null ? item.getDateEnvoi().format(FMT) : "";
                Label lblDate = new Label(dateStr);
                lblDate.getStyleClass().add("texte-secondaire");

                HBox head = new HBox(8, lblType, lblDate);
                head.setAlignment(Pos.CENTER_LEFT);

                Label lblMsg = new Label(item.getMessage());
                lblMsg.setWrapText(true);
                lblMsg.setStyle(item.isLu()
                        ? "-fx-text-fill: #4A4453; -fx-font-size: 13px;"
                        : "-fx-text-fill: #24192C; -fx-font-weight: bold; -fx-font-size: 13px;");

                VBox box = new VBox(6, head, lblMsg);
                box.setPadding(new Insets(8));
                box.setStyle(item.isLu()
                        ? "-fx-background-color: #FFFFFF; -fx-background-radius: 10px;"
                        : "-fx-background-color: #FAF0FB; -fx-background-radius: 10px;");
                setGraphic(box);
                setText(null);
            }
        });

        Runnable charger = () -> {
            List<Notification> notifs = NOTIFICATION_SERVICE.lister(utilisateur.getId());
            liste.getItems().setAll(notifs);
            long nonLues = notifs.stream().filter(n -> !n.isLu()).count();
            if (activeShell != null) {
                activeShell.mettreAJourBadgeNotifications(nonLues);
            }
        };

        liste.setOnMouseClicked(e -> {
            Notification sel = liste.getSelectionModel().getSelectedItem();
            if (sel != null && !sel.isLu()) {
                NOTIFICATION_SERVICE.marquerLue(sel.getId());
                charger.run();
            }
        });

        btnToutLire.setOnAction(e -> {
            NOTIFICATION_SERVICE.marquerToutesLues(utilisateur.getId());
            charger.run();
        });

        charger.run();

        VBox root = new VBox(14, top, liste);
        root.setPadding(new Insets(18));
        root.setStyle("-fx-background-color: #F4F4F6;");
        Scene scene = new Scene(root);
        appliquerCss(scene);
        dialog.setScene(scene);
        dialog.showAndWait();
    }

    public static Node chargerFxmlNoeud(String fxmlPath) {
        URL res = MainApp.class.getResource(fxmlPath);
        if (res == null) {
            VBox fallback = new VBox(10);
            fallback.setAlignment(Pos.CENTER);
            fallback.setPadding(new Insets(40));
            Label l = new Label("Écran non disponible dans cette branche : " + fxmlPath);
            l.getStyleClass().add("texte-secondaire");
            fallback.getChildren().add(l);
            return fallback;
        }
        try {
            return FXMLLoader.load(res);
        } catch (IOException e) {
            throw new IllegalStateException("Impossible de charger la vue " + fxmlPath + " : " + e.getMessage(), e);
        }
    }

    public static void appliquerCss(Scene scene) {
        URL css = MainApp.class.getResource(CSS_PATH);
        if (css != null && !scene.getStylesheets().contains(css.toExternalForm())) {
            scene.getStylesheets().add(css.toExternalForm());
        }
    }

    private static void chargerScene(String fxmlPath, double width, double height) {
        try {
            URL res = MainApp.class.getResource(fxmlPath);
            if (res == null) {
                throw new IllegalStateException("Vue FXML introuvable : " + fxmlPath);
            }
            Parent root = FXMLLoader.load(res);
            Scene scene = new Scene(root, width, height);
            appliquerCss(scene);
            primaryStage.setScene(scene);
            primaryStage.centerOnScreen();
            primaryStage.show();
        } catch (IOException e) {
            AlertUtil.erreur("Impossible de charger l'écran " + fxmlPath + " : " + e.getMessage());
        }
    }

    public static Stage getPrimaryStage() {
        return primaryStage;
    }
}
