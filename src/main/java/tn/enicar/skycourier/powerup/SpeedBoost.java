package tn.enicar.skycourier.powerup;

import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import tn.enicar.skycourier.world.Sprites;

/**
 * Décorateur concret : multiplie la vitesse de course et laisse une traînée derrière le coursier.
 */
public final class SpeedBoost extends PowerUpDecorator {

    public static final double MULTIPLIER = 1.6;

    public SpeedBoost(PlayerAbilities wrapped, double appliedAt) {
        super(wrapped, appliedAt);
    }

    @Override
    public PowerUpType type() {
        return PowerUpType.SPEED_BOOST;
    }

    @Override
    protected PowerUpDecorator rewrap(PlayerAbilities inner) {
        return new SpeedBoost(inner, getAppliedAt());
    }

    @Override
    public double speedMultiplier() {
        return wrapped.speedMultiplier() * MULTIPLIER;
    }

    @Override
    public void drawEffects(Graphics2D g, Rectangle2D body, int facing, double now) {
        super.drawEffects(g, body, facing, now);
        Color base = type().getColor();
        // Derrière la sacoche, qui dépasse de 5 px dans le dos.
        int direction = facing >= 0 ? 1 : -1;
        double behind = direction > 0 ? body.getX() - 7 : body.getMaxX() + 7;
        for (int i = 0; i < 3; i++) {
            double length = 12 + 8 * Math.abs(Math.sin(now * 12 + i));
            double lineY = body.getY() + 8 + i * 7;
            double tailX = behind - direction * length;
            // Traînée effilée : opaque contre le coursier, transparente au bout.
            g.setPaint(new GradientPaint((float) tailX, 0, Sprites.alpha(base, 0),
                    (float) behind, 0, Sprites.alpha(base, 200 - i * 40)));
            g.fill(new RoundRectangle2D.Double(Math.min(tailX, behind), lineY, length, 2.5, 2.5, 2.5));
        }
    }
}
