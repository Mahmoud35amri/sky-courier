package tn.enicar.skycourier.world;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Path2D;

/**
 * Feuille : puce de données à collecter (le « colis » du coursier).
 */
public class DataChip extends Entity {

    public static final int SIZE = 16;
    public static final int POINTS = 100;

    private static final Color GLOW = new Color(76, 201, 240, 60);
    private static final Color BODY = new Color(76, 201, 240);
    private static final Color CORE = new Color(230, 250, 255);

    public DataChip(double x, double y) {
        super(x, y, SIZE, SIZE);
    }

    @Override
    public void render(Graphics2D g, double time) {
        double cx = getCenterX();
        double cy = getCenterY() + Math.sin(time * 3 + x * 0.05) * 2;
        double half = SIZE / 2.0;
        double spin = Math.max(0.2, Math.abs(Math.cos(time * 2.5 + x * 0.1)));
        g.setColor(GLOW);
        g.fillOval((int) (cx - half - 4), (int) (cy - half - 4), SIZE + 8, SIZE + 8);
        Path2D diamond = new Path2D.Double();
        diamond.moveTo(cx, cy - half);
        diamond.lineTo(cx + half * spin, cy);
        diamond.lineTo(cx, cy + half);
        diamond.lineTo(cx - half * spin, cy);
        diamond.closePath();
        g.setColor(BODY);
        g.fill(diamond);
        g.setColor(CORE);
        g.fillRect((int) cx - 1, (int) cy - 3, 2, 6);
    }
}
