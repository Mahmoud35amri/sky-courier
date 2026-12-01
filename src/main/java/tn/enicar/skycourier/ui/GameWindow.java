package tn.enicar.skycourier.ui;

import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.JFrame;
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
        panel = new GamePanel(game, this::close);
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
        panel.start();
    }

    private void close() {
        panel.stop();
        GameLogger.getInstance().info("Application closed");
        frame.dispose();
        System.exit(0);
    }
}
