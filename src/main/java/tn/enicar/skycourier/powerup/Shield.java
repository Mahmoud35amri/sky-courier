package tn.enicar.skycourier.powerup;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.Stroke;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Rectangle2D;
import tn.enicar.skycourier.logging.GameLogger;
import tn.enicar.skycourier.world.Sprites;

/**
 * Décorateur concret : bulle d'énergie qui absorbe un coup, puis disparaît.
 */
public final class Shield extends PowerUpDecorator {

    /** En dessous de ce temps restant, la bulle clignote pour prévenir le joueur. */
    private static final double WARNING_TIME = 2.0;
    private static final BasicStroke RIM = new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND);
    private static final Color GLINT = new Color(255, 255, 255, 170);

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
        double cx = bubble.getCenterX();
        double cy = bubble.getCenterY();
        // Plus dense sur les bords : une sphère d'énergie plutôt qu'un disque plat.
        g.setPaint(new RadialGradientPaint((float) cx, (float) cy, (float) bubble.getHeight() / 2,
                new float[] {0.5f, 1f}, new Color[] {Sprites.alpha(base, 10), Sprites.alpha(base, 120)}));
        g.fill(bubble);
        Stroke saved = g.getStroke();
        g.setStroke(RIM);
        g.setColor(Sprites.alpha(base, 210));
        g.draw(bubble);
        g.setColor(GLINT);
        g.draw(new Arc2D.Double(bubble.getX() + 4, bubble.getY() + 4, bubble.getWidth() - 8, bubble.getHeight() - 8,
                105, 55, Arc2D.OPEN));
        g.setStroke(saved);
        double a = now * 3;
        double sx = cx + Math.cos(a) * bubble.getWidth() / 2;
        double sy = cy + Math.sin(a) * bubble.getHeight() / 2;
        Sprites.glow(g, sx, sy, 5, Sprites.alpha(Color.WHITE, 200));
    }
}
