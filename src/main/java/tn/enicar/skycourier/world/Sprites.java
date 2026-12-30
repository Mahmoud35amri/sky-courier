package tn.enicar.skycourier.world;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.Shape;
import java.awt.Stroke;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;

/**
 * Outils de dessin partagés par les sprites (coursier, ennemis, power-ups) : même contour
 * sombre, même modelé clair/foncé et même halo, pour un style graphique homogène.
 */
public final class Sprites {

    /** Contour commun à tous les personnages : les détache du décor sombre. */
    public static final Color OUTLINE = new Color(12, 14, 32);
    private static final Stroke OUTLINE_STROKE = new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND);

    private Sprites() {
    }

    /** {@code c} avec une opacité {@code alpha} (0-255, bornée). */
    public static Color alpha(Color c, int alpha) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), Math.max(0, Math.min(255, alpha)));
    }

    /** Mélange linéaire de {@code a} vers {@code b} ({@code t} = 0 donne a, 1 donne b). */
    public static Color mix(Color a, Color b, double t) {
        return new Color((int) (a.getRed() + (b.getRed() - a.getRed()) * t),
                (int) (a.getGreen() + (b.getGreen() - a.getGreen()) * t),
                (int) (a.getBlue() + (b.getBlue() - a.getBlue()) * t));
    }

    /** Remplit {@code shape} d'un dégradé vertical (éclairé par le haut) puis la cerne. */
    public static void shaded(Graphics2D g, Shape shape, Color base) {
        Rectangle2D b = shape.getBounds2D();
        g.setPaint(new GradientPaint((float) b.getX(), (float) b.getY(), mix(base, Color.WHITE, 0.3),
                (float) b.getX(), (float) b.getMaxY(), mix(base, Color.BLACK, 0.2)));
        g.fill(shape);
        outline(g, shape);
    }

    /** Trace le contour sombre commun autour de {@code shape}. */
    public static void outline(Graphics2D g, Shape shape) {
        Stroke saved = g.getStroke();
        g.setColor(OUTLINE);
        g.setStroke(OUTLINE_STROKE);
        g.draw(shape);
        g.setStroke(saved);
    }

    /** Ligne brisée ouverte à partir de coordonnées {x0, y0, x1, y1, ...}. */
    public static Path2D polyline(double... xy) {
        Path2D path = new Path2D.Double();
        path.moveTo(xy[0], xy[1]);
        for (int i = 2; i < xy.length; i += 2) {
            path.lineTo(xy[i], xy[i + 1]);
        }
        return path;
    }

    /** Polygone fermé à partir de coordonnées {x0, y0, x1, y1, ...}. */
    public static Path2D polygon(double... xy) {
        Path2D path = polyline(xy);
        path.closePath();
        return path;
    }

    /** Halo circulaire de couleur {@code c} qui s'estompe jusqu'à {@code radius}. */
    public static void glow(Graphics2D g, double cx, double cy, double radius, Color c) {
        if (radius <= 0) {
            return;
        }
        g.setPaint(new RadialGradientPaint((float) cx, (float) cy, (float) radius, new float[] {0f, 1f},
                new Color[] {c, alpha(c, 0)}));
        g.fill(new Ellipse2D.Double(cx - radius, cy - radius, radius * 2, radius * 2));
    }
}
