package tn.enicar.skycourier.powerup;

import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Rectangle2D;
import tn.enicar.skycourier.world.Sprites;

/**
 * Décorateur concret : un saut supplémentaire en l'air, et de petites ailes sur le coursier.
 */
public final class DoubleJump extends PowerUpDecorator {

    private static final int FEATHERS = 3;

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
        double flap = Math.sin(now * 14) * 0.3;
        double top = body.getY() + 11;
        drawWing(g, body.getX() + 1, top, -1, flap);
        drawWing(g, body.getMaxX() - 1, top, 1, flap);
    }

    /** Aile de trois plumes en éventail, du côté {@code side} (-1 gauche, 1 droite). */
    private void drawWing(Graphics2D g, double rootX, double rootY, int side, double flap) {
        Graphics2D wing = (Graphics2D) g.create();
        try {
            wing.translate(rootX, rootY);
            wing.scale(side, 1);
            AffineTransform root = wing.getTransform();
            for (int i = FEATHERS - 1; i >= 0; i--) {
                wing.rotate(-0.75 + i * 0.4 + flap);
                Sprites.shaded(wing, new Ellipse2D.Double(0, -2, 12 - i * 2.5, 4), type().getColor());
                wing.setTransform(root);
            }
        } finally {
            wing.dispose();
        }
    }
}
