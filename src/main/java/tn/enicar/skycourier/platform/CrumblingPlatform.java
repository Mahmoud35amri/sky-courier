package tn.enicar.skycourier.platform;

import java.awt.Color;
import java.awt.Graphics2D;
import tn.enicar.skycourier.logging.GameLogger;
import tn.enicar.skycourier.world.DynamicPlatform;
import tn.enicar.skycourier.world.World;

/**
 * Dalle fragile : elle tremble dès qu'on s'y pose, s'effondre peu après, puis se reforme.
 * <pre>INTACT → (posé dessus) SHAKING → FALLEN → (délai) INTACT</pre>
 */
public class CrumblingPlatform extends DynamicPlatform {

    /** Temps de tremblement avant l'effondrement, puis temps avant de se reformer (s). */
    public static final double SHAKE_TIME = 0.5;
    public static final double REBUILD_TIME = 3.0;
    private static final double FALL_ANIMATION = 0.6;

    private static final Color SLAB = new Color(120, 104, 92);
    private static final Color SLAB_TOP = new Color(176, 156, 136);
    private static final Color CRACK = new Color(52, 40, 34);

    /** Étapes de vie de la dalle. */
    enum Phase { INTACT, SHAKING, FALLEN }

    private Phase phase = Phase.INTACT;
    private double timer;

    public CrumblingPlatform(double x, double y, double width) {
        super(x, y, width);
    }

    Phase getPhase() {
        return phase;
    }

    @Override
    public boolean isSolid() {
        return phase != Phase.FALLEN;
    }

    @Override
    public void stoodOn() {
        if (phase == Phase.INTACT) {
            phase = Phase.SHAKING;
            timer = SHAKE_TIME;
        }
    }

    @Override
    public void update(double dt, World world) {
        if (phase == Phase.INTACT) {
            return;
        }
        timer -= dt;
        if (timer > 0) {
            return;
        }
        if (phase == Phase.SHAKING) {
            phase = Phase.FALLEN;
            timer = REBUILD_TIME;
            GameLogger.getInstance().entity(getName() + " crumbled");
        } else {
            phase = Phase.INTACT;
            GameLogger.getInstance().entity(getName() + " rebuilt");
        }
    }

    @Override
    public void render(Graphics2D g, double time) {
        int ix = (int) x;
        int iy = (int) y;
        int w = (int) width;
        if (phase == Phase.FALLEN) {
            double fallen = REBUILD_TIME - timer;
            if (fallen < FALL_ANIMATION) {
                drawSlab(g, ix, iy + (int) (fallen * fallen * 500), w, (int) (255 * (1 - fallen / FALL_ANIMATION)));
            }
            return;
        }
        int shake = phase == Phase.SHAKING ? (int) Math.round(Math.sin(time * 70) * 2) : 0;
        drawSlab(g, ix + shake, iy, w, 255);
    }

    private static void drawSlab(Graphics2D g, int ix, int iy, int w, int alpha) {
        g.setColor(withAlpha(SLAB, alpha));
        g.fillRect(ix, iy, w, THICKNESS);
        g.setColor(withAlpha(SLAB_TOP, alpha));
        g.fillRect(ix, iy, w, 3);
        g.setColor(withAlpha(CRACK, alpha));
        for (int cx = ix + 10; cx < ix + w - 4; cx += 21) {
            g.drawLine(cx, iy + 3, cx + 4, iy + 8);
            g.drawLine(cx + 4, iy + 8, cx + 1, iy + THICKNESS);
        }
    }

    private static Color withAlpha(Color c, int alpha) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), Math.max(0, Math.min(255, alpha)));
    }
}
