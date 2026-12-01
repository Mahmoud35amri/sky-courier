package tn.enicar.skycourier.powerup;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;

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
        int behind = facing >= 0 ? (int) body.getX() - 4 : (int) body.getMaxX() + 4;
        for (int i = 0; i < 3; i++) {
            int length = 10 + (int) (6 * Math.abs(Math.sin(now * 12 + i)));
            int lineY = (int) body.getY() + 8 + i * 7;
            g.setColor(new Color(base.getRed(), base.getGreen(), base.getBlue(), 170 - i * 40));
            int startX = facing >= 0 ? behind - length : behind;
            g.fillRect(startX, lineY, length, 2);
        }
    }
}
