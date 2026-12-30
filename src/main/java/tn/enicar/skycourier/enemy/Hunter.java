package tn.enicar.skycourier.enemy;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import tn.enicar.skycourier.world.Sprites;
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
    private static final Color SPIKE = new Color(170, 45, 120);
    private static final Color CORE = new Color(40, 10, 40);
    private static final Color EYE = new Color(255, 60, 60);
    private static final Color AURA_IDLE = new Color(241, 91, 181, 70);
    private static final Color AURA_CHASE = new Color(255, 60, 90, 120);
    private static final Color GLOSS = new Color(255, 255, 255, 110);
    private static final int SPIKES = 8;
    private static final double CENTER = SIZE / 2.0;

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

    /** Orbe hérissé : ses pointes tournent plus vite et son œil se plisse quand il chasse. */
    @Override
    public void render(Graphics2D g, double time) {
        Graphics2D s = (Graphics2D) g.create();
        try {
            s.translate(Math.round(x), Math.round(y));
            double pulse = chasing ? Math.abs(Math.sin(time * 10)) * 4 : Math.sin(time * 2) * 1.5;
            Sprites.glow(s, CENTER, CENTER, 19 + pulse, chasing ? AURA_CHASE : AURA_IDLE);
            drawSpikes(s, time * (chasing ? 6 : 1.5));
            Sprites.shaded(s, new Ellipse2D.Double(1, 1, SIZE - 2, SIZE - 2), SHELL);
            s.setColor(GLOSS);
            s.fill(new Arc2D.Double(5, 3.5, 12, 7, 20, 140, Arc2D.CHORD));
            drawEye(s);
        } finally {
            s.dispose();
        }
    }

    private static void drawSpikes(Graphics2D g, double spin) {
        Path2D spikes = new Path2D.Double();
        for (int i = 0; i < SPIKES; i++) {
            double a = spin + i * 2 * Math.PI / SPIKES;
            spikes.append(Sprites.polygon(
                    CENTER + Math.cos(a - 0.3) * 10, CENTER + Math.sin(a - 0.3) * 10,
                    CENTER + Math.cos(a) * 16.5, CENTER + Math.sin(a) * 16.5,
                    CENTER + Math.cos(a + 0.3) * 10, CENTER + Math.sin(a + 0.3) * 10), false);
        }
        g.setColor(SPIKE);
        g.fill(spikes);
        Sprites.outline(g, spikes);
    }

    private void drawEye(Graphics2D g) {
        g.setColor(CORE);
        g.fill(new Ellipse2D.Double(CENTER - 7.5, CENTER - 7.5, 15, 15));
        double eyeX = CENTER + getFacing() * 2.5;
        double eyeHeight = chasing ? 3.5 : 7;
        Sprites.glow(g, eyeX, CENTER, 7, Sprites.alpha(EYE, chasing ? 200 : 120));
        g.setColor(EYE);
        g.fill(new Ellipse2D.Double(eyeX - 3.5, CENTER - eyeHeight / 2, 7, eyeHeight));
        g.setColor(Color.WHITE);
        g.fill(new Ellipse2D.Double(eyeX - 2, CENTER - eyeHeight / 2 + 0.5, 1.6, 1.6));
    }
}
