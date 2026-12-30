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
import java.lang.reflect.InvocationTargetException;
import java.util.concurrent.locks.LockSupport;
import java.util.function.Consumer;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import tn.enicar.skycourier.core.Game;
import tn.enicar.skycourier.core.Settings;
import tn.enicar.skycourier.logging.GameLogger;

/**
 * Zone de jeu Swing : boucle de jeu cadencée selon la limite d'images/s des réglages,
 * transmission du clavier au jeu et dessin de l'état courant.
 * <p>
 * Un fil dédié ne fait que <i>cadencer</i> : chaque image (mise à jour + dessin) s'exécute dans le
 * thread Swing, comme les événements clavier, donc le jeu reste mono-thread.
 */
final class GamePanel extends JPanel {

    static final int WIDTH = 960;
    static final int HEIGHT = 544;
    /** Pas de temps maximal : évite de traverser les murs après un ralentissement. */
    private static final double MAX_DT = 1 / 30.0;
    private static final long SECOND = 1_000_000_000L;
    /** Fin d'attente en boucle active : sous Windows, une mise en veille déborde souvent de ~1 ms. */
    private static final long SPIN_NANOS = 2_000_000;
    /** Période de mesure des images/s affichées. */
    private static final long FPS_WINDOW = SECOND / 2;

    private final Game game;
    private final Runnable onExit;
    private final Consumer<Boolean> onFullscreen;
    private final Camera camera = new Camera();
    private volatile boolean running;
    private long lastTick;
    private boolean fullscreen;
    /** Durée visée d'une image (ns), 0 = sans limite ; écrite dans le thread Swing pendant {@link #tick()}. */
    private long framePeriod;
    private long fpsWindowStart;
    private int framesInWindow;
    private int fps;

    /** @param onFullscreen appelé quand le réglage « plein écran » change (vrai = plein écran) */
    GamePanel(Game game, Runnable onExit, Consumer<Boolean> onFullscreen) {
        this.game = game;
        this.onExit = onExit;
        this.onFullscreen = onFullscreen;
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
        fpsWindowStart = lastTick;
        running = true;
        Thread loop = new Thread(this::runLoop, "game-loop");
        loop.setDaemon(true);
        loop.start();
        requestFocusInWindow();
    }

    void stop() {
        running = false;
    }

    private void runLoop() {
        long next = System.nanoTime();
        try {
            while (running) {
                SwingUtilities.invokeAndWait(this::tick);
                long period = framePeriod; // visible ici : invokeAndWait attend la fin de tick()
                long now = System.nanoTime();
                next = period == 0 || now - next > period ? now : next + period; // en retard : pas de rattrapage en rafale
                waitUntil(next);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (InvocationTargetException e) {
            GameLogger.getInstance().error("Game loop stopped", e.getCause());
        }
    }

    /** Veille jusqu'à ~2 ms de l'échéance, puis attente active pour tomber juste. */
    private static void waitUntil(long deadline) {
        long remaining;
        while ((remaining = deadline - System.nanoTime()) > SPIN_NANOS) {
            LockSupport.parkNanos(remaining - SPIN_NANOS);
        }
        while (deadline - System.nanoTime() > 0) {
            Thread.onSpinWait();
        }
    }

    private void tick() {
        if (!running) {
            return;
        }
        long now = System.nanoTime();
        double dt = Math.min((now - lastTick) / 1e9, MAX_DT);
        lastTick = now;
        countFrame(now);
        try {
            game.update(dt);
        } catch (RuntimeException e) {
            running = false;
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
        Settings settings = game.getSettings();
        if (settings.fullscreen() != fullscreen) {
            fullscreen = settings.fullscreen();
            onFullscreen.accept(fullscreen);
        }
        framePeriod = settings.fpsLimit() == Settings.UNLIMITED ? 0 : SECOND / settings.fpsLimit();
        paintImmediately(0, 0, getWidth(), getHeight());
    }

    private void countFrame(long now) {
        framesInWindow++;
        if (now - fpsWindowStart >= FPS_WINDOW) {
            fps = (int) Math.round(framesInWindow * 1e9 / (now - fpsWindowStart));
            framesInWindow = 0;
            fpsWindowStart = now;
        }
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
            game.getState().render(new Renderer(g, WIDTH, HEIGHT, camera, fps), game);
        } finally {
            g.dispose();
        }
    }
}
