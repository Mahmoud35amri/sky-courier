package tn.enicar.skycourier.world;

import java.awt.Color;
import java.awt.Graphics2D;

/**
 * Feuille : tir du Blaster. Avance en ligne droite et disparaît contre un mur ou après sa portée.
 */
public class Projectile extends Entity {

    public static final double SPEED = 620;
    public static final double RANGE = 480;

    private static final Color BOLT = new Color(255, 159, 28);
    private static final Color TRAIL = new Color(255, 159, 28, 90);

    private final int direction;
    private double travelled;

    /** @param direction +1 vers la droite, -1 vers la gauche */
    public Projectile(double x, double y, int direction) {
        super(x, y, 14, 4);
        this.direction = direction >= 0 ? 1 : -1;
    }

    @Override
    public void update(double dt, World world) {
        double step = direction * SPEED * dt;
        x += step;
        travelled += Math.abs(step);
        if (world.overlapsSolid(x, y, width, height)) {
            destroy("hit a wall");
        } else if (travelled > RANGE) {
            destroy("out of range");
        }
    }

    @Override
    public void render(Graphics2D g, double time) {
        g.setColor(TRAIL);
        g.fillRect((int) (x - direction * 10), (int) y, (int) width, (int) height);
        g.setColor(BOLT);
        g.fillRoundRect((int) x, (int) y, (int) width, (int) height, 4, 4);
    }

    public int getDirection() {
        return direction;
    }
}
