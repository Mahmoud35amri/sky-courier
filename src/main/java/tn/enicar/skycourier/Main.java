package tn.enicar.skycourier;

import java.awt.GraphicsEnvironment;
import javax.swing.SwingUtilities;
import tn.enicar.skycourier.audio.Sound;
import tn.enicar.skycourier.core.Game;
import tn.enicar.skycourier.core.SettingsStore;
import tn.enicar.skycourier.logging.GameLogger;
import tn.enicar.skycourier.ui.GameWindow;

/**
 * Point d'entrée de Sky Courier : ouvre la fenêtre de jeu dans le thread Swing.
 */
public final class Main {

    /** Pipeline Java2D OpenGL : le seul accéléré sur les portables à puce Intel (Direct3D y est bloqué par le JDK). */
    private static final String OPENGL = "sun.java2d.opengl";

    private Main() {
    }

    public static void main(String[] args) {
        // À fixer avant toute initialisation de Java2D ; une option -Dsun.java2d.opengl=... reste prioritaire.
        if (SettingsStore.fromSystemProperties().load().gpu() && System.getProperty(OPENGL) == null) {
            System.setProperty(OPENGL, "true");
        }
        if (GraphicsEnvironment.isHeadless()) {
            System.err.println("Sky Courier a besoin d'un affichage graphique pour démarrer.");
            System.exit(1);
        }
        GameLogger.getInstance().info("Application started (Java " + Runtime.version() + ")");
        Sound.enable();
        SwingUtilities.invokeLater(() -> new GameWindow(new Game()).open());
    }
}
