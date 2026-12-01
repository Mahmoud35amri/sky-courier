package tn.enicar.skycourier.enemy;

import java.awt.Color;
import java.awt.Graphics2D;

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

    @Override
    public void render(Graphics2D g, double time) {
        int ix = (int) x;
        int iy = (int) y;
        int step = (int) (Math.sin(time * 14 + x * 0.1) * 3);
        g.setColor(LEGS);
        g.fillRect(ix + 4 + step, iy + HEIGHT - 5, 5, 5);
        g.fillRect(ix + WIDTH - 9 - step, iy + HEIGHT - 5, 5, 5);
        g.setColor(SHELL);
        g.fillRoundRect(ix, iy + 2, WIDTH, HEIGHT - 6, 12, 12);
        g.setColor(EYE);
        int eyeX = getFacing() > 0 ? ix + WIDTH - 10 : ix + 4;
        g.fillOval(eyeX, iy + 6, 6, 6);
    }
}
