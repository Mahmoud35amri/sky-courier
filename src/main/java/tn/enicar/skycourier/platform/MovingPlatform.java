package tn.enicar.skycourier.platform;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.Objects;
import tn.enicar.skycourier.enemy.MovementStrategy;
import tn.enicar.skycourier.world.DynamicPlatform;
import tn.enicar.skycourier.world.Mobile;
import tn.enicar.skycourier.world.World;

/**
 * Plate-forme volante qui se déplace selon une {@link MovementStrategy} — les mêmes stratégies
 * que les ennemis (patron <b>Strategy</b> réutilisé : ici {@code HoverStrategy} sans ondulation).
 * Le coursier posé dessus est emporté avec elle.
 */
public class MovingPlatform extends DynamicPlatform implements Mobile {

    private static final Color BODY = new Color(36, 44, 78);
    private static final Color EDGE = new Color(76, 201, 240);
    private static final Color THRUSTER = new Color(76, 201, 240, 110);

    private final MovementStrategy strategy;
    private double deltaX;
    private double deltaY;

    public MovingPlatform(double x, double y, double width, MovementStrategy strategy) {
        super(x, y, width);
        this.strategy = Objects.requireNonNull(strategy, "strategy");
    }

    public MovementStrategy getStrategy() {
        return strategy;
    }

    @Override
    public void update(double dt, World world) {
        double startX = x;
        double startY = y;
        strategy.move(this, world, dt);
        deltaX = x - startX;
        deltaY = y - startY;
    }

    @Override
    public void moveBy(double dx, double dy) {
        x += dx;
        y += dy;
    }

    @Override
    public boolean isSolid() {
        return true;
    }

    @Override
    public double getDeltaX() {
        return deltaX;
    }

    @Override
    public double getDeltaY() {
        return deltaY;
    }

    @Override
    public void render(Graphics2D g, double time) {
        int ix = (int) x;
        int iy = (int) y;
        int w = (int) width;
        int flame = 4 + (int) (Math.abs(Math.sin(time * 18)) * 4);
        g.setColor(THRUSTER);
        g.fillOval(ix + 6, iy + THICKNESS - 2, 8, flame + 4);
        g.fillOval(ix + w - 14, iy + THICKNESS - 2, 8, flame + 4);
        g.setColor(BODY);
        g.fillRoundRect(ix, iy, w, THICKNESS, 8, 8);
        g.setColor(EDGE);
        g.fillRect(ix + 2, iy, w - 4, 3);
        for (int lx = ix + 12; lx < ix + w - 8; lx += 16) {
            g.fillRect(lx, iy + 7, 6, 2);
        }
    }
}
