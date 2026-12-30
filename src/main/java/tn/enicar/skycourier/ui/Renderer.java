package tn.enicar.skycourier.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.function.Consumer;
import tn.enicar.skycourier.boss.Warden;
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

    private static final Color STAR = new Color(255, 255, 255, 150);
    private static final Color MOON = new Color(244, 238, 220);
    private static final Color MOON_SHADE = new Color(214, 206, 188);
    private static final Color SEARCHLIGHT = new Color(170, 230, 255, 60);
    private static final Color FLASH = new Color(205, 215, 255, 95);
    private static final Color BOLT = new Color(235, 240, 255);
    private static final Color RAIN = new Color(170, 190, 235, 95);
    private static final Color CLEAR = new Color(0, 0, 0, 0);
    private static final Color VIGNETTE = new Color(0, 0, 0, 150);
    private static final Color HUD_BAR = new Color(5, 8, 20, 190);
    private static final Color TEXT = new Color(235, 240, 255);
    private static final Color TEXT_DIM = new Color(160, 170, 200);
    private static final Color ACCENT = new Color(255, 159, 28);
    private static final Color LIFE = new Color(239, 71, 111);
    private static final Color SHADE = new Color(0, 0, 0, 160);
    private static final Color TEXT_SHADOW = new Color(0, 0, 0, 150);
    private static final Color BOSS_BAR = new Color(239, 71, 111);
    private static final Color BOSS_BAR_EMPTY = new Color(70, 30, 50);

    private static final Font TITLE = new Font(Font.SANS_SERIF, Font.BOLD, 60);
    private static final Font HEADING = new Font(Font.SANS_SERIF, Font.BOLD, 34);
    private static final Font ITEM = new Font(Font.SANS_SERIF, Font.BOLD, 24);
    private static final Font HUD = new Font(Font.SANS_SERIF, Font.BOLD, 15);
    private static final Font SMALL = new Font(Font.SANS_SERIF, Font.PLAIN, 13);

    private static final double BANNER_DURATION = 2.5;
    /** Fondu depuis le noir au début de chaque niveau (s). */
    private static final double FADE_IN = 0.5;
    /** Durée d'un cycle d'orage (s) et nombre de gouttes de pluie à l'écran. */
    private static final double STORM_CYCLE = 6.5;
    private static final int RAIN_DROPS = 150;
    private static final int LAYER_WIDTH = 1600;
    private static final int[][] STARS = scatter(90, LAYER_WIDTH, 300, 11);
    private static final int[][] FAR_BUILDINGS = skyline(26, 140, 300, 21);
    private static final int[][] NEAR_BUILDINGS = skyline(20, 90, 220, 37);
    /**
     * Couches fixes dessinées une seule fois : sans accélération graphique (cas courant de Java2D
     * sous Windows), un dégradé plein écran coûte plusieurs ms à chaque image, surtout en plein écran.
     * shortcut: cache indépendant de la taille, valable car le Renderer dessine toujours en WIDTH x HEIGHT.
     */
    private static final Map<Theme, BufferedImage> SKIES = new HashMap<>();
    private static BufferedImage vignette;

    private final Graphics2D g;
    private final int width;
    private final int height;
    private final Camera camera;
    private final int fps;

    /** @param fps images/s mesurées, affichées dans le HUD et les options (0 = pas encore mesuré) */
    Renderer(Graphics2D g, int width, int height, Camera camera, int fps) {
        this.g = g;
        this.width = width;
        this.height = height;
        this.camera = camera;
        this.fps = fps;
    }

    // ---------------------------------------------------------------- monde

    @Override
    public void drawWorld(Game game) {
        Level level = game.getLevel();
        Player player = game.getPlayer();
        double time = game.getPlayTime();
        double camera = this.camera.follow(player.getCenterX(), player.getFacing(), time, width,
                Math.max(0, level.getWidthPx() - width));
        Theme theme = Theme.forLevel(level.getNumber());
        drawBackdrop(camera, theme, time);

        Graphics2D world = (Graphics2D) g.create();
        try {
            world.translate(-Math.round(camera) + level.getEffects().shakeX(), level.getEffects().shakeY());
            level.render(world, time);
            player.render(world, time);
        } finally {
            world.dispose();
        }
        if (theme.weather() == Theme.Weather.STORM) {
            drawRain(camera, time);
        }
        drawVignette();
        if (game.getTimeInLevel() < FADE_IN) {
            g.setColor(new Color(0, 0, 0, (int) (255 * (1 - game.getTimeInLevel() / FADE_IN))));
            g.fillRect(0, 0, width, height);
        }
        if (game.getTimeInLevel() < BANNER_DURATION) {
            int alpha = (int) (255 * Math.min(1, (BANNER_DURATION - game.getTimeInLevel()) * 2));
            g.setColor(new Color(5, 8, 20, alpha * 2 / 3));
            g.fillRect(0, height / 2 - 50, width, 80);
            drawCentered("NIVEAU " + level.getNumber() + "  -  " + level.getTitle(), HEADING,
                    new Color(255, 255, 255, alpha), height / 2 + 2);
        }
    }

    private void drawBackdrop(double camera, Theme theme, double time) {
        g.drawImage(SKIES.computeIfAbsent(theme, this::bakeSky), 0, 0, null);
        if (theme.stars()) {
            drawStars(camera, time);
        }
        if (theme.moon()) {
            drawMoon(camera);
        }
        if (theme.weather() == Theme.Weather.SEARCHLIGHTS) {
            drawSearchlights(time);
        }
        if (theme.weather() == Theme.Weather.STORM) {
            drawLightning(time);
        }
        drawSkyline(FAR_BUILDINGS, camera * 0.2, theme.farCity(), null);
        drawSkyline(NEAR_BUILDINGS, camera * 0.45, theme.nearCity(), theme.cityWindow());
    }

    /** Ciel en dégradé et lueur d'horizon du thème, figés dans une image opaque. */
    private BufferedImage bakeSky(Theme theme) {
        return bake(BufferedImage.TYPE_INT_RGB, sky -> {
            sky.setPaint(new GradientPaint(0, 0, theme.skyTop(), 0, height, theme.skyBottom()));
            sky.fillRect(0, 0, width, height);
            int glowTop = height * 2 / 5;
            sky.setPaint(new GradientPaint(0, glowTop, transparent(theme.horizonGlow()), 0, height, theme.horizonGlow()));
            sky.fillRect(0, glowTop, width, height - glowTop);
        });
    }

    private BufferedImage bake(int type, Consumer<Graphics2D> painter) {
        BufferedImage image = new BufferedImage(width, height, type);
        Graphics2D ig = image.createGraphics();
        try {
            painter.accept(ig);
        } finally {
            ig.dispose();
        }
        return image;
    }

    private void drawStars(double camera, double time) {
        int starShift = (int) (camera * 0.05) % LAYER_WIDTH;
        for (int[] star : STARS) {
            int sx = Math.floorMod(star[0] - starShift, LAYER_WIDTH);
            if (sx < width) {
                int twinkle = (int) (60 * Math.sin(time * 2 + star[0]));
                g.setColor(new Color(255, 255, 255, STAR.getAlpha() + twinkle));
                g.fillRect(sx, star[1], 2, 2);
            }
        }
    }

    private void drawMoon(double camera) {
        int r = 34;
        int cx = (int) (width * 0.78 - camera * 0.02);
        int cy = 96;
        for (int halo = 3; halo >= 1; halo--) {
            int size = r + halo * 14;
            g.setColor(new Color(MOON.getRed(), MOON.getGreen(), MOON.getBlue(), 12 * (4 - halo)));
            g.fillOval(cx - size, cy - size, size * 2, size * 2);
        }
        g.setColor(MOON);
        g.fillOval(cx - r, cy - r, r * 2, r * 2);
        g.setColor(MOON_SHADE);
        g.fillOval(cx - 14, cy - 12, 11, 11);
        g.fillOval(cx + 6, cy + 4, 8, 8);
        g.fillOval(cx - 4, cy + 14, 6, 6);
    }

    /** Deux projecteurs qui balaient le ciel depuis les quais. */
    private void drawSearchlights(double time) {
        double[] bases = {0.22, 0.68};
        for (int i = 0; i < bases.length; i++) {
            double angle = -Math.PI / 2 + Math.sin(time * 0.45 + i * 2.1) * 0.5;
            double bx = width * bases[i];
            double tipX = bx + Math.cos(angle) * height * 1.3;
            double tipY = height + Math.sin(angle) * height * 1.3;
            double spread = 46;
            Path2D beam = new Path2D.Double();
            beam.moveTo(bx - 3, height);
            beam.lineTo(tipX - spread * Math.sin(angle), tipY + spread * Math.cos(angle));
            beam.lineTo(tipX + spread * Math.sin(angle), tipY - spread * Math.cos(angle));
            beam.lineTo(bx + 3, height);
            beam.closePath();
            g.setPaint(new GradientPaint((float) bx, height, SEARCHLIGHT, (float) tipX, (float) tipY, transparent(SEARCHLIGHT)));
            g.fill(beam);
        }
    }

    /** Éclair : double flash au début de chaque cycle d'orage, à une position qui change. */
    private void drawLightning(double time) {
        double phase = time % STORM_CYCLE;
        boolean flash = phase < 0.08 || (phase > 0.16 && phase < 0.24);
        if (!flash) {
            return;
        }
        g.setColor(FLASH);
        g.fillRect(0, 0, width, height);
        Random random = new Random((long) (time / STORM_CYCLE));
        int bx = 120 + random.nextInt(width - 240);
        int by = 0;
        Path2D bolt = new Path2D.Double();
        bolt.moveTo(bx, by);
        while (by < height / 2) {
            bx += random.nextInt(41) - 20;
            by += 18 + random.nextInt(22);
            bolt.lineTo(bx, by);
        }
        g.setColor(BOLT);
        g.setStroke(new BasicStroke(2.5f));
        g.draw(bolt);
        g.setStroke(new BasicStroke(1f));
    }

    /** Pluie au premier plan (par-dessus le niveau), légèrement décalée avec la caméra. */
    private void drawRain(double camera, double time) {
        g.setColor(RAIN);
        for (int i = 0; i < RAIN_DROPS; i++) {
            double speed = 650 + (i * 37) % 300;
            int y = (int) Math.floorMod((long) (i * 131 + time * speed), (long) height + 40) - 20;
            int x = (int) Math.floorMod((long) (i * 97 - camera * 0.8 - y * 0.25), (long) width + 20) - 10;
            g.drawLine(x, y, x - 4, y + 14);
        }
    }

    private void drawVignette() {
        if (vignette == null) {
            vignette = bake(BufferedImage.TYPE_INT_ARGB_PRE, v -> {
                v.setPaint(new RadialGradientPaint(width / 2f, height / 2f, width * 0.72f, new float[] {0.55f, 1f},
                        new Color[] {CLEAR, VIGNETTE}));
                v.fillRect(0, 0, width, height);
            });
        }
        g.drawImage(vignette, 0, 0, null);
    }

    private void drawSkyline(int[][] buildings, double shift, Color color, Color windowColor) {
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
                if (windowColor != null) {
                    g.setColor(windowColor);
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

    private static Color transparent(Color c) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), 0);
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
        game.getLevel().getEnemies().entitiesOf(Warden.class).findFirst().ifPresent(this::drawBossBar);
        g.setColor(HUD_BAR);
        g.fillRect(0, height - 28, width, 28);
        g.setFont(SMALL);
        g.setColor(TEXT_DIM);
        g.drawString("Capacités (chaîne de décorateurs) : " + player.getAbilities().describe(), 14, height - 10);
        drawFps();
    }

    private void drawFps() {
        if (fps > 0) {
            g.setColor(TEXT_DIM);
            drawRight(fps + " FPS", SMALL, width - 14, height - 10);
        }
    }

    /** Barre de vie du boss, en haut à droite (un segment par point de vie). */
    private void drawBossBar(Warden boss) {
        int barWidth = 240;
        int bx = width - barWidth - 24;
        int by = 42;
        g.setColor(HUD_BAR);
        g.fillRoundRect(bx - 10, by - 2, barWidth + 20, 34, 10, 10);
        g.setFont(SMALL);
        g.setColor(TEXT);
        g.drawString("WARDEN  -  " + boss.getPhaseName(), bx, by + 12);
        int segment = barWidth / Warden.MAX_HP;
        for (int i = 0; i < Warden.MAX_HP; i++) {
            g.setColor(i < boss.getHp() ? BOSS_BAR : BOSS_BAR_EMPTY);
            g.fillRect(bx + i * segment, by + 18, segment - 4, 8);
        }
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
    public void drawMenu(List<String> items, int selected, int bestScore) {
        double t = System.nanoTime() / 1e9;
        drawBackdrop(t * 40, Theme.DUSK, t);
        drawVignette();
        drawCentered("SKY COURIER", TITLE, ACCENT, 150);
        drawCentered("Livrez les puces de données de toit en toit", SMALL, TEXT_DIM, 185);
        if (bestScore > 0) {
            drawCentered(String.format("MEILLEUR SCORE %06d", bestScore), HUD, ACCENT, 220);
        }
        g.setColor(HUD_BAR); // panneau sombre : le texte reste lisible devant les immeubles
        g.fillRoundRect(width / 2 - 200, 236, 400, 50 * items.size() + 8, 22, 22);
        for (int i = 0; i < items.size(); i++) {
            boolean active = i == selected;
            String label = active ? "›  " + items.get(i) + "  ‹" : items.get(i);
            drawCentered(label, ITEM, active ? TEXT : TEXT_DIM, 270 + i * 50);
        }
        drawCentered("↑ ↓ : choisir    Entrée : valider", SMALL, TEXT_DIM, 440);
        drawCentered("← → / Q D : courir    Espace / ↑ : sauter    X : tirer (Blaster)    Échap : pause",
                SMALL, TEXT_DIM, 465);
        drawCentered("Projet Design Patterns - ENICarthage 2026-2027", SMALL, TEXT_DIM, height - 18);
    }

    @Override
    public void drawOptions(List<String> rows, int selected) {
        drawBackdrop(0, Theme.DUSK, System.nanoTime() / 1e9);
        drawVignette();
        drawCentered("OPTIONS", HEADING, ACCENT, 104);
        int top = 132;
        int rowHeight = 42;
        int bottom = top + rowHeight * rows.size() + 18;
        g.setColor(HUD_BAR);
        g.fillRoundRect(width / 2 - 270, top, 540, bottom - top, 22, 22);
        for (int i = 0; i < rows.size(); i++) {
            drawCentered(rows.get(i), ITEM, i == selected ? ACCENT : TEXT_DIM, top + 38 + i * rowHeight);
        }
        drawCentered("↑ ↓ : choisir    ← → : changer    Entrée / Échap : retour au menu", SMALL, TEXT_DIM, bottom + 34);
        drawCentered("L'accélération GPU s'applique au prochain lancement du jeu", SMALL, TEXT_DIM, bottom + 56);
        drawFps();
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
        FontMetrics metrics = g.getFontMetrics();
        int x = (width - metrics.stringWidth(text)) / 2;
        if (font.getSize() >= HEADING.getSize()) { // ombre portée sous les titres, qui s'efface avec eux
            int offset = font.getSize() / 16;
            g.setColor(new Color(0, 0, 0, TEXT_SHADOW.getAlpha() * color.getAlpha() / 255));
            g.drawString(text, x + offset, baseline + offset);
        }
        g.setColor(color);
        g.drawString(text, x, baseline);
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
