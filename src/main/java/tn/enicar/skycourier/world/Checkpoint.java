package tn.enicar.skycourier.world;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;

/**
 * Feuille : drapeau de point de passage. Une fois touché, le coursier réapparaît ici
 * après une chute ou un coup, au lieu du départ du niveau.
 */
public class Checkpoint extends Entity {

    public static final int WIDTH = 20;
    public static final int HEIGHT = 48;

    private static final Color POLE = new Color(160, 170, 200);
    private static final Color FLAG_OFF = new Color(90, 96, 130);
    private static final Color FLAG_ON = new Color(6, 214, 160);

    private boolean active;

    public Checkpoint(double x, double y) {
        super(x, y, WIDTH, HEIGHT);
    }

    /** @return vrai si le drapeau vient d'être levé (faux s'il l'était déjà). */
    public boolean activate() {
        boolean changed = !active;
        active = true;
        return changed;
    }

    public boolean isActive() {
        return active;
    }

    /** Pieds du coursier à la réapparition : au centre du drapeau, sur le toit. */
    public double getFootX() {
        return getCenterX();
    }

    public double getFootY() {
        return y + height;
    }

    @Override
    public void render(Graphics2D g, double time) {
        int ix = (int) x;
        int iy = (int) y;
        g.setColor(POLE);
        g.setStroke(new BasicStroke(3f));
        g.drawLine(ix + 3, iy + 2, ix + 3, iy + HEIGHT);
        g.setStroke(new BasicStroke(1f));
        int wave = active ? (int) (Math.sin(time * 6) * 3) : 0;
        int flagTop = active ? iy + 2 : iy + 24;
        g.setColor(active ? FLAG_ON : FLAG_OFF);
        g.fillPolygon(new int[] {ix + 5, ix + WIDTH + 2, ix + 5},
                new int[] {flagTop, flagTop + 7 + wave, flagTop + 14}, 3);
    }
}
