package tn.enicar.skycourier.powerup;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import tn.enicar.skycourier.world.Sprites;

/**
 * Décorateur concret : arme qui permet de tirer des projectiles (touche X).
 */
public final class Blaster extends PowerUpDecorator {

    private static final Color BARREL = new Color(60, 60, 70);
    private static final double LENGTH = 16;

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
        double armY = body.getCenterY() + 1;
        double barrelX = facing >= 0 ? body.getMaxX() - 5 : body.getX() - (LENGTH - 5);
        Sprites.shaded(g, new RoundRectangle2D.Double(barrelX, armY, LENGTH, 5.5, 3, 3), BARREL);
        Color energy = type().getColor();
        g.setColor(energy);
        g.fill(new Rectangle2D.Double(barrelX + 4.5, armY + 2, 7, 1.5));
        double tipX = facing >= 0 ? barrelX + LENGTH : barrelX;
        double charge = Math.abs(Math.sin(now * 10));
        Sprites.glow(g, tipX, armY + 2.75, 4 + 3 * charge, Sprites.alpha(energy, 200));
        g.setColor(energy);
        g.fill(new Ellipse2D.Double(tipX - 2, armY + 0.75, 4, 4));
    }
}
