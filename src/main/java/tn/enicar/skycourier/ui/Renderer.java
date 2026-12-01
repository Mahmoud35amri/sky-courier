package tn.enicar.skycourier.ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.util.List;
import java.util.Random;
import tn.enicar.skycourier.core.Difficulty;
import tn.enicar.skycourier.core.Game;
import tn.enicar.skycourier.player.Player;
import tn.enicar.skycourier.powerup.PowerUpDecorator;
import tn.enicar.skycourier.state.Screen;
import tn.enicar.skycourier.world.Level;

/**
 * Implémentation Swing de {@link Screen} : dessine le décor, le niveau, le HUD et les écrans.
 * Un Renderer est créé à chaque image autour du {@link Graphics2D} fourni par Swing.
 */
final class Renderer implements Screen {

    private static final Color SKY_TOP = new Color(11, 16, 38);
    private static final Color SKY_BOTTOM = new Color(64, 30, 98);
    private static final Color STAR = new Color(255, 255, 255, 150);
    private static final Color FAR_CITY = new Color(28, 32, 66);
    private static final Color NEAR_CITY = new Color(40, 44, 88);
    private static final Color CITY_WINDOW = new Color(255, 209, 102, 90);
    private static final Color HUD_BAR = new Color(5, 8, 20, 190);
    private static final Color TEXT = new Color(235, 240, 255);
    private static final Color TEXT_DIM = new Color(160, 170, 200);
    private static final Color ACCENT = new Color(255, 159, 28);
    private static final Color LIFE = new Color(239, 71, 111);
    private static final Color SHADE = new Color(0, 0, 0, 160);

    private static final Font TITLE = new Font(Font.SANS_SERIF, Font.BOLD, 60);
    private static final Font HEADING = new Font(Font.SANS_SERIF, Font.BOLD, 34);
    private static final Font ITEM = new Font(Font.SANS_SERIF, Font.BOLD, 24);
    private static final Font HUD = new Font(Font.SANS_SERIF, Font.BOLD, 15);
    private static final Font SMALL = new Font(Font.SANS_SERIF, Font.PLAIN, 13);

    private static final double BANNER_DURATION = 2.5;
    private static final int LAYER_WIDTH = 1600;
    private static final int[][] STARS = scatter(90, LAYER_WIDTH, 300, 11);
    private static final int[][] FAR_BUILDINGS = skyline(26, 140, 300, 21);
    private static final int[][] NEAR_BUILDINGS = skyline(20, 90, 220, 37);

    private final Graphics2D g;
    private final int width;
    private final int height;

    Renderer(Graphics2D g, int width, int height) {
        this.g = g;
        this.width = width;
        this.height = height;
    }

    // ---------------------------------------------------------------- monde

    @Override
    public void drawWorld(Game game) {
        Level level = game.getLevel();
        Player player = game.getPlayer();
        double maxCamera = Math.max(0, level.getWidthPx() - width);
        double camera = Math.max(0, Math.min(player.getCenterX() - width / 2.0, maxCamera));
        drawBackdrop(camera);

        Graphics2D world = (Graphics2D) g.create();
        try {
            world.translate(-Math.round(camera), 0);
            level.render(world, game.getPlayTime());
            player.render(world, game.getPlayTime());
        } finally {
            world.dispose();
        }
        if (game.getTimeInLevel() < BANNER_DURATION) {
            int alpha = (int) (255 * Math.min(1, (BANNER_DURATION - game.getTimeInLevel()) * 2));
            g.setColor(new Color(5, 8, 20, alpha * 2 / 3));
            g.fillRect(0, height / 2 - 50, width, 80);
            drawCentered("NIVEAU " + level.getNumber() + "  -  " + level.getTitle(), HEADING,
                    new Color(255, 255, 255, alpha), height / 2 + 2);
        }
    }

    private void drawBackdrop(double camera) {
        g.setPaint(new GradientPaint(0, 0, SKY_TOP, 0, height, SKY_BOTTOM));
        g.fillRect(0, 0, width, height);
        g.setColor(STAR);
        int starShift = (int) (camera * 0.05) % LAYER_WIDTH;
        for (int[] star : STARS) {
            int sx = Math.floorMod(star[0] - starShift, LAYER_WIDTH);
            if (sx < width) {
                g.fillRect(sx, star[1], 2, 2);
            }
        }
        drawSkyline(FAR_BUILDINGS, camera * 0.2, FAR_CITY, false);
        drawSkyline(NEAR_BUILDINGS, camera * 0.45, NEAR_CITY, true);
    }

    private void drawSkyline(int[][] buildings, double shift, Color color, boolean windows) {
        int offset = (int) shift % LAYER_WIDTH;
        for (int repeat = 0; repeat < 2; repeat++) {
            for (int[] b : buildings) {
                int bx = b[0] - offset + repeat * LAYER_WIDTH;
                if (bx > width || bx + b[1] < 0) {
                    continue;
                }
                int top = height - b[2];
                g.setColor(color);
                g.fillRect(bx, top, b[1], b[2]);
                if (windows) {
                    g.setColor(CITY_WINDOW);
                    for (int wy = top + 10; wy < height - 10; wy += 18) {
                        for (int wx = bx + 6; wx < bx + b[1] - 6; wx += 14) {
                            if (((wx * 7 + wy * 13) & 7) == 0) {
                                g.fillRect(wx, wy, 5, 8);
                            }
                        }
                    }
                }
            }
        }
    }

    // ---------------------------------------------------------------- HUD

    @Override
    public void drawHud(Game game) {
        Player player = game.getPlayer();
        g.setColor(HUD_BAR);
        g.fillRect(0, 0, width, 34);
        g.setFont(HUD);
        g.setColor(TEXT);
        g.drawString(String.format("SCORE %06d", game.getScore()), 14, 23);
        g.drawString("VIES", 170, 23);
        g.setColor(LIFE);
        for (int i = 0; i < game.getLives(); i++) {
            g.fillOval(214 + i * 16, 12, 12, 12);
        }
        g.setColor(TEXT);
        g.drawString("TEMPS " + Game.formatClock(game.getPlayTime()), 320, 23);
        g.drawString("NIVEAU " + game.getLevel().getNumber() + "/" + game.getLevelCount(), 460, 23);
        g.drawString("PUCES " + game.getChipsCollected() + "/" + game.getChipsInLevel(), 580, 23);
        g.setColor(ACCENT);
        drawRight("ÉTAT : " + player.getState().name(), HUD, width - 14, 23);

        int px = 14;
        for (PowerUpDecorator powerUp : player.getAbilities().activePowerUps().toList()) {
            px += drawPowerUpPill(powerUp, game.getPlayTime(), px, 42) + 8;
        }
        g.setColor(HUD_BAR);
        g.fillRect(0, height - 28, width, 28);
        g.setFont(SMALL);
        g.setColor(TEXT_DIM);
        g.drawString("Capacités (chaîne de décorateurs) : " + player.getAbilities().describe(), 14, height - 10);
    }

    private int drawPowerUpPill(PowerUpDecorator powerUp, double now, int x, int y) {
        String text = powerUp.label() + " " + PowerUpDecorator.seconds(powerUp.remaining(now));
        g.setFont(SMALL);
        int w = g.getFontMetrics().stringWidth(text) + 16;
        Color c = powerUp.type().getColor();
        g.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 70));
        g.fillRoundRect(x, y, w, 22, 10, 10);
        g.setColor(c);
        int bar = (int) (w * powerUp.remaining(now) / powerUp.duration());
        g.fillRoundRect(x, y + 18, bar, 4, 4, 4);
        g.setColor(TEXT);
        g.drawString(text, x + 8, y + 15);
        return w;
    }

    // ---------------------------------------------------------------- écrans

    @Override
    public void drawMenu(List<String> items, int selected) {
        double t = System.nanoTime() / 1e9;
        drawBackdrop(t * 40);
        drawCentered("SKY COURIER", TITLE, ACCENT, 150);
        drawCentered("Livrez les puces de données de toit en toit", SMALL, TEXT_DIM, 185);
        for (int i = 0; i < items.size(); i++) {
            boolean active = i == selected;
            String label = active ? "›  " + items.get(i) + "  ‹" : items.get(i);
            drawCentered(label, ITEM, active ? TEXT : TEXT_DIM, 270 + i * 50);
        }
        drawCentered("↑ ↓ : choisir    Entrée : valider", SMALL, TEXT_DIM, 440);
        drawCentered("← → / Q D : courir    Espace / ↑ : sauter    X : tirer (Blaster)    Échap : pause",
                SMALL, TEXT_DIM, 465);
        drawCentered("Projet Design Patterns - ENICarthage 2025-2026", SMALL, TEXT_DIM, height - 18);
    }

    @Override
    public void drawOptions(Difficulty difficulty) {
        drawBackdrop(0);
        drawCentered("OPTIONS", HEADING, ACCENT, 150);
        drawCentered("Difficulté :   ‹  " + difficulty.getLabel() + "  ›", ITEM, TEXT, 260);
        drawCentered("Vies au départ : " + difficulty.getLives(), ITEM, TEXT_DIM, 310);
        drawCentered("← → : changer    Entrée / Échap : retour au menu", SMALL, TEXT_DIM, 420);
    }

    @Override
    public void drawOverlay(String title, Color accent, List<String> lines) {
        g.setColor(SHADE);
        g.fillRect(0, 0, width, height);
        drawCentered(title, TITLE, accent, height / 2 - 40);
        for (int i = 0; i < lines.size(); i++) {
            drawCentered(lines.get(i), i == lines.size() - 1 ? SMALL : ITEM, i == lines.size() - 1 ? TEXT_DIM : TEXT,
                    height / 2 + 20 + i * 38);
        }
    }

    // ---------------------------------------------------------------- utilitaires

    private void drawCentered(String text, Font font, Color color, int baseline) {
        g.setFont(font);
        g.setColor(color);
        FontMetrics metrics = g.getFontMetrics();
        g.drawString(text, (width - metrics.stringWidth(text)) / 2, baseline);
    }

    private void drawRight(String text, Font font, int right, int baseline) {
        g.setFont(font);
        g.drawString(text, right - g.getFontMetrics().stringWidth(text), baseline);
    }

    /** Points pseudo-aléatoires mais fixes (graine) : le décor est identique à chaque partie. */
    private static int[][] scatter(int count, int maxX, int maxY, long seed) {
        Random random = new Random(seed);
        int[][] points = new int[count][];
        for (int i = 0; i < count; i++) {
            points[i] = new int[] {random.nextInt(maxX), random.nextInt(maxY)};
        }
        return points;
    }

    /** Immeubles {x, largeur, hauteur} répartis sur une bande de {@link #LAYER_WIDTH} px. */
    private static int[][] skyline(int count, int minHeight, int maxHeight, long seed) {
        Random random = new Random(seed);
        int[][] buildings = new int[count][];
        int x = 0;
        for (int i = 0; i < count; i++) {
            int w = 40 + random.nextInt(50);
            buildings[i] = new int[] {x, w, minHeight + random.nextInt(maxHeight - minHeight)};
            x += w + random.nextInt(25);
        }
        return buildings;
    }
}
