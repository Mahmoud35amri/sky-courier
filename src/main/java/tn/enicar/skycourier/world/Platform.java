package tn.enicar.skycourier.world;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;

/**
 * Feuille : une portion de toit ou une passerelle. Purement visuelle — les collisions
 * utilisent la grille de tuiles du {@link Level}, construite à partir de la même carte.
 */
public class Platform extends Entity {

    /** Apparence de la plate-forme. */
    public enum Style { ROOFTOP, GIRDER }

    private static final Color ROOF_TOP = new Color(42, 48, 86);
    private static final Color ROOF_BOTTOM = new Color(12, 14, 30);
    private static final Color ROOF_CAP = new Color(58, 66, 110);
    private static final Color ROOF_EDGE = new Color(76, 201, 240);
    private static final Color CAP_SHADOW = new Color(0, 0, 0, 80);
    private static final Color WINDOW_DARK = new Color(10, 12, 28);
    private static final Color WINDOW_WARM = new Color(255, 209, 102, 180);
    private static final Color WINDOW_COOL = new Color(140, 220, 255, 150);
    private static final Color[] NEON = {new Color(255, 79, 216), new Color(76, 201, 240), new Color(6, 214, 160)};
    private static final Color ANTENNA = new Color(120, 128, 165);
    private static final Color BEACON = new Color(255, 70, 90);
    private static final Color BEACON_GLOW = new Color(255, 70, 90, 70);
    private static final Color GIRDER_FILL = new Color(58, 63, 92);
    private static final Color GIRDER_TRUSS = new Color(88, 94, 128);
    private static final Color GIRDER_EDGE = new Color(255, 190, 11);
    private static final Color GIRDER_RIVET = new Color(26, 28, 44);
    private static final int NEON_MIN_WIDTH = 6 * Level.TILE;

    private final Style style;

    public Platform(double x, double y, double width, double height, Style style) {
        super(x, y, width, height);
        this.style = style;
    }

    public Style getStyle() {
        return style;
    }

    @Override
    public void render(Graphics2D g, double time) {
        if (style == Style.ROOFTOP) {
            drawBuilding(g, time);
        } else {
            drawGirder(g);
        }
    }

    private void drawBuilding(Graphics2D g, double time) {
        int ix = (int) x;
        int iy = (int) y;
        int w = (int) width;
        int h = (int) height;
        g.setPaint(new GradientPaint(0, iy, ROOF_TOP, 0, iy + Math.min(h, 170), ROOF_BOTTOM));
        g.fillRect(ix, iy, w, h);
        for (int wx = ix + 6; wx < ix + w - 8; wx += 16) {
            for (int wy = iy + 16; wy < iy + h - 6; wy += 18) {
                int lit = hash(wx, wy) % 9;
                g.setColor(lit == 0 ? WINDOW_WARM : lit == 1 ? WINDOW_COOL : WINDOW_DARK);
                g.fillRect(wx, wy, 6, 9);
            }
        }
        if (w >= NEON_MIN_WIDTH) {
            drawNeonStrip(g, ix + w / 3, iy + 20, Math.min(72, h - 30), NEON[hash(ix, 0) % NEON.length], time);
        }
        g.setColor(ROOF_CAP);
        g.fillRect(ix, iy, w, 6);
        g.setColor(CAP_SHADOW);
        g.fillRect(ix, iy + 6, w, 4);
        g.setColor(ROOF_EDGE);
        g.fillRect(ix, iy, w, 2);
        if (hash(ix, 1) % 2 == 0) {
            drawAntenna(g, ix + w - 14, iy, time);
        }
    }

    /** Enseigne néon verticale sur la façade, avec un léger scintillement. */
    private static void drawNeonStrip(Graphics2D g, int sx, int top, int length, Color neon, double time) {
        if (length <= 0) {
            return;
        }
        int glow = (int) (45 + 20 * Math.sin(time * 3 + sx));
        g.setColor(new Color(neon.getRed(), neon.getGreen(), neon.getBlue(), glow));
        g.fillRoundRect(sx - 5, top - 4, 13, length + 8, 8, 8);
        g.setColor(neon);
        g.fillRect(sx, top, 3, length);
    }

    /** Antenne de toit avec une balise rouge clignotante (décor, sans collision). */
    private static void drawAntenna(Graphics2D g, int ax, int roofY, double time) {
        g.setColor(ANTENNA);
        g.fillRect(ax, roofY - 22, 2, 22);
        g.fillRect(ax - 4, roofY - 14, 10, 2);
        if (((int) (time * 1.5 + ax)) % 2 == 0) {
            g.setColor(BEACON_GLOW);
            g.fillOval(ax - 4, roofY - 29, 10, 10);
            g.setColor(BEACON);
            g.fillOval(ax - 1, roofY - 26, 4, 4);
        }
    }

    private void drawGirder(Graphics2D g) {
        int ix = (int) x;
        int iy = (int) y;
        int w = (int) width;
        int h = (int) height;
        g.setColor(GIRDER_FILL);
        g.fillRect(ix, iy, w, 7);
        g.fillRect(ix, iy + h - 6, w, 6);
        g.setColor(GIRDER_TRUSS);
        g.setStroke(new BasicStroke(2f));
        for (int tx = ix; tx < ix + w; tx += 16) {
            int end = Math.min(tx + 16, ix + w);
            g.drawLine(tx, iy + 7, end, iy + h - 6);
            g.drawLine(tx, iy + h - 6, end, iy + 7);
        }
        g.setStroke(new BasicStroke(1f));
        g.setColor(GIRDER_EDGE);
        g.fillRect(ix, iy, w, 3);
        g.setColor(GIRDER_RIVET);
        for (int rx = ix + 8; rx < ix + w; rx += 16) {
            g.fillOval(rx - 2, iy + 2, 3, 3);
            g.fillOval(rx - 2, iy + h - 4, 3, 3);
        }
    }

    /** Pseudo-hasard fixe (même ville à chaque partie). */
    private static int hash(int a, int b) {
        int h = a * 73_856_093 ^ b * 19_349_663;
        return (h ^ (h >>> 13)) & 0x7fff_ffff;
    }
}
