package com.allotech.controller;

import com.allotech.model.Role;
import com.allotech.model.StatutCompte;
import com.allotech.model.Utilisateur;
import com.allotech.service.ValidationTechnicienService;
import com.allotech.util.AlertUtil;
import com.allotech.util.DataAccessException;
import com.allotech.util.UiIcons;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.List;

/**
 * Controleur de l'ecran "Gestion des Utilisateurs" (Figma 16A, RF35, RG13).
 */
public class UtilisateursAdminController {

    @FXML private TextField txtRecherche;
    @FXML private Button btnTous;
    @FXML private Button btnClients;
    @FXML private Button btnTechniciens;
    @FXML private VBox listeUsersBox;

    private final ValidationTechnicienService service = new ValidationTechnicienService();
    private Role filtreRole;

    @FXML
    private void initialize() {
        txtRecherche.textProperty().addListener((o, a, b) -> rafraichir());
        filtrerTous();
    }

    @FXML private void filtrerTous() { appliquerFiltre(null); }
    @FXML private void filtrerClients() { appliquerFiltre(Role.CLIENT); }
    @FXML private void filtrerTechniciens() { appliquerFiltre(Role.TECHNICIEN); }

    private void appliquerFiltre(Role role) {
        this.filtreRole = role;
        setSegment(btnTous, role == null);
        setSegment(btnClients, role == Role.CLIENT);
        setSegment(btnTechniciens, role == Role.TECHNICIEN);
        rafraichir();
    }

    private void setSegment(Button b, boolean actif) {
        b.getStyleClass().removeAll("segment-actif", "segment-inactif");
        b.getStyleClass().add(actif ? "segment-actif" : "segment-inactif");
    }

    private void rafraichir() {
        listeUsersBox.getChildren().clear();
        try {
            List<Utilisateur> users = service.rechercherUtilisateurs(txtRecherche.getText(), filtreRole);
            if (users.isEmpty()) {
                Label l = new Label("Aucun utilisateur ne correspond à cette recherche.");
                l.getStyleClass().add("texte-secondaire");
                listeUsersBox.getChildren().add(l);
                return;
            }
            for (Utilisateur u : users) {
                listeUsersBox.getChildren().add(creerCarteUser(u));
            }
        } catch (DataAccessException e) {
            AlertUtil.erreur(e);
        }
    }

    private VBox creerCarteUser(Utilisateur u) {
        VBox box = new VBox(10);
        box.getStyleClass().add("carte-grise");
        box.setPadding(new Insets(14, 16, 14, 16));

        HBox top = new HBox(12);
        top.setAlignment(Pos.CENTER_LEFT);
        var av = UiIcons.createAvatarNode(u.getPhoto(), u.getNomComplet(), 20);

        VBox info = new VBox(2);
        HBox.setHgrow(info, Priority.ALWAYS);
        Label nom = new Label(u.getNomComplet());
        nom.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: #24192C;");
        Label role = new Label(u.getRole().getLibelle() + " · " + u.getEmail());
        role.getStyleClass().add("texte-secondaire");
        info.getChildren().addAll(nom, role);

        Label badge = new Label(u.getStatutCompte().name());
        badge.setPrefWidth(170);
        badge.setAlignment(Pos.CENTER);
        badge.getStyleClass().add(switch (u.getStatutCompte()) {
            case APPROUVE -> "badge-vert";
            case SUSPENDU -> "badge-ambre";
            case EN_ATTENTE -> "badge-violet";
            case REFUSE -> "badge-neutre";
            case REFUSE_DEFINITIF -> "badge-rouge";
        });
        top.getChildren().addAll(av, info, badge);

        HBox actions = new HBox(12);
        Button btnSusp = new Button("Suspendre");
        btnSusp.setStyle("-fx-background-color: #FFFFFF; -fx-text-fill: #24192C; -fx-font-weight: bold; -fx-background-radius: 20px; -fx-padding: 7px 16px; -fx-cursor: hand;");
        btnSusp.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(btnSusp, Priority.ALWAYS);
        btnSusp.setDisable(u.getStatutCompte() == StatutCompte.SUSPENDU);
        btnSusp.setOnAction(e -> {
            service.suspendreUtilisateur(u.getId());
            rafraichir();
        });

        Button btnReact = new Button("Réactiver");
        btnReact.setStyle("-fx-background-color: #FFFFFF; -fx-text-fill: #065F46; -fx-font-weight: bold; -fx-background-radius: 20px; -fx-padding: 7px 16px; -fx-cursor: hand;");
        btnReact.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(btnReact, Priority.ALWAYS);
        btnReact.setDisable(u.getStatutCompte() != StatutCompte.SUSPENDU);
        btnReact.setOnAction(e -> {
            service.reactiverUtilisateur(u.getId());
            rafraichir();
        });

        Button btnSuppr = new Button("Supprimer");
        btnSuppr.getStyleClass().add("bouton-contour-rouge");
        btnSuppr.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(btnSuppr, Priority.ALWAYS);
        btnSuppr.setOnAction(e -> {
            if (AlertUtil.confirmer("Supprimer définitivement le compte de " + u.getNomComplet() + " ?")) {
                service.supprimerUtilisateur(u.getId());
                rafraichir();
            }
        });

        actions.getChildren().addAll(btnSusp, btnReact, btnSuppr);
        box.getChildren().addAll(top, actions);
        return box;
    }
}
