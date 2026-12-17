package com.allotech.controller;

import com.allotech.model.Disponibilite;
import com.allotech.model.JourSemaine;
import com.allotech.model.PhotoTravail;
import com.allotech.model.Technicien;
import com.allotech.model.Utilisateur;
import com.allotech.service.Session;
import com.allotech.service.TechnicienService;
import com.allotech.util.AlertUtil;
import com.allotech.util.DataAccessException;
import com.allotech.util.FileStorageUtil;
import com.allotech.util.UiIcons;
import com.allotech.util.Validator;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

import java.io.File;
import java.nio.file.Path;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Controleur de l'ecran "Mon profil professionnel" du technicien (Figma 04, RF20-RF22).
 */
public class ProfilProTechnicienController {

    private static final DateTimeFormatter FMT_HEURE = DateTimeFormatter.ofPattern("HH:mm");

    @FXML private StackPane avatarContainer;
    @FXML private Label lblNomCarte;
    @FXML private Label lblCategorieScore;
    @FXML private TextField txtNomComplet;
    @FXML private TextField txtVille;
    @FXML private TextField txtExperience;
    @FXML private TextField txtLienMaps;
    @FXML private Button btnCv;
    @FXML private HBox horairesContainer;
    @FXML private FlowPane galerieContainer;

    private final TechnicienService technicienService = new TechnicienService();
    private final Map<JourSemaine, TextField[]> champsHoraires = new EnumMap<>(JourSemaine.class);
    private Technicien technicien;

    @FXML
    private void initialize() {
        Utilisateur u = Session.getUtilisateur();
        if (u == null) {
            return;
        }
        try {
            technicien = technicienService.chargerProfil(u.getId());
            remplirInfos();
            construireGrilleHoraires();
            chargerGalerie();
        } catch (DataAccessException | IllegalArgumentException e) {
            AlertUtil.erreur(e.getMessage());
        }
    }

    private void remplirInfos() {
        avatarContainer.getChildren().setAll(
                UiIcons.createAvatarNode(technicien.getPhoto(), technicien.getNomComplet(), 38));
        lblNomCarte.setText(technicien.getNomComplet());
        lblCategorieScore.setText(String.format(Locale.US, "%s · ★ %.1f/5",
                technicien.getCategorieNom(), technicien.getScoreMoyenne()));

        txtNomComplet.setText(technicien.getNomComplet());
        txtVille.setText(technicien.getVille() != null ? technicien.getVille() : "");
        txtExperience.setText(technicien.getExperience() != null ? technicien.getExperience() : "");
        txtLienMaps.setText(technicien.getLienLocalisation() != null ? technicien.getLienLocalisation() : "");
        btnCv.setText(Validator.estNonVide(technicien.getCv()) ? "CV joint · Consulter / Changer" : "Déposer un CV");
    }

    private void construireGrilleHoraires() {
        horairesContainer.getChildren().clear();
        champsHoraires.clear();

        Map<JourSemaine, Disponibilite> existants = new EnumMap<>(JourSemaine.class);
        for (Disponibilite d : technicienService.listerDisponibilites(technicien.getId())) {
            existants.putIfAbsent(d.getJourSemaine(), d);
        }

        for (JourSemaine jour : JourSemaine.values()) {
            Disponibilite d = existants.get(jour);
            boolean actif = d != null;

            VBox carteJour = new VBox(6);
            carteJour.getStyleClass().add(actif ? "carte-jour" : "carte-jour-inactif");
            carteJour.setPrefWidth(120);
            HBox.setHgrow(carteJour, Priority.ALWAYS);

            Label lblJour = new Label(jour.getLibelle());
            lblJour.setStyle("-fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: #24192C;");

            Label lblDeb = new Label("Début");
            lblDeb.getStyleClass().add("texte-secondaire");
            TextField tfDebut = new TextField(actif ? d.getHeureDebut().format(FMT_HEURE) : "—");
            tfDebut.setStyle("-fx-background-color: #FFFFFF; -fx-background-radius: 14px; -fx-padding: 6px 10px; -fx-font-size: 12px;");

            Label lblFin = new Label("Fin");
            lblFin.getStyleClass().add("texte-secondaire");
            TextField tfFin = new TextField(actif ? d.getHeureFin().format(FMT_HEURE) : "—");
            tfFin.setStyle("-fx-background-color: #FFFFFF; -fx-background-radius: 14px; -fx-padding: 6px 10px; -fx-font-size: 12px;");

            champsHoraires.put(jour, new TextField[]{tfDebut, tfFin});
            carteJour.getChildren().addAll(lblJour, lblDeb, tfDebut, lblFin, tfFin);
            horairesContainer.getChildren().add(carteJour);
        }
    }

    private void chargerGalerie() {
        galerieContainer.getChildren().clear();
        List<PhotoTravail> photos = technicienService.listerPhotos(technicien.getId());
        if (photos.isEmpty()) {
            Label l = new Label("Aucune photo ajoutée. Cliquez sur « + Ajouter » pour présenter vos réalisations.");
            l.getStyleClass().add("texte-secondaire");
            galerieContainer.getChildren().add(l);
            return;
        }
        for (PhotoTravail p : photos) {
            VBox item = new VBox(6);
            item.setPrefWidth(210);
            StackPane cadre = new StackPane();
            cadre.setPrefSize(210, 112);
            cadre.setStyle("-fx-background-color: #E8E8EC; -fx-background-radius: 12px;");

            Image img = FileStorageUtil.chargerImage(p.getChemin(), 210, 112);
            if (img != null && !img.isError()) {
                ImageView iv = new ImageView(img);
                iv.setFitWidth(210);
                iv.setFitHeight(112);
                iv.setPreserveRatio(false);
                cadre.getChildren().add(iv);
            } else {
                Label lbl = new Label("Photo travaux");
                lbl.getStyleClass().add("texte-secondaire");
                cadre.getChildren().add(lbl);
            }

            HBox footer = new HBox(8);
            footer.setAlignment(Pos.CENTER_LEFT);
            Label desc = new Label(p.getDescription() != null ? p.getDescription() : "Réalisation");
            desc.getStyleClass().add("texte-secondaire");
            HBox.setHgrow(desc, Priority.ALWAYS);
            desc.setMaxWidth(Double.MAX_VALUE);

            Button btnSuppr = new Button("Supprimer");
            btnSuppr.setStyle("-fx-background-color: transparent; -fx-text-fill: #B91C1C; -fx-font-weight: bold; -fx-font-size: 11px; -fx-cursor: hand;");
            btnSuppr.setOnAction(e -> {
                if (AlertUtil.confirmer("Supprimer cette photo de travaux ?")) {
                    technicienService.supprimerPhotoTravail(p.getId());
                    chargerGalerie();
                }
            });

            footer.getChildren().addAll(desc, btnSuppr);
            item.getChildren().addAll(cadre, footer);
            galerieContainer.getChildren().add(item);
        }
    }

    @FXML
    private void gererCv() {
        Path p = FileStorageUtil.resoudreChemin(technicien.getCv());
        if (p != null && AlertUtil.confirmer("Voulez-vous consulter votre CV actuel (Oui) ou le remplacer (Non) ?")) {
            SceneNavigator.ouvrirLienExterne(p.toUri().toString());
            return;
        }
        FileChooser fc = new FileChooser();
        fc.setTitle("Choisir un nouveau CV");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Documents", "*.pdf", "*.doc", "*.docx", "*.png", "*.jpg"));
        File f = fc.showOpenDialog(SceneNavigator.getPrimaryStage());
        if (f != null) {
            technicien.setCv(FileStorageUtil.sauvegarderFichier(f, "cv"));
            btnCv.setText("CV joint ✓ (Pensez à enregistrer)");
        }
    }

    @FXML
    private void testerLienMaps() {
        if (Validator.estLienGoogleMaps(txtLienMaps.getText())) {
            SceneNavigator.ouvrirLienExterne(txtLienMaps.getText());
        } else {
            AlertUtil.info("Saisissez un lien Google Maps valide (ex : https://www.google.com/maps/place/Casablanca).");
        }
    }

    @FXML
    private void ajouterPhoto() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Ajouter une photo de travaux");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg"));
        File f = fc.showOpenDialog(SceneNavigator.getPrimaryStage());
        if (f == null) {
            return;
        }
        TextInputDialog dlg = new TextInputDialog("Réalisation");
        dlg.setTitle("Description de la photo");
        dlg.setHeaderText(null);
        dlg.setContentText("Légende (ex : Salle de bain, Cuisine...) :");
        String desc = dlg.showAndWait().orElse("Réalisation");

        try {
            String chemin = FileStorageUtil.sauvegarderFichier(f, "travaux");
            technicienService.ajouterPhotoTravail(technicien.getId(), chemin, desc);
            chargerGalerie();
        } catch (IllegalArgumentException e) {
            AlertUtil.erreur(e.getMessage());
        } catch (DataAccessException e) {
            AlertUtil.erreur(e);
        }
    }

    @FXML
    private void enregistrerTout() {
        try {
            List<Disponibilite> nouveaux = lireHorairesDepuisGrille();
            technicien = technicienService.enregistrerProfilEtHoraires(
                    technicien.getId(),
                    txtNomComplet.getText(),
                    txtVille.getText(),
                    txtExperience.getText(),
                    technicien.getCv(),
                    txtLienMaps.getText(),
                    technicien.getPhoto(),
                    nouveaux
            );
            Session.connecter(technicien);
            SceneNavigator.rafraichirShellUtilisateur();
            remplirInfos();
            construireGrilleHoraires();
            AlertUtil.succes("Votre profil et vos horaires ont été enregistrés.");
        } catch (IllegalArgumentException e) {
            AlertUtil.erreur(e.getMessage());
        } catch (DataAccessException e) {
            AlertUtil.erreur(e);
        }
    }

    @FXML
    private void apercuProfilPublic() {
        Session.setParam("profilPublicTechnicienId", technicien.getId());
        Session.setParam("profilPublicApercu", Boolean.TRUE);
        SceneNavigator.naviguerContenu("/fxml/client/profil_technicien_public.fxml", "profil_pro");
    }

    private List<Disponibilite> lireHorairesDepuisGrille() {
        List<Disponibilite> liste = new ArrayList<>();
        for (Map.Entry<JourSemaine, TextField[]> entry : champsHoraires.entrySet()) {
            JourSemaine jour = entry.getKey();
            String sDeb = entry.getValue()[0].getText().trim();
            String sFin = entry.getValue()[1].getText().trim();
            if (estIndisponible(sDeb) && estIndisponible(sFin)) {
                continue;
            }
            if (estIndisponible(sDeb) || estIndisponible(sFin)) {
                throw new IllegalArgumentException(
                        "Veuillez saisir les deux heures (début et fin) pour " + jour.getLibelle() + ", ou « — ».");
            }
            LocalTime deb = parseHeure(sDeb, jour);
            LocalTime fin = parseHeure(sFin, jour);
            liste.add(new Disponibilite(technicien.getId(), jour, deb, fin));
        }
        return liste;
    }

    private static boolean estIndisponible(String txt) {
        return txt.isEmpty() || "-".equals(txt) || "—".equals(txt);
    }

    private static LocalTime parseHeure(String texte, JourSemaine jour) {
        String norm = texte.replace('h', ':').replace('H', ':');
        if (norm.endsWith(":")) {
            norm += "00";
        }
        try {
            return LocalTime.parse(norm, DateTimeFormatter.ofPattern("H:mm"));
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(
                    "Format d'heure invalide pour " + jour.getLibelle() + " (« " + texte + " »). Exemple : 08:00 ou 08h30.");
        }
    }
}
