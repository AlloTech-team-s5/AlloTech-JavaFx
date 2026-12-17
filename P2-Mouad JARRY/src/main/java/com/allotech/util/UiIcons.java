package com.allotech.util;

import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.SVGPath;

/**
 * Fabrique d'icones vectorielles SVG, d'avatars et d'illustrations Figma en JavaFX pur
 * (sans dependance externe).
 */
public final class UiIcons {

    private UiIcons() {
    }

    public static SVGPath icone(String svgData, Color couleur, double taille) {
        SVGPath svg = new SVGPath();
        svg.setContent(svgData);
        svg.setFill(Color.TRANSPARENT);
        svg.setStroke(couleur);
        svg.setStrokeWidth(1.8);
        double scale = taille / 24.0;
        svg.setScaleX(scale);
        svg.setScaleY(scale);
        return svg;
    }

    public static SVGPath iconePleine(String svgData, Color couleur, double taille) {
        SVGPath svg = new SVGPath();
        svg.setContent(svgData);
        svg.setFill(couleur);
        double scale = taille / 24.0;
        svg.setScaleX(scale);
        svg.setScaleY(scale);
        return svg;
    }

    // Icones de navigation et actions (coordonnees 24x24)
    public static final String SEARCH = "M11 19a8 8 0 1 0 0-16 8 8 0 0 0 0 16z M21 21l-4.35-4.35";
    public static final String CHAT = "M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z";
    public static final String STAR = "M12 2l3.09 6.26L22 9.27l-5 4.87 1.18 6.88L12 17.77l-6.18 3.25L7 14.14 2 9.27l6.91-1.01L12 2z";
    public static final String SETTINGS = "M12 15a3 3 0 1 0 0-6 3 3 0 0 0 0 6z M19.4 15a1.65 1.65 0 0 0 .33 1.82l.06.06a2 2 0 1 1-2.83 2.83l-.06-.06a1.65 1.65 0 0 0-1.82-.33 1.65 1.65 0 0 0-1 1.51V21a2 2 0 1 1-4 0v-.09A1.65 1.65 0 0 0 9 19.4a1.65 1.65 0 0 0-1.82.33l-.06.06a2 2 0 1 1-2.83-2.83l.06-.06a1.65 1.65 0 0 0 .33-1.82 1.65 1.65 0 0 0-1.51-1H3a2 2 0 1 1 0-4h.09A1.65 1.65 0 0 0 4.6 9a1.65 1.65 0 0 0-.33-1.82l-.06-.06a2 2 0 1 1 2.83-2.83l.06.06a1.65 1.65 0 0 0 1.82.33H9a1.65 1.65 0 0 0 1-1.51V3a2 2 0 1 1 4 0v.09a1.65 1.65 0 0 0 1 1.51 1.65 1.65 0 0 0 1.82-.33l.06-.06a2 2 0 1 1 2.83 2.83l-.06.06a1.65 1.65 0 0 0-.33 1.82V9a1.65 1.65 0 0 0 1.51 1H21a2 2 0 1 1 0 4h-.09a1.65 1.65 0 0 0-1.51 1z";
    public static final String USER = "M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2 M12 11a4 4 0 1 0 0-8 4 4 0 0 0 0 8z";
    public static final String BELL = "M18 8A6 6 0 0 0 6 8c0 7-3 9-3 9h18s-3-2-3-9 M13.73 21a2 2 0 0 1-3.46 0";
    public static final String DASHBOARD = "M3 3h7v7H3z M14 3h7v7h-7z M14 14h7v7h-7z M3 14h7v7H3z";
    public static final String SHIELD_CHECK = "M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z M9 12l2 2 4-4";
    public static final String CARD = "M2 7a2 2 0 0 1 2-2h16a2 2 0 0 1 2 2v10a2 2 0 0 1-2 2H4a2 2 0 0 1-2-2V7z M2 10h20";
    public static final String LOGOUT = "M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4 M16 17l5-5-5-5 M21 12H9";
    public static final String LOCK = "M5 11h14a2 2 0 0 1 2 2v7a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-7a2 2 0 0 1 2-2z M7 11V7a5 5 0 0 1 10 0v4";
    public static final String MAIL = "M4 4h16c1.1 0 2 .9 2 2v12c0 1.1-.9 2-2 2H4c-1.1 0-2-.9-2-2V6c0-1.1.9-2 2-2z M22 6l-10 7L2 6";
    public static final String EYE = "M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z M12 15a3 3 0 1 0 0-6 3 3 0 0 0 0 6z";

    /**
     * Cree un avatar circulaire Figma : affiche la photo si elle existe, sinon une silhouette/initiale propre.
     */
    public static Node createAvatarNode(String photoPath, String nomComplet, double radius) {
        double size = radius * 2.0;
        StackPane conteneur = new StackPane();
        conteneur.setMinSize(size, size);
        conteneur.setPrefSize(size, size);
        conteneur.setMaxSize(size, size);
        conteneur.setStyle("-fx-background-color: #2E2B36; -fx-background-radius: " + radius + "px;");

        Image img = FileStorageUtil.chargerImage(photoPath, size, size);
        if (img != null && !img.isError()) {
            ImageView iv = new ImageView(img);
            iv.setFitWidth(size);
            iv.setFitHeight(size);
            iv.setPreserveRatio(false);
            Circle clip = new Circle(radius, radius, radius);
            iv.setClip(clip);
            conteneur.getChildren().add(iv);
            return conteneur;
        }

        // Silhouette Figma propre si aucune photo deposee
        Circle bg = new Circle(radius, Color.web("#2B2E36"));
        Circle tete = new Circle(radius * 0.28, Color.web("#F4F4F6"));
        tete.setTranslateY(-radius * 0.14);
        SVGPath buste = new SVGPath();
        buste.setContent("M -12 14 C -12 4, 12 4, 12 14 Z");
        buste.setFill(Color.web("#F4F4F6"));
        double s = radius / 22.0;
        buste.setScaleX(s);
        buste.setScaleY(s);
        buste.setTranslateY(radius * 0.34);

        StackPane avatar = new StackPane(bg, tete, buste);
        avatar.setClip(new Circle(radius, radius, radius));
        avatar.setMinSize(size, size);
        avatar.setPrefSize(size, size);
        avatar.setMaxSize(size, size);
        return avatar;
    }

    /**
     * Recree fidelement l'illustration vectorielle violette Figma des ecrans Connexion et Inscription
     * (2 techniciens avec engrenage, cle, halos violets et badges "Technicien agree").
     */
    public static StackPane createAuthIllustration() {
        Pane canvas = new Pane();
        canvas.setPrefSize(340, 290);
        canvas.setMinSize(340, 290);
        canvas.setMaxSize(340, 290);

        // Halo central et ombre au sol
        Circle halo = new Circle(170, 145, 92, Color.web("#592A70", 0.55));
        Rectangle ombre = new Rectangle(70, 240, 200, 16);
        ombre.setArcWidth(16);
        ombre.setArcHeight(16);
        ombre.setFill(Color.web("#231036", 0.7));

        // Engrenages decoratifs
        Node gearTopLeft = createGear(62, 74, 16, Color.web("#A860B3"));
        Node gearCenter = createGear(172, 164, 24, Color.web("#B76EB8"));
        Node gearBottomRight = createGear(268, 224, 14, Color.web("#A860B3"));

        // Technicien gauche (chemise mauve, pantalon sombre)
        Group techLeft = new Group();
        Circle headL = new Circle(115, 76, 17, Color.web("#351C4D"));
        headL.setStroke(Color.web("#FFFFFF"));
        headL.setStrokeWidth(1.5);
        SVGPath hairL = new SVGPath();
        hairL.setContent("M 98 73 C 99 54, 132 54, 133 73 C 125 66, 106 66, 98 73 Z");
        hairL.setFill(Color.web("#D39DD8"));
        Polygon torsoL = new Polygon(92, 102, 138, 102, 145, 162, 88, 162);
        torsoL.setFill(Color.web("#B76EB8"));
        torsoL.setStroke(Color.web("#FFFFFF"));
        torsoL.setStrokeWidth(1.2);
        Polygon pantsL = new Polygon(91, 162, 141, 162, 146, 242, 88, 242);
        pantsL.setFill(Color.web("#29143D"));
        pantsL.setStroke(Color.web("#FFFFFF"));
        pantsL.setStrokeWidth(1.2);
        Line splitL = new Line(116, 175, 116, 242);
        splitL.setStroke(Color.web("#FFFFFF"));
        splitL.setStrokeWidth(1.2);
        Circle eyeL1 = new Circle(109, 77, 1.5, Color.WHITE);
        Circle eyeL2 = new Circle(120, 77, 1.5, Color.WHITE);
        techLeft.getChildren().addAll(pantsL, splitL, torsoL, headL, hairL, eyeL1, eyeL2);

        // Technicien droite (chemise lavande clair, cle)
        Group techRight = new Group();
        Circle headR = new Circle(225, 72, 17, Color.web("#351C4D"));
        headR.setStroke(Color.web("#FFFFFF"));
        headR.setStrokeWidth(1.5);
        SVGPath hairR = new SVGPath();
        hairR.setContent("M 207 74 C 206 50, 244 50, 243 74 C 235 60, 214 60, 207 74 Z");
        hairR.setFill(Color.web("#C784CC"));
        Polygon torsoR = new Polygon(202, 98, 248, 98, 255, 162, 198, 162);
        torsoR.setFill(Color.web("#F6D5F7"));
        torsoR.setStroke(Color.web("#FFFFFF"));
        torsoR.setStrokeWidth(1.2);
        Polygon pantsR = new Polygon(200, 162, 251, 162, 256, 242, 197, 242);
        pantsR.setFill(Color.web("#29143D"));
        pantsR.setStroke(Color.web("#FFFFFF"));
        pantsR.setStrokeWidth(1.2);
        Line splitR = new Line(226, 175, 226, 242);
        splitR.setStroke(Color.web("#FFFFFF"));
        splitR.setStrokeWidth(1.2);
        Circle eyeR1 = new Circle(219, 73, 1.5, Color.WHITE);
        Circle eyeR2 = new Circle(230, 73, 1.5, Color.WHITE);
        techRight.getChildren().addAll(pantsR, splitR, torsoR, headR, hairR, eyeR1, eyeR2);

        // Petits points scintillants
        Circle dot1 = new Circle(175, 58, 2.5, Color.web("#B76EB8"));
        Circle dot2 = new Circle(275, 145, 2.8, Color.web("#B76EB8"));
        Circle dot3 = new Circle(72, 202, 2.5, Color.web("#B76EB8"));

        // Badges pilules flottants "● Technicien agrée"
        HBox badgeTop = createFloatingBadge("Technicien agréé");
        badgeTop.setLayoutX(12);
        badgeTop.setLayoutY(36);

        HBox badgeBottom = createFloatingBadge("Technicien agréé");
        badgeBottom.setLayoutX(212);
        badgeBottom.setLayoutY(222);

        canvas.getChildren().addAll(
                halo, ombre,
                gearTopLeft, gearBottomRight,
                techLeft, techRight, gearCenter,
                dot1, dot2, dot3,
                badgeTop, badgeBottom
        );

        StackPane wrapper = new StackPane(canvas);
        wrapper.setAlignment(Pos.CENTER);
        return wrapper;
    }

    private static HBox createFloatingBadge(String texte) {
        Circle dot = new Circle(3.5, Color.web("#351C4D"));
        Label lbl = new Label(texte);
        lbl.setStyle("-fx-text-fill: #351C4D; -fx-font-size: 11px; -fx-font-weight: bold;");
        HBox box = new HBox(6, dot, lbl);
        box.setAlignment(Pos.CENTER);
        box.setStyle("-fx-background-color: #F6D5F7; -fx-background-radius: 14px; -fx-padding: 5px 12px;"
                + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.20), 8, 0, 0, 2);");
        return box;
    }

    private static Node createGear(double cx, double cy, double r, Color color) {
        Group g = new Group();
        for (int i = 0; i < 8; i++) {
            double angle = i * 45.0;
            Rectangle dent = new Rectangle(-3, -(r + 5), 6, r * 2 + 10);
            dent.setArcWidth(2);
            dent.setArcHeight(2);
            dent.setFill(color);
            dent.setRotate(angle);
            g.getChildren().add(dent);
        }
        Circle outer = new Circle(0, 0, r, color);
        Circle inner = new Circle(0, 0, r * 0.42, Color.web("#3D1B4E"));
        g.getChildren().addAll(outer, inner);
        g.setLayoutX(cx);
        g.setLayoutY(cy);
        return g;
    }
}
