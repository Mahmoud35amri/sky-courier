package tn.enicar.skycourier.enemy;

import java.awt.Color;
import java.awt.Graphics2D;

/**
 * Drone de surveillance qui ondule en l'air. Se neutralise en lui sautant dessus.
 */
public class Drone extends Enemy {

    public static final int WIDTH = 28;
    public static final int HEIGHT = 18;

    private static final Color BODY = new Color(155, 93, 229);
    private static final Color ROTOR = new Color(220, 220, 235);
    private static final Color LENS = new Color(254, 228, 64);

    public Drone(double x, double y, MovementStrategy strategy) {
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
        int blade = (int) (Math.abs(Math.sin(time * 30)) * 10) + 2;
        g.setColor(ROTOR);
        g.fillRect(ix + 6 - blade / 2, iy, blade, 2);
        g.fillRect(ix + WIDTH - 6 - blade / 2, iy, blade, 2);
        g.setColor(BODY);
        g.fillRoundRect(ix, iy + 4, WIDTH, HEIGHT - 4, 10, 10);
        g.setColor(LENS);
        g.fillOval(ix + WIDTH / 2 - 3, iy + 8, 6, 6);
    }
}
