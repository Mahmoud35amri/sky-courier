package tn.enicar.skycourier.powerup;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.util.Objects;
import tn.enicar.skycourier.world.Entity;
import tn.enicar.skycourier.world.Sprites;

/**
 * Feuille du Composite : capsule posée dans le niveau. Ramassée, elle applique son
 * décorateur au coursier.
 */
public class PowerUpItem extends Entity {

    public static final int SIZE = 22;

    private static final Color ICON = new Color(11, 16, 38);
    private static final Color GLOSS = new Color(255, 255, 255, 80);
    private static final BasicStroke ICON_STROKE = new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND);
    private static final double CENTER = SIZE / 2.0;

    private final PowerUpType type;

    public PowerUpItem(double x, double y, PowerUpType type) {
        super(x, y, SIZE, SIZE);
        this.type = Objects.requireNonNull(type, "type");
    }

    public PowerUpType getType() {
        return type;
    }

    @Override
    public void render(Graphics2D g, double time) {
        Graphics2D s = (Graphics2D) g.create();
        try {
            s.translate(x, y + Math.sin(time * 4 + x) * 3);
            Color c = type.getColor();
            Sprites.glow(s, CENTER, CENTER, 19 + Math.sin(time * 3 + x) * 2, Sprites.alpha(c, 120));
            Path2D badge = hexagon(CENTER, CENTER, 12);
            Sprites.shaded(s, badge, c);
            s.setColor(GLOSS);
            s.fill(new Ellipse2D.Double(5, 2.5, 12, 5));
            s.setColor(ICON);
            s.setStroke(ICON_STROKE);
            drawIcon(s, c);
            drawSparkle(s, time * 2.5 + x);
        } finally {
            s.dispose();
        }
    }

    private void drawIcon(Graphics2D g, Color accent) {
        switch (type) {
            case SPEED_BOOST -> g.fill(Sprites.polygon(13, 3.5, 6.5, 12, 10.5, 12, 9, 18.5, 15.5, 10, 11.5, 10));
            case SHIELD -> {
                Path2D crest = new Path2D.Double();
                crest.moveTo(11, 4.5);
                crest.lineTo(16.5, 6.5);
                crest.quadTo(16.5, 14, 11, 17.5);
                crest.quadTo(5.5, 14, 5.5, 6.5);
                crest.closePath();
                g.fill(crest);
                g.setColor(accent);
                g.fill(new RoundRectangle2D.Double(10, 7, 2, 7, 2, 2));
            }
            case BLASTER -> {
                g.fill(new RoundRectangle2D.Double(4.5, 7.5, 12, 5, 2, 2));
                g.fill(new RoundRectangle2D.Double(15, 8.5, 3, 3, 1, 1));
                g.fill(Sprites.polygon(6.5, 12, 10, 12, 9, 17, 5.5, 17));
                g.setColor(accent);
                g.fill(new Ellipse2D.Double(12, 9, 2.5, 2.5));
            }
            case DOUBLE_JUMP -> {
                g.draw(Sprites.polyline(6, 11, 11, 6, 16, 11));
                g.draw(Sprites.polyline(6, 16.5, 11, 11.5, 16, 16.5));
            }
        }
    }

    /** Petite étoile qui scintille au coin de la capsule. */
    private static void drawSparkle(Graphics2D g, double phase) {
        double r = Math.max(0, Math.sin(phase)) * 2.6;
        if (r == 0) {
            return;
        }
        double sx = SIZE - 2;
        double sy = 3;
        g.setColor(Color.WHITE);
        g.fill(Sprites.polygon(sx, sy - r * 1.6, sx + r * 0.4, sy - r * 0.4, sx + r * 1.6, sy, sx + r * 0.4, sy + r * 0.4,
                sx, sy + r * 1.6, sx - r * 0.4, sy + r * 0.4, sx - r * 1.6, sy, sx - r * 0.4, sy - r * 0.4));
    }

    /** Hexagone pointe en haut, de rayon {@code r}. */
    private static Path2D hexagon(double cx, double cy, double r) {
        double[] xy = new double[12];
        for (int i = 0; i < 6; i++) {
            double a = Math.PI / 3 * i - Math.PI / 2;
            xy[i * 2] = cx + Math.cos(a) * r;
            xy[i * 2 + 1] = cy + Math.sin(a) * r;
        }
        return Sprites.polygon(xy);
    }
}
