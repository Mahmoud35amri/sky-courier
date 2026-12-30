package tn.enicar.skycourier.enemy;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.QuadCurve2D;
import java.awt.geom.RoundRectangle2D;
import tn.enicar.skycourier.world.Sprites;

/**
 * Robot rampant qui patrouille sur les toits. Se neutralise en lui sautant dessus.
 */
public class Crawler extends Enemy {

    public static final int WIDTH = 28;
    public static final int HEIGHT = 20;
    public static final double SPEED = 70;

    private static final Color SHELL = new Color(239, 71, 111);
    private static final Color LEGS = new Color(120, 30, 55);
    private static final Color EYE = new Color(255, 236, 160);
    private static final Color SEAM = new Color(110, 20, 50, 150);
    private static final Color GLOSS = new Color(255, 255, 255, 90);
    private static final BasicStroke LEG_STROKE = new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND);
    private static final double[] LEG_X = {6, 14, 22};

    public Crawler(double x, double y, MovementStrategy strategy) {
        super(x, y, WIDTH, HEIGHT, strategy);
    }

    @Override
    public boolean isStompable() {
        return true;
    }

    @Override
    public int getScoreValue() {
        return 200;
    }

    /** Scarabée blindé dessiné tourné vers la droite, puis retourné selon le sens de marche. */
    @Override
    public void render(Graphics2D g, double time) {
        Graphics2D s = (Graphics2D) g.create();
        try {
            s.translate(Math.round(x), Math.round(y));
            if (getFacing() < 0) {
                s.translate(WIDTH, 0);
                s.scale(-1, 1);
            }
            double gait = time * 14 + x * 0.1;
            drawLegs(s, gait);
            s.translate(0, Math.abs(Math.sin(gait)) * -1);
            drawAntennae(s, time);
            drawShell(s);
            Sprites.glow(s, 22, 10, 6, Sprites.alpha(EYE, 150));
            s.setColor(EYE);
            s.fill(new Ellipse2D.Double(20, 7.5, 5, 5));
        } finally {
            s.dispose();
        }
    }

    /** Trois pattes qui avancent en alternance. */
    private static void drawLegs(Graphics2D g, double gait) {
        g.setColor(LEGS);
        g.setStroke(LEG_STROKE);
        for (int i = 0; i < LEG_X.length; i++) {
            double step = Math.sin(gait + i * 2.1) * 2.5;
            g.draw(new Line2D.Double(LEG_X[i], 14, LEG_X[i] + step, HEIGHT - 1));
        }
    }

    private static void drawAntennae(Graphics2D g, double time) {
        double wiggle = Math.sin(time * 9) * 1.2;
        g.setColor(LEGS);
        g.setStroke(LEG_STROKE);
        g.draw(new Line2D.Double(21, 6, 25 + wiggle, 1));
        g.setColor(EYE);
        g.fill(new Ellipse2D.Double(24 + wiggle, 0, 2.5, 2.5));
    }

    private static void drawShell(Graphics2D g) {
        g.setColor(LEGS);
        g.fill(new RoundRectangle2D.Double(2, 12, 24, 5, 4, 4));
        Arc2D dome = new Arc2D.Double(0, 3, WIDTH, 22, 0, 180, Arc2D.CHORD);
        Sprites.shaded(g, dome, SHELL);
        g.setColor(SEAM);
        g.draw(new QuadCurve2D.Double(18, 4.5, 22, 9, 19, 14));
        g.fill(new Ellipse2D.Double(5, 9, 3.5, 2.5));
        g.fill(new Ellipse2D.Double(11, 7, 3.5, 2.5));
        g.setColor(GLOSS);
        g.fill(new Ellipse2D.Double(6, 5, 9, 3));
    }
}
