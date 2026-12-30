package tn.enicar.skycourier.enemy;

import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import tn.enicar.skycourier.world.Sprites;

/**
 * Drone de surveillance qui ondule en l'air. Se neutralise en lui sautant dessus.
 */
public class Drone extends Enemy {

    public static final int WIDTH = 28;
    public static final int HEIGHT = 18;

    private static final Color BODY = new Color(155, 93, 229);
    private static final Color ROTOR = new Color(220, 220, 235);
    private static final Color ROTOR_BLUR = new Color(220, 220, 235, 70);
    private static final Color LENS = new Color(254, 228, 64);
    private static final Color NAV_RED = new Color(255, 70, 90);
    private static final Color NAV_GREEN = new Color(80, 255, 160);
    private static final double SCAN_LENGTH = 26;

    public Drone(double x, double y, MovementStrategy strategy) {
        super(x, y, WIDTH, HEIGHT, strategy);
    }

    @Override
    public boolean isStompable() {
        return true;
    }

    @Override
    public int getScoreValue() {
        return 200;
    }

    @Override
    public void render(Graphics2D g, double time) {
        Graphics2D s = (Graphics2D) g.create();
        try {
            s.translate(Math.round(x), Math.round(y));
            drawScanBeam(s, time);
            drawRotor(s, 5, time);
            drawRotor(s, WIDTH - 5, time + 0.5);
            Sprites.shaded(s, new RoundRectangle2D.Double(0, 5, WIDTH, 11, 11, 11), BODY);
            s.setColor(Sprites.OUTLINE);
            s.fill(Sprites.polygon(10, 15.5, 18, 15.5, 16, 18, 12, 18));
            drawLens(s);
            boolean blink = ((int) (time * 3)) % 2 == 0;
            s.setColor(blink ? NAV_RED : Sprites.alpha(NAV_RED, 80));
            s.fill(new Ellipse2D.Double(2, 9, 3, 3));
            s.setColor(blink ? Sprites.alpha(NAV_GREEN, 80) : NAV_GREEN);
            s.fill(new Ellipse2D.Double(WIDTH - 5, 9, 3, 3));
        } finally {
            s.dispose();
        }
    }

    /** Faisceau de surveillance qui balaie le sol sous le drone. */
    private static void drawScanBeam(Graphics2D g, double time) {
        double sweep = Math.sin(time * 2) * 5;
        Path2D beam = Sprites.polygon(11.5, 13, 16.5, 13, 21 + sweep, 13 + SCAN_LENGTH, 7 + sweep, 13 + SCAN_LENGTH);
        g.setPaint(new GradientPaint(0, 13, Sprites.alpha(LENS, 70), 0, (float) (13 + SCAN_LENGTH), Sprites.alpha(LENS, 0)));
        g.fill(beam);
    }

    /** Hélice : disque flou + pale qui tourne, sur un petit mât. */
    private static void drawRotor(Graphics2D g, double cx, double time) {
        g.setColor(Sprites.OUTLINE);
        g.fill(new Rectangle2D.Double(cx - 1, 2, 2, 4));
        g.setColor(ROTOR_BLUR);
        g.fill(new Ellipse2D.Double(cx - 7, 0.5, 14, 3));
        double blade = Math.abs(Math.sin(time * 30)) * 12 + 2;
        g.setColor(ROTOR);
        g.fill(new RoundRectangle2D.Double(cx - blade / 2, 1.2, blade, 1.6, 1.6, 1.6));
    }

    private void drawLens(Graphics2D g) {
        double cx = WIDTH / 2.0;
        double cy = 10.5;
        Sprites.glow(g, cx, cy, 7, Sprites.alpha(LENS, 120));
        g.setColor(Sprites.OUTLINE);
        g.fill(new Ellipse2D.Double(cx - 4.5, cy - 4.5, 9, 9));
        g.setColor(LENS);
        g.fill(new Ellipse2D.Double(cx - 3, cy - 3, 6, 6));
        g.setColor(Sprites.OUTLINE);
        g.fill(new Ellipse2D.Double(cx - 1.3 + getFacing() * 1.2, cy - 1.3, 2.6, 2.6));
        g.setColor(Color.WHITE);
        g.fill(new Ellipse2D.Double(cx - 2.2, cy - 2.4, 1.4, 1.4));
    }
}
