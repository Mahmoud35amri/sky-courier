package tn.enicar.skycourier.enemy;

import java.awt.Color;
import java.awt.Graphics2D;
import tn.enicar.skycourier.world.World;

/**
 * Sentinelle volante : plane sur place puis traque le joueur quand il s'approche.
 * Illustre le changement de stratégie à l'exécution. Ne peut être détruite qu'au Blaster.
 */
public class Hunter extends Enemy {

    public static final int SIZE = 26;
    public static final double AGGRO_RANGE = 230;
    public static final double GIVE_UP_RANGE = 380;
    public static final double CHASE_SPEED = 95;

    private static final Color SHELL = new Color(241, 91, 181);
    private static final Color CORE = new Color(40, 10, 40);
    private static final Color EYE = new Color(255, 60, 60);

    private boolean chasing;

    public Hunter(double x, double y, MovementStrategy strategy) {
        super(x, y, SIZE, SIZE, strategy);
    }

    /** Fabrique la stratégie d'attente du Hunter (utilisée au départ et quand il abandonne). */
    public static MovementStrategy idleStrategy() {
        return new HoverStrategy(40, 40, 8);
    }

    @Override
    protected void think(World world) {
        double distance = world.getPlayerBounds()
                .map(p -> Math.hypot(p.getCenterX() - getCenterX(), p.getCenterY() - getCenterY()))
                .orElse(Double.MAX_VALUE);
        if (!chasing && distance < AGGRO_RANGE) {
            chasing = true;
            setStrategy(new ChaseStrategy(CHASE_SPEED), "player within " + Math.round(distance) + "px");
        } else if (chasing && distance > GIVE_UP_RANGE) {
            chasing = false;
            setStrategy(idleStrategy(), "player lost");
        }
    }

    @Override
    public boolean isStompable() {
        return false;
    }

    @Override
    public int getScoreValue() {
        return 300;
    }

    @Override
    public void render(Graphics2D g, double time) {
        int ix = (int) x;
        int iy = (int) y;
        int pulse = chasing ? (int) (Math.abs(Math.sin(time * 10)) * 4) : 0;
        g.setColor(new Color(241, 91, 181, 60));
        g.fillOval(ix - 4 - pulse, iy - 4 - pulse, SIZE + 8 + pulse * 2, SIZE + 8 + pulse * 2);
        g.setColor(SHELL);
        g.fillOval(ix, iy, SIZE, SIZE);
        g.setColor(CORE);
        g.fillOval(ix + 5, iy + 5, SIZE - 10, SIZE - 10);
        g.setColor(EYE);
        int eyeX = ix + SIZE / 2 - 3 + getFacing() * 4;
        g.fillOval(eyeX, iy + SIZE / 2 - 3, 6, 6);
    }
}
