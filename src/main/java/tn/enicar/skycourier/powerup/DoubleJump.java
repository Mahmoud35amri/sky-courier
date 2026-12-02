package tn.enicar.skycourier.powerup;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;

/**
 * Décorateur concret : un saut supplémentaire en l'air, et de petites ailes sur le coursier.
 */
public final class DoubleJump extends PowerUpDecorator {

    public DoubleJump(PlayerAbilities wrapped, double appliedAt) {
        super(wrapped, appliedAt);
    }

    @Override
    public PowerUpType type() {
        return PowerUpType.DOUBLE_JUMP;
    }

    @Override
    protected PowerUpDecorator rewrap(PlayerAbilities inner) {
        return new DoubleJump(inner, getAppliedAt());
    }

    @Override
    public int extraJumps() {
        return wrapped.extraJumps() + 1;
    }

    @Override
    public void drawEffects(Graphics2D g, Rectangle2D body, int facing, double now) {
        super.drawEffects(g, body, facing, now);
        Color base = type().getColor();
        g.setColor(new Color(base.getRed(), base.getGreen(), base.getBlue(), 200));
        int flap = (int) (Math.sin(now * 14) * 3);
        int top = (int) body.getY() + 10;
        int left = (int) body.getX();
        int right = (int) body.getMaxX();
        g.fillPolygon(new int[] {left, left - 10, left - 6}, new int[] {top, top - 6 + flap, top + 6}, 3);
        g.fillPolygon(new int[] {right, right + 10, right + 6}, new int[] {top, top - 6 + flap, top + 6}, 3);
    }
}
