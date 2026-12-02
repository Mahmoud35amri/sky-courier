package tn.enicar.skycourier.ui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.function.Consumer;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.Timer;
import tn.enicar.skycourier.core.Game;
import tn.enicar.skycourier.logging.GameLogger;

/**
 * Zone de jeu Swing : boucle à ~60 images/s (javax.swing.Timer, donc dans le thread Swing),
 * transmission du clavier au jeu et dessin de l'état courant.
 */
final class GamePanel extends JPanel {

    static final int WIDTH = 960;
    static final int HEIGHT = 544;
    private static final int FRAME_MILLIS = 16;
    /** Pas de temps maximal : évite de traverser les murs après un ralentissement. */
    private static final double MAX_DT = 1 / 30.0;

    private final Game game;
    private final Runnable onExit;
    private final Consumer<Boolean> onFullscreen;
    private final Timer timer;
    private long lastTick;
    private boolean fullscreen;

    /** @param onFullscreen appelé quand le réglage « plein écran » change (vrai = plein écran) */
    GamePanel(Game game, Runnable onExit, Consumer<Boolean> onFullscreen) {
        this.game = game;
        this.onExit = onExit;
        this.onFullscreen = onFullscreen;
        this.timer = new Timer(FRAME_MILLIS, e -> tick());
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setBackground(Color.BLACK);
        setFocusable(true);
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                game.getInput().keyDown(e.getKeyCode());
            }

            @Override
            public void keyReleased(KeyEvent e) {
                game.getInput().keyUp(e.getKeyCode());
            }
        });
        addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                game.getInput().reset(); // pas de touche « bloquée » après un Alt+Tab
            }
        });
    }

    void start() {
        lastTick = System.nanoTime();
        timer.start();
        requestFocusInWindow();
    }

    void stop() {
        timer.stop();
    }

    private void tick() {
        long now = System.nanoTime();
        double dt = Math.min((now - lastTick) / 1e9, MAX_DT);
        lastTick = now;
        try {
            game.update(dt);
        } catch (RuntimeException e) {
            timer.stop();
            GameLogger.getInstance().error("Unexpected error during game update", e);
            JOptionPane.showMessageDialog(this,
                    "Une erreur inattendue est survenue :\n" + e.getMessage() + "\n\nLes détails sont dans logs/game.log.",
                    "Sky Courier", JOptionPane.ERROR_MESSAGE);
            onExit.run();
            return;
        }
        if (game.isExitRequested()) {
            onExit.run();
            return;
        }
        if (game.getSettings().fullscreen() != fullscreen) {
            fullscreen = game.getSettings().fullscreen();
            onFullscreen.accept(fullscreen);
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            // Image de 960 x 544 agrandie pour remplir le panneau (plein écran), bandes noires autour.
            double scale = Math.min(getWidth() / (double) WIDTH, getHeight() / (double) HEIGHT);
            g.translate((getWidth() - WIDTH * scale) / 2, (getHeight() - HEIGHT * scale) / 2);
            g.scale(scale, scale);
            g.clipRect(0, 0, WIDTH, HEIGHT);
            game.getState().render(new Renderer(g, WIDTH, HEIGHT), game);
        } finally {
            g.dispose();
        }
    }
}
