package tn.enicar.skycourier.ui;

import java.awt.GraphicsDevice;
import java.awt.image.VolatileImage;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import tn.enicar.skycourier.core.Game;
import tn.enicar.skycourier.logging.GameLogger;

/**
 * Fenêtre principale du jeu.
 */
public final class GameWindow {

    private static final String TITLE = "Sky Courier - Design Patterns";

    private final JFrame frame = new JFrame(TITLE);
    private final GamePanel panel;

    public GameWindow(Game game) {
        panel = new GamePanel(game, this::close, this::setFullscreen);
        frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                close();
            }
        });
        frame.setContentPane(panel);
        frame.setResizable(false);
        frame.pack();
        frame.setLocationRelativeTo(null);
    }

    /** À appeler dans le thread Swing. */
    public void open() {
        frame.setVisible(true);
        VolatileImage probe = frame.getGraphicsConfiguration().createCompatibleVolatileImage(1, 1);
        GameLogger.getInstance().info("Rendering: " + (probe.getCapabilities().isAccelerated() ? "GPU accelerated" : "software (CPU)"));
        probe.flush();
        panel.start();
    }

    /** Bascule plein écran / fenêtre (la fenêtre doit être recréée pour changer de bordure). */
    private void setFullscreen(boolean on) {
        GraphicsDevice screen = frame.getGraphicsConfiguration().getDevice();
        if (screen.getFullScreenWindow() == frame) {
            screen.setFullScreenWindow(null);
        }
        frame.dispose();
        frame.setUndecorated(on);
        if (on && screen.isFullScreenSupported()) {
            screen.setFullScreenWindow(frame);
        } else if (on) {
            frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
            frame.setVisible(true);
        } else {
            frame.setExtendedState(JFrame.NORMAL);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        }
        SwingUtilities.invokeLater(panel::requestFocusInWindow);
        GameLogger.getInstance().info("Display mode: " + (on ? "fullscreen" : "window"));
    }

    private void close() {
        panel.stop();
        GameLogger.getInstance().info("Application closed");
        frame.dispose();
        System.exit(0);
    }
}
