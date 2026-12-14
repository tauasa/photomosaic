package org.tauasa.apps.photomosaic;

import javafx.application.HostServices;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.Properties;

/**
 * Help > About, laid out like the web app's About dialog: icon, name, version, a
 * one-line description, links to the source and the policies, and the copyright.
 */
final class AboutDialog {

    static final String PROJECT_URL = "https://github.com/tauasa/photomosaic";
    static final String PRIVACY_URL = "https://tauasa.org/photomosaic/privacy.html";
    static final String TERMS_URL = "https://tauasa.org/photomosaic/terms.html";
    static final String AUTHOR_URL = "https://tauasa.org/";

    /** From pom.xml, written into app.properties at build time. */
    static final String VERSION = loadVersion();

    private AboutDialog() {
    }

    static void show(Window owner, HostServices hostServices) {
        Stage dialog = new Stage();
        dialog.initOwner(owner);
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setResizable(false);
        dialog.setTitle("About Photomosaic");

        VBox root = new VBox();
        root.getStyleClass().add("about-pane");
        root.setAlignment(Pos.TOP_CENTER);

        URL iconUrl = AboutDialog.class.getResource(AppIcon.DIR + "icon-128.png");
        if (iconUrl != null) {
            ImageView icon = new ImageView(new Image(iconUrl.toExternalForm()));
            icon.setFitWidth(56);
            icon.setFitHeight(56);
            icon.setSmooth(true);
            Rectangle corners = new Rectangle(56, 56);
            corners.setArcWidth(24);
            corners.setArcHeight(24);
            icon.setClip(corners);
            VBox.setMargin(icon, new Insets(0, 0, 10, 0));
            root.getChildren().add(icon);
        }

        Label name = styled(new Label("Photomosaic"), "about-name");
        Label version = styled(new Label("Version " + VERSION), "about-version");
        VBox.setMargin(version, new Insets(2, 0, 10, 0));
        Label description = styled(new Label("Recreate a photo out of a grid of your own photos."), "about-sub");
        VBox.setMargin(description, new Insets(0, 0, 16, 0));

        VBox links = new VBox(6,
                link("Source code on GitHub", PROJECT_URL, hostServices),
                link("Privacy Policy", PRIVACY_URL, hostServices),
                link("Terms of Usage", TERMS_URL, hostServices));
        links.getStyleClass().add("about-links");
        links.setAlignment(Pos.CENTER);
        VBox.setMargin(links, new Insets(0, 0, 16, 0));

        Hyperlink copyright = link("© 2026 Tauasa Timoteo", AUTHOR_URL, hostServices);
        HBox copyLine = new HBox(copyright, styled(new Label(" · MIT License"), "about-copy"));
        copyLine.getStyleClass().add("about-copy");
        copyLine.setAlignment(Pos.BASELINE_CENTER);

        Button close = new Button("Close");
        close.getStyleClass().add("ghost");
        close.setMaxWidth(Double.MAX_VALUE);
        close.setDefaultButton(true);
        close.setCancelButton(true);   // Esc closes it too
        close.setOnAction(e -> dialog.close());
        VBox.setMargin(close, new Insets(18, 0, 0, 0));

        root.getChildren().addAll(name, version, description, links, copyLine, close);

        Scene scene = new Scene(root);
        Theme.apply(scene);
        dialog.setScene(scene);
        dialog.showAndWait();
    }

    private static Hyperlink link(String text, String url, HostServices hostServices) {
        Hyperlink link = new Hyperlink(text);
        link.setOnAction(e -> hostServices.showDocument(url));
        return link;
    }

    private static Label styled(Label label, String styleClass) {
        label.getStyleClass().add(styleClass);
        return label;
    }

    private static String loadVersion() {
        Properties properties = new Properties();
        try (InputStream in = AboutDialog.class.getResourceAsStream("app.properties")) {
            if (in != null) {
                properties.load(in);
            }
        } catch (IOException e) {
            // Fall through to the default.
        }
        return properties.getProperty("version", "dev");
    }
}
