package com.allotech.controller;

import com.allotech.dao.BaseDAO;
import com.allotech.dao.UtilisateurDAO;
import com.allotech.model.JourSemaine;
import com.allotech.model.Technicien;
import com.allotech.model.TypeNotification;
import com.allotech.model.Utilisateur;
import com.allotech.service.DemandeService;
import com.allotech.service.NotificationService;
import com.allotech.service.Session;
import com.allotech.util.AlertUtil;
import com.allotech.util.DataAccessException;
import com.allotech.util.FileStorageUtil;
import com.allotech.util.UiIcons;
import com.allotech.util.Validator;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.time.format.DateTimeFormatter;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Controleur du profil public d'un technicien (Figma 10, RF10, RF11, RG15).
 * N'affiche jamais ni le telephone ni la CIN du technicien (RG15).
 */
public class ProfilTechnicienController {

    @FXML private Label lblTitrePage;
    @FXML private StackPane avatarContainer;
    @FXML private Label lblNomTechnicien;
    @FXML private Label lblMetaTechnicien;
    @FXML private Label lblScoreTechnicien;
    @FXML private Label lblExperience;
    @FXML private Button btnGoogleMaps;
    @FXML private Button btnSignaler;
    @FXML private Button btnEnvoyerDemande;
    @FXML private HBox joursContainer;
    @FXML private FlowPane galerieContainer;
    @FXML private GridPane avisGrid;

    private final UtilisateurDAO utilisateurDAO = new UtilisateurDAO();
    private final DemandeService demandeService = new DemandeService();
    private final ProfilLectureDAO lectureDAO = new ProfilLectureDAO();

    private Technicien technicien;
    private boolean modeApercuTechnicien;

    @FXML
    private void initialize() {
        Integer idTech = Session.consumeParam("profilPublicTechnicienId");
        Boolean apercu = Session.consumeParam("profilPublicApercu");
        modeApercuTechnicien = Boolean.TRUE.equals(apercu);

        if (idTech == null) {
            Utilisateur u = Session.getUtilisateur();
            if (u != null) {
                idTech = u.getId();
            }
        }
        if (idTech == null) {
            return;
        }

        try {
            technicien = utilisateurDAO.findTechnicienCompletById(idTech).orElse(null);
            if (technicien == null) {
                AlertUtil.erreur("Technicien introuvable.");
                retour();
                return;
            }
            afficherProfil();
        } catch (DataAccessException e) {
            AlertUtil.erreur(e);
        }
    }

    private void afficherProfil() {
        lblTitrePage.setText("Profil public de " + technicien.getNomComplet());
        avatarContainer.getChildren().setAll(
                UiIcons.createAvatarNode(technicien.getPhoto(), technicien.getNomComplet(), 42));
        lblNomTechnicien.setText(technicien.getNomComplet());

        String ville = technicien.getVille() != null ? technicien.getVille() : "Maroc";
        String exp = technicien.getExperience() != null && !technicien.getExperience().isEmpty()
                ? technicien.getExperience()
                : "Expérience vérifiée";
        lblMetaTechnicien.setText(technicien.getCategorieNom() + " · " + ville);
        lblExperience.setText(exp);

        long nbAvis = lectureDAO.countAvis(technicien.getId());
        lblScoreTechnicien.setText(String.format(Locale.US, "★ %.1f/5 · %d avis vérifiés",
                technicien.getScoreMoyenne(), nbAvis));

        if (modeApercuTechnicien) {
            btnSignaler.setVisible(false);
            btnSignaler.setManaged(false);
            btnEnvoyerDemande.setVisible(false);
            btnEnvoyerDemande.setManaged(false);
        }

        chargerDisponibilites();
        chargerGalerie();
        chargerAvis();
    }

    private void chargerDisponibilites() {
        joursContainer.getChildren().clear();
        Map<JourSemaine, String> horaireParJour = lectureDAO.findDisponibilites(technicien.getId());
        for (JourSemaine jour : JourSemaine.values()) {
            String horaire = horaireParJour.get(jour);
            boolean actif = horaire != null;
            VBox box = new VBox(8);
            box.getStyleClass().add(actif ? "carte-jour" : "carte-jour-inactif");
            box.setPrefWidth(120);
            HBox.setHgrow(box, Priority.ALWAYS);

            Label lblJ = new Label(jour.getLibelle().substring(0, 3));
            lblJ.setStyle("-fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: #24192C;");
            Label lblH = new Label(actif ? horaire : "Indisponible");
            lblH.setStyle("-fx-font-size: 11px; -fx-text-fill: #4A4453;");
            box.getChildren().addAll(lblJ, lblH);
            joursContainer.getChildren().add(box);
        }
    }

    private void chargerGalerie() {
        galerieContainer.getChildren().clear();
        List<PhotoInfo> photos = lectureDAO.findPhotos(technicien.getId());
        if (photos.isEmpty()) {
            Label l = new Label("Aucune photo de travaux publiée pour le moment.");
            l.getStyleClass().add("texte-secondaire");
            galerieContainer.getChildren().add(l);
            return;
        }
        for (PhotoInfo p : photos) {
            VBox item = new VBox(6);
            item.setPrefWidth(210);
            StackPane cadre = new StackPane();
            cadre.setPrefSize(210, 118);
            cadre.setStyle("-fx-background-color: #E8E8EC; -fx-background-radius: 12px;");

            Image img = FileStorageUtil.chargerImage(p.chemin, 210, 118);
            if (img != null && !img.isError()) {
                ImageView iv = new ImageView(img);
                iv.setFitWidth(210);
                iv.setFitHeight(118);
                iv.setPreserveRatio(false);
                cadre.getChildren().add(iv);
            } else {
                Label placeholder = new Label("Photo travaux");
                placeholder.getStyleClass().add("texte-secondaire");
                cadre.getChildren().add(placeholder);
            }

            Label desc = new Label(p.description != null && !p.description.isEmpty() ? p.description : "Réalisation");
            desc.getStyleClass().add("texte-secondaire");
            item.getChildren().addAll(cadre, desc);
            galerieContainer.getChildren().add(item);
        }
    }

    private void chargerAvis() {
        avisGrid.getChildren().clear();
        List<AvisInfo> avis = lectureDAO.findAvis(technicien.getId());
        if (avis.isEmpty()) {
            Label l = new Label("Aucun avis client publié pour le moment.");
            l.getStyleClass().add("texte-secondaire");
            avisGrid.add(l, 0, 0);
            return;
        }
        int col = 0;
        int row = 0;
        for (AvisInfo a : avis) {
            VBox box = new VBox(6);
            box.getStyleClass().add("carte-grise");
            box.setPadding(new Insets(14, 16, 14, 16));
            GridPane.setHgrow(box, Priority.ALWAYS);

            HBox top = new HBox(10);
            top.setAlignment(Pos.CENTER_LEFT);
            Label nom = new Label(a.clientNom);
            nom.setStyle("-fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: #24192C;");
            HBox.setHgrow(nom, Priority.ALWAYS);
            nom.setMaxWidth(Double.MAX_VALUE);
            Label etoiles = new Label("★".repeat(Math.max(1, a.note)));
            etoiles.setStyle("-fx-text-fill: #351C4D; -fx-font-size: 13px;");
            top.getChildren().addAll(nom, etoiles);

            Label comm = new Label(a.commentaire != null ? a.commentaire : "");
            comm.setWrapText(true);
            comm.setStyle("-fx-font-size: 12px; -fx-text-fill: #4A4453;");

            box.getChildren().addAll(top, comm);
            avisGrid.add(box, col, row);
            col++;
            if (col == 2) {
                col = 0;
                row++;
            }
        }
    }

    @FXML
    private void retour() {
        if (modeApercuTechnicien) {
            SceneNavigator.naviguerContenu("/fxml/technicien/profil_technicien_pro.fxml", "profil_pro");
        } else {
            SceneNavigator.naviguerContenu("/fxml/client/recherche.fxml", "recherche");
        }
    }

    @FXML
    private void ouvrirGoogleMaps() {
        if (technicien == null || !Validator.estLienGoogleMaps(technicien.getLienLocalisation())) {
            AlertUtil.info("Ce technicien n'a pas encore renseigné de lien Google Maps valide.");
            return;
        }
        SceneNavigator.ouvrirLienExterne(technicien.getLienLocalisation());
    }

    @FXML
    private void ouvrirModalDemande() {
        Utilisateur u = Session.getUtilisateur();
        if (u == null || technicien == null) {
            return;
        }
        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.initOwner(SceneNavigator.getPrimaryStage());
        dialog.setTitle("Envoyer une demande à " + technicien.getNomComplet());

        TextField txtTitre = new TextField();
        txtTitre.setPromptText("Ex : Fuite de cuisine");
        txtTitre.getStyleClass().add("champ-pilule");

        TextArea txtDesc = new TextArea();
        txtDesc.setPromptText("Décrivez votre problème, votre localisation et vos disponibilités...");
        txtDesc.setPrefRowCount(4);
        txtDesc.getStyleClass().add("zone-texte-pilule");

        Button btnValider = new Button("Confirmer et envoyer");
        btnValider.getStyleClass().add("bouton-principal");
        btnValider.setMaxWidth(Double.MAX_VALUE);
        btnValider.setOnAction(e -> {
            try {
                demandeService.envoyerDemande(u.getId(), technicien.getId(), txtTitre.getText(), txtDesc.getText());
                AlertUtil.succes("Demande envoyée à " + technicien.getNomComplet() + " !");
                dialog.close();
            } catch (IllegalArgumentException ex) {
                AlertUtil.erreur(ex.getMessage());
            } catch (DataAccessException ex) {
                AlertUtil.erreur(ex);
            }
        });

        VBox root = new VBox(12,
                new Label("Titre du problème"), txtTitre,
                new Label("Description"), txtDesc,
                btnValider);
        root.setPadding(new Insets(20));
        root.setPrefWidth(420);
        root.setStyle("-fx-background-color: #FFFFFF;");
        Scene scene = new Scene(root);
        SceneNavigator.appliquerCss(scene);
        dialog.setScene(scene);
        dialog.showAndWait();
    }

    @FXML
    private void ouvrirModalSignalement() {
        Utilisateur u = Session.getUtilisateur();
        if (u == null || technicien == null) {
            return;
        }
        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.initOwner(SceneNavigator.getPrimaryStage());
        dialog.setTitle("Signaler " + technicien.getNomComplet());

        TextField txtMotif = new TextField();
        txtMotif.setPromptText("Motif obligatoire (ex : Retard répété, non-respect du devis...)");
        txtMotif.getStyleClass().add("champ-pilule");

        TextArea txtDetails = new TextArea();
        txtDetails.setPromptText("Précisez les faits constatés...");
        txtDetails.setPrefRowCount(4);
        txtDetails.getStyleClass().add("zone-texte-pilule");

        Button btnEnvoyer = new Button("Envoyer le signalement");
        btnEnvoyer.getStyleClass().add("bouton-principal");
        btnEnvoyer.setMaxWidth(Double.MAX_VALUE);
        btnEnvoyer.setOnAction(e -> {
            if (!Validator.estNonVide(txtMotif.getText())) {
                AlertUtil.erreur("Le motif du signalement est obligatoire.");
                return;
            }
            try {
                lectureDAO.creerReclamation(u.getId(), technicien.getId(),
                        txtMotif.getText().trim(), txtDetails.getText().trim());
                new NotificationService().envoyer(technicien.getId(), TypeNotification.SIGNALEMENT,
                        "Un signalement a été déposé concernant votre profil.", null);
                AlertUtil.succes("Signalement transmis à l'administrateur.");
                dialog.close();
            } catch (DataAccessException ex) {
                AlertUtil.erreur(ex);
            }
        });

        VBox root = new VBox(12,
                new Label("Motif du signalement *"), txtMotif,
                new Label("Détails"), txtDetails,
                btnEnvoyer);
        root.setPadding(new Insets(20));
        root.setPrefWidth(420);
        root.setStyle("-fx-background-color: #FFFFFF;");
        Scene scene = new Scene(root);
        SceneNavigator.appliquerCss(scene);
        dialog.setScene(scene);
        dialog.showAndWait();
    }

    /** DAO interne en lecture seule pour eviter tout couplage de compilation avec P4/P5/P6. */
    private static class ProfilLectureDAO extends BaseDAO {
        private static final DateTimeFormatter H_FMT = DateTimeFormatter.ofPattern("HH'h'mm");

        ProfilLectureDAO() {
            super("le profil public du technicien");
        }

        Map<JourSemaine, String> findDisponibilites(int technicienId) {
            Map<JourSemaine, String> map = new EnumMap<>(JourSemaine.class);
            queryList("SELECT jour_semaine, heure_debut, heure_fin FROM disponibilite WHERE technicien_id = ?",
                    rs -> {
                        JourSemaine j = getEnum(rs, "jour_semaine", JourSemaine.class);
                        var d = getTime(rs, "heure_debut");
                        var f = getTime(rs, "heure_fin");
                        if (j != null && d != null && f != null) {
                            map.put(j, d.format(H_FMT) + " - " + f.format(H_FMT));
                        }
                        return null;
                    }, technicienId);
            return map;
        }

        List<PhotoInfo> findPhotos(int technicienId) {
            return queryList("SELECT chemin, description FROM photo_travail WHERE technicien_id = ? ORDER BY id DESC",
                    rs -> new PhotoInfo(rs.getString("chemin"), rs.getString("description")), technicienId);
        }

        long countAvis(int technicienId) {
            return count("SELECT COUNT(*) FROM avis WHERE technicien_id = ?", technicienId);
        }

        List<AvisInfo> findAvis(int technicienId) {
            return queryList(
                    "SELECT u.nom_complet, a.note, a.commentaire FROM avis a "
                            + "JOIN utilisateur u ON a.client_id = u.id "
                            + "WHERE a.technicien_id = ? ORDER BY a.date_avis DESC, a.id DESC LIMIT 6",
                    rs -> new AvisInfo(rs.getString("nom_complet"), rs.getInt("note"), rs.getString("commentaire")),
                    technicienId);
        }

        void creerReclamation(int clientId, int technicienId, String motif, String description) {
            executeInsert(
                    "INSERT INTO reclamation (client_id, technicien_id, motif, description, statut) "
                            + "VALUES (?, ?, ?, ?, 'EN_ATTENTE')",
                    clientId, technicienId, motif, description);
        }
    }

    private record PhotoInfo(String chemin, String description) {}
    private record AvisInfo(String clientNom, int note, String commentaire) {}
}
