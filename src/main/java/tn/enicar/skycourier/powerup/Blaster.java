package tn.enicar.skycourier.powerup;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;

/**
 * Décorateur concret : arme qui permet de tirer des projectiles (touche X).
 */
public final class Blaster extends PowerUpDecorator {

    private static final Color BARREL = new Color(60, 60, 70);

    public Blaster(PlayerAbilities wrapped, double appliedAt) {
        super(wrapped, appliedAt);
    }

    @Override
    public PowerUpType type() {
        return PowerUpType.BLASTER;
    }

    @Override
    protected PowerUpDecorator rewrap(PlayerAbilities inner) {
        return new Blaster(inner, getAppliedAt());
    }

    @Override
    public boolean canShoot() {
        return true;
    }

    @Override
    public void drawEffects(Graphics2D g, Rectangle2D body, int facing, double now) {
        super.drawEffects(g, body, facing, now);
        int armY = (int) body.getCenterY() + 1;
        int barrelX = facing >= 0 ? (int) body.getMaxX() - 4 : (int) body.getX() - 10;
        g.setColor(BARREL);
        g.fillRect(barrelX, armY, 14, 5);
        g.setColor(type().getColor());
        int tipX = facing >= 0 ? barrelX + 12 : barrelX - 2;
        g.fillOval(tipX, armY, 4 + (int) (2 * Math.abs(Math.sin(now * 10))), 5);
    }
}
