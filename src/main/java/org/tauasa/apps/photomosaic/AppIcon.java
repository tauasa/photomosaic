package org.tauasa.apps.photomosaic;

import javafx.scene.image.Image;
import javafx.stage.Stage;

import java.awt.Taskbar;
import java.net.URL;
import java.util.List;
import javax.imageio.ImageIO;

/**
 * The app's icon: the web app's tile grid with rounded corners, from 16 to 512 px.
 *
 * <p>JavaFX's stage icons cover the title bar and taskbar on Windows and Linux. The
 * macOS Dock ignores them and shows the Java icon, so the Dock icon is set through
 * {@link Taskbar} wherever the platform supports it.
 */
final class AppIcon {
    static final String DIR = "icons/";
    private static final List<Integer> SIZES = List.of(16, 32, 48, 64, 128, 256, 512);

    private AppIcon() {
    }

    static void apply(Stage stage) {
        for (int size : SIZES) {
            URL url = AppIcon.class.getResource(DIR + "icon-" + size + ".png");
            if (url != null) {
                stage.getIcons().add(new Image(url.toExternalForm()));
            }
        }
        setDockIcon();
    }

    private static void setDockIcon() {
        try {
            if (!Taskbar.isTaskbarSupported()) {
                return;
            }
            Taskbar taskbar = Taskbar.getTaskbar();
            if (!taskbar.isSupported(Taskbar.Feature.ICON_IMAGE)) {
                return;
            }
            URL url = AppIcon.class.getResource(DIR + "icon-512.png");
            if (url != null) {
                taskbar.setIconImage(ImageIO.read(url));
            }
        } catch (Exception e) {
            // A headless or restricted environment: the stage icons still apply.
        }
    }
}
