package com.allotech.controller;

import com.allotech.model.Disponibilite;
import com.allotech.model.JourSemaine;
import com.allotech.model.PhotoTravail;
import com.allotech.model.TechnicienProfilInfo;
import com.allotech.service.TechnicienService;
import com.allotech.util.AlertUtil;
import com.allotech.util.DataAccessException;
import com.allotech.util.FileStorageUtil;
import com.allotech.util.Validator;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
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
 * Controleur de l'ecran « Mon profil professionnel » du technicien (RF20, RF21, RF22, RG15).
 */
public class ProfilProTechnicienController {

    private static final DateTimeFormatter FMT_HEURE = DateTimeFormatter.ofPattern("HH:mm");

    @FXML private ImageView imgPhotoProfil;
    @FXML private Label lblInitiales;
    @FXML private Label lblNomEntete;
    @FXML private Label lblMetierScore;

    @FXML private TextField txtNomComplet;
    @FXML private TextField txtVille;
    @FXML private TextArea txtExperience;
    @FXML private Label lblCv;
    @FXML private TextField txtLienMaps;

    @FXML private HBox grilleHoraires;
    @FXML private FlowPane galeriePhotos;

    private final TechnicienService technicienService = new TechnicienService();
    private final Map<JourSemaine, LigneHoraire> lignesHoraires = new EnumMap<>(JourSemaine.class);

    private int technicienId;
    private String cheminCv;
    private String cheminPhoto;
    private Runnable onApercuPublic;

    private static class LigneHoraire {
        final CheckBox actif;
        final TextField debut;
        final TextField fin;

        LigneHoraire(CheckBox actif, TextField debut, TextField fin) {
            this.actif = actif;
            this.debut = debut;
            this.fin = fin;
        }
    }

    public void setOnApercuPublic(Runnable callback) {
        this.onApercuPublic = callback;
    }

    @FXML
    private void initialize() {
        construireGrilleHoraires();
        initTechnicien(P4Context.technicienId());
    }

    public void initTechnicien(int technicienId) {
        this.technicienId = technicienId;
        chargerDonnees();
    }

    private void construireGrilleHoraires() {
        grilleHoraires.getChildren().clear();
        lignesHoraires.clear();
        for (JourSemaine jour : JourSemaine.values()) {
            CheckBox chk = new CheckBox(jour.getLibelle());
            chk.setStyle("-fx-font-weight: bold; -fx-text-fill: #351C4D;");

            TextField txtDebut = new TextField("08:00");
            txtDebut.setPromptText("HH:mm");
            txtDebut.setPrefWidth(82);
            txtDebut.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #D8CEDE; -fx-border-radius: 6; -fx-padding: 5;");

            TextField txtFin = new TextField("18:30");
            txtFin.setPromptText("HH:mm");
            txtFin.setPrefWidth(82);
            txtFin.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #D8CEDE; -fx-border-radius: 6; -fx-padding: 5;");

            chk.selectedProperty().addListener((obs, oldV, selected) -> {
                txtDebut.setDisable(!selected);
                txtFin.setDisable(!selected);
            });
            txtDebut.setDisable(true);
            txtFin.setDisable(true);

            VBox carteJour = new VBox(6,
                    chk,
                    new Label("Début"),
                    txtDebut,
                    new Label("Fin"),
                    txtFin
            );
            carteJour.setPadding(new Insets(10));
            carteJour.setPrefWidth(118);
            carteJour.setStyle("-fx-background-color: #FAF7FC; -fx-border-color: #EADCF0; -fx-border-radius: 10; -fx-background-radius: 10;");

            grilleHoraires.getChildren().add(carteJour);
            lignesHoraires.put(jour, new LigneHoraire(chk, txtDebut, txtFin));
        }
    }

    private void chargerDonnees() {
        if (technicienId <= 0) {
            return;
        }
        try {
            TechnicienProfilInfo profil = technicienService.chargerProfil(technicienId);
            lblNomEntete.setText(profil.getNomComplet());
            lblMetierScore.setText(String.format(Locale.US, "%s  •  ★ %.1f / 5",
                    profil.getCategorieNom(), profil.getScoreMoyenne()));

            txtNomComplet.setText(profil.getNomComplet());
            txtVille.setText(profil.getVille() != null ? profil.getVille() : "");
            txtExperience.setText(profil.getExperience() != null ? profil.getExperience() : "");
            txtLienMaps.setText(profil.getLienLocalisation() != null ? profil.getLienLocalisation() : "");
            cheminCv = profil.getCv();
            cheminPhoto = profil.getPhoto();
            lblCv.setText(FileStorageUtil.nomFichier(cheminCv, "Aucun CV"));
            afficherPhoto(profil.getNomComplet(), cheminPhoto);

            List<Disponibilite> dispos = technicienService.listerDisponibilites(technicienId);
            for (JourSemaine j : JourSemaine.values()) {
                LigneHoraire ligne = lignesHoraires.get(j);
                Disponibilite trouve = dispos.stream()
                        .filter(d -> d.getJourSemaine() == j)
                        .findFirst()
                        .orElse(null);
                if (trouve != null) {
                    ligne.actif.setSelected(true);
                    ligne.debut.setText(trouve.getHeureDebut().format(FMT_HEURE));
                    ligne.fin.setText(trouve.getHeureFin().format(FMT_HEURE));
                } else {
                    ligne.actif.setSelected(false);
                    ligne.debut.setText("08:00");
                    ligne.fin.setText("18:30");
                }
            }
            rafraichirGalerie();
        } catch (IllegalArgumentException e) {
            AlertUtil.erreur(e.getMessage());
        } catch (DataAccessException e) {
            AlertUtil.erreur(e);
        }
    }

    private void afficherPhoto(String nomComplet, String chemin) {
        if (FileStorageUtil.existe(chemin)) {
            Path p = FileStorageUtil.resoudre(chemin);
            imgPhotoProfil.setImage(new Image(p.toUri().toString(), 74, 74, true, true));
            imgPhotoProfil.setVisible(true);
            lblInitiales.setVisible(false);
        } else {
            imgPhotoProfil.setImage(null);
            imgPhotoProfil.setVisible(false);
            String init = (nomComplet != null && !nomComplet.isBlank())
                    ? nomComplet.trim().substring(0, Math.min(2, nomComplet.trim().length())).toUpperCase()
                    : "T";
            lblInitiales.setText(init);
            lblInitiales.setVisible(true);
        }
    }

    private void rafraichirGalerie() {
        galeriePhotos.getChildren().clear();
        List<PhotoTravail> photos = technicienService.listerPhotosTravaux(technicienId);
        if (photos.isEmpty()) {
            Label vide = new Label("Aucune photo ajoutée. Cliquez sur « + Ajouter » pour présenter vos réalisations.");
            vide.setStyle("-fx-text-fill: #6B6472;");
            galeriePhotos.getChildren().add(vide);
            return;
        }
        for (PhotoTravail photo : photos) {
            VBox carte = new VBox(8);
            carte.setPrefWidth(190);
            carte.setPadding(new Insets(10));
            carte.setStyle("-fx-background-color: #FAF7FC; -fx-border-color: #EADCF0; -fx-border-radius: 10; -fx-background-radius: 10;");

            if (FileStorageUtil.existe(photo.getChemin())) {
                Path p = FileStorageUtil.resoudre(photo.getChemin());
                ImageView iv = new ImageView(new Image(p.toUri().toString(), 170, 110, true, true));
                carte.getChildren().add(iv);
            } else {
                StackPane placeholder = new StackPane(new Label(FileStorageUtil.nomFichier(photo.getChemin(), "Photo")));
                placeholder.setPrefSize(170, 95);
                placeholder.setStyle("-fx-background-color: #F6D5F7; -fx-background-radius: 8;");
                carte.getChildren().add(placeholder);
            }

            Label desc = new Label(photo.getDescription() != null ? photo.getDescription() : "Réalisation");
            desc.setStyle("-fx-font-weight: bold; -fx-text-fill: #351C4D; -fx-font-size: 12px;");
            desc.setWrapText(true);

            Button btnSuppr = new Button("Supprimer");
            btnSuppr.setStyle("-fx-background-color: transparent; -fx-text-fill: #B91C1C; -fx-font-weight: bold; -fx-cursor: hand;");
            btnSuppr.setOnAction(e -> supprimerPhoto(photo));

            Region sp = new Region();
            HBox.setHgrow(sp, Priority.ALWAYS);
            HBox bas = new HBox(6, desc, sp, btnSuppr);
            bas.setAlignment(Pos.CENTER_LEFT);
            carte.getChildren().add(bas);

            galeriePhotos.getChildren().add(carte);
        }
    }

    @FXML
    private void choisirPhotoProfil() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Choisir une photo de profil");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg"));
        File f = fc.showOpenDialog(txtNomComplet.getScene().getWindow());
        if (f == null) {
            return;
        }
        try {
            cheminPhoto = FileStorageUtil.copierVersStockage(f, "photos");
            afficherPhoto(txtNomComplet.getText(), cheminPhoto);
        } catch (IOException | RuntimeException e) {
            AlertUtil.erreur("Impossible d'enregistrer la photo : " + e.getMessage());
        }
    }

    @FXML
    private void choisirCv() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Mettre à jour votre CV");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Documents PDF / Images", "*.pdf", "*.png", "*.jpg", "*.jpeg"));
        File f = fc.showOpenDialog(txtNomComplet.getScene().getWindow());
        if (f == null) {
            return;
        }
        try {
            cheminCv = FileStorageUtil.copierVersStockage(f, "cv");
            lblCv.setText(FileStorageUtil.nomFichier(cheminCv, "CV"));
        } catch (IOException | RuntimeException e) {
            AlertUtil.erreur("Impossible d'enregistrer le CV : " + e.getMessage());
        }
    }

    @FXML
    private void consulterCv() {
        P4Context.ouvrirFichier(cheminCv);
    }

    @FXML
    private void testerLienMaps() {
        String lien = txtLienMaps.getText();
        if (!Validator.estLienGoogleMaps(lien)) {
            AlertUtil.erreur("Veuillez saisir un lien Google Maps valide en HTTPS.");
            return;
        }
        P4Context.ouvrirLien(lien);
    }

    @FXML
    private void ajouterPhotoTravail() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Ajouter une photo de réalisation");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg"));
        File f = fc.showOpenDialog(txtNomComplet.getScene().getWindow());
        if (f == null) {
            return;
        }
        try {
            String chemin = FileStorageUtil.copierVersStockage(f, "travaux");
            TextInputDialog dialog = new TextInputDialog();
            dialog.setTitle("Description de la photo");
            dialog.setHeaderText("Décrivez brièvement ce travail (facultatif)");
            dialog.setContentText("Légende :");
            String desc = dialog.showAndWait().orElse("");
            technicienService.ajouterPhotoTravail(technicienId, chemin, desc);
            rafraichirGalerie();
        } catch (IOException | IllegalArgumentException e) {
            AlertUtil.erreur(e.getMessage());
        } catch (DataAccessException e) {
            AlertUtil.erreur(e);
        }
    }

    private void supprimerPhoto(PhotoTravail photo) {
        if (!AlertUtil.confirmer("Supprimer cette photo de votre galerie ?")) {
            return;
        }
        try {
            technicienService.supprimerPhotoTravail(photo.getId(), technicienId);
            rafraichirGalerie();
        } catch (IllegalArgumentException e) {
            AlertUtil.erreur(e.getMessage());
        } catch (DataAccessException e) {
            AlertUtil.erreur(e);
        }
    }

    @FXML
    private void enregistrerTout() {
        try {
            List<Disponibilite> creneaux = new ArrayList<>();
            for (JourSemaine jour : JourSemaine.values()) {
                LigneHoraire ligne = lignesHoraires.get(jour);
                if (ligne.actif.isSelected()) {
                    LocalTime debut = parseHeure(ligne.debut.getText(), jour);
                    LocalTime fin = parseHeure(ligne.fin.getText(), jour);
                    creneaux.add(new Disponibilite(technicienId, jour, debut, fin));
                }
            }
            technicienService.mettreAJourProfil(
                    technicienId,
                    txtNomComplet.getText(),
                    txtVille.getText(),
                    txtExperience.getText(),
                    cheminCv,
                    cheminPhoto,
                    txtLienMaps.getText()
            );
            technicienService.enregistrerTableauHoraires(technicienId, creneaux);
            lblNomEntete.setText(txtNomComplet.getText().trim());
            AlertUtil.succes("Votre profil professionnel et vos horaires de disponibilité ont été enregistrés.");
        } catch (IllegalArgumentException e) {
            AlertUtil.erreur(e.getMessage());
        } catch (DataAccessException e) {
            AlertUtil.erreur(e);
        }
    }

    @FXML
    private void ouvrirApercuPublic() {
        if (onApercuPublic != null) {
            onApercuPublic.run();
            return;
        }
        TechnicienProfilInfo p = technicienService.chargerProfil(technicienId);
        List<Disponibilite> dispos = technicienService.listerDisponibilites(technicienId);

        VBox box = new VBox(10);
        box.setPadding(new Insets(20));
        Label titre = new Label(p.getNomComplet() + " — " + p.getCategorieNom());
        titre.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #351C4D;");
        Label info = new Label((p.getVille() != null ? p.getVille() : "") + "  •  ★ " + p.getScoreMoyenne() + "/5");
        Label exp = new Label(p.getExperience() != null ? p.getExperience() : "");
        exp.setWrapText(true);
        Label horairesTitre = new Label("Disponibilités :");
        horairesTitre.setStyle("-fx-font-weight: bold;");
        StringBuilder sb = new StringBuilder();
        for (Disponibilite d : dispos) {
            sb.append("• ").append(d.getJourSemaine().getLibelle())
                    .append(" : ").append(d.getHeureDebut().format(FMT_HEURE))
                    .append(" - ").append(d.getHeureFin().format(FMT_HEURE)).append("\n");
        }
        Label horaires = new Label(sb.isEmpty() ? "Aucun créneau enregistré." : sb.toString());
        Label noteConf = new Label("Confidentialité : ni téléphone ni CIN ne sont affichés publiquement.");
        noteConf.setStyle("-fx-text-fill: #6B6472; -fx-font-size: 11px;");
        box.getChildren().addAll(titre, info, exp, horairesTitre, horaires, noteConf);

        Stage st = new Stage();
        st.initModality(Modality.APPLICATION_MODAL);
        st.setTitle("Aperçu de mon profil public");
        st.setScene(new Scene(box, 460, 360));
        st.showAndWait();
    }

    private static LocalTime parseHeure(String texte, JourSemaine jour) {
        try {
            return LocalTime.parse(texte.trim(), FMT_HEURE);
        } catch (DateTimeParseException | NullPointerException e) {
            throw new IllegalArgumentException(
                    "Format d'heure invalide pour " + jour.getLibelle() + " (attendu HH:mm, ex : 08:30).");
        }
    }
}
