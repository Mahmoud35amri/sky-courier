package tn.enicar.skycourier.powerup;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Rectangle2D;
import tn.enicar.skycourier.logging.GameLogger;

/**
 * Décorateur concret : bulle d'énergie qui absorbe un coup, puis disparaît.
 */
public final class Shield extends PowerUpDecorator {

    /** En dessous de ce temps restant, la bulle clignote pour prévenir le joueur. */
    private static final double WARNING_TIME = 2.0;

    public Shield(PlayerAbilities wrapped, double appliedAt) {
        super(wrapped, appliedAt);
    }

    @Override
    public PowerUpType type() {
        return PowerUpType.SHIELD;
    }

    @Override
    protected PowerUpDecorator rewrap(PlayerAbilities inner) {
        return new Shield(inner, getAppliedAt());
    }

    @Override
    public boolean hasShield() {
        return true;
    }

    /** Le bouclier le plus externe absorbe le coup : il se retire de la chaîne. */
    @Override
    public PlayerAbilities consumeShield() {
        GameLogger.getInstance().decorator(label() + " removed from Player (absorbed a hit)");
        return wrapped;
    }

    @Override
    public void drawEffects(Graphics2D g, Rectangle2D body, int facing, double now) {
        super.drawEffects(g, body, facing, now);
        boolean blinking = remaining(now) < WARNING_TIME && ((int) (now * 8)) % 2 == 0;
        if (blinking) {
            return;
        }
        Color base = type().getColor();
        Ellipse2D bubble = new Ellipse2D.Double(body.getX() - 8, body.getY() - 8,
                body.getWidth() + 16, body.getHeight() + 14);
        g.setColor(new Color(base.getRed(), base.getGreen(), base.getBlue(), 55));
        g.fill(bubble);
        g.setColor(new Color(base.getRed(), base.getGreen(), base.getBlue(), 200));
        g.setStroke(new BasicStroke(2f));
        g.draw(bubble);
        g.setStroke(new BasicStroke(1f));
    }
}
