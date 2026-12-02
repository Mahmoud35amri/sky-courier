package tn.enicar.skycourier;

import java.awt.GraphicsEnvironment;
import javax.swing.SwingUtilities;
import tn.enicar.skycourier.audio.Sound;
import tn.enicar.skycourier.core.Game;
import tn.enicar.skycourier.logging.GameLogger;
import tn.enicar.skycourier.ui.GameWindow;

/**
 * Point d'entrée de Sky Courier : ouvre la fenêtre de jeu dans le thread Swing.
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        if (GraphicsEnvironment.isHeadless()) {
            System.err.println("Sky Courier a besoin d'un affichage graphique pour démarrer.");
            System.exit(1);
        }
        GameLogger.getInstance().info("Application started (Java " + Runtime.version() + ")");
        Sound.enable();
        SwingUtilities.invokeLater(() -> new GameWindow(new Game()).open());
    }
}
