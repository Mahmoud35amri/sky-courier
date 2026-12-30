package tn.enicar.skycourier.boss;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.util.Objects;
import tn.enicar.skycourier.enemy.Enemy;
import tn.enicar.skycourier.enemy.StillStrategy;
import tn.enicar.skycourier.logging.GameLogger;
import tn.enicar.skycourier.world.World;

/**
 * Boss du dernier niveau : un drone blindé qui garde la sortie.
 * <ul>
 *   <li>Contexte du patron <b>State</b> : sa phase ({@link WardenPhase}) décide de ses transitions,
 *       de sa vulnérabilité et de sa dangerosité ; chaque transition est tracée.</li>
 *   <li>Contexte du patron <b>Strategy</b> (hérité d'{@link Enemy}) : chaque phase lui donne
 *       sa stratégie de déplacement (suivre, plonger, rester immobile).</li>
 * </ul>
 * Trois coups (écrasement ou tir, uniquement quand il est assommé) le détruisent.
 */
public final class Warden extends Enemy {

    public static final int WIDTH = 72;
    public static final int HEIGHT = 52;
    public static final int MAX_HP = 3;
    public static final double TRACK_SPEED = 110;
    /** Zone survolée : de part et d'autre de sa position de départ (px). */
    public static final double ARENA_RANGE = 12 * 32.0;
    /** Points gagnés à chaque coup porté. */
    public static final int POINTS_PER_HIT = 500;

    private static final Color HULL = new Color(46, 22, 58);
    private static final Color TRIM = new Color(239, 71, 111);
    private static final Color EYE_WHITE = new Color(255, 236, 220);
    private static final Color EYE_RED = new Color(255, 40, 70);
    private static final Color STUN_CORE = new Color(255, 209, 102);
    private static final Color BEAM = new Color(255, 60, 80);
    private static final Color ROTOR = new Color(180, 186, 214);
    private static final double BEAM_LENGTH = 600;

    private final double homeY;
    private final double minX;
    private final double maxX;
    private WardenPhase phase;
    private int hitsTaken;

    public Warden(double x, double y) {
        super(x, y, WIDTH, HEIGHT, new StillStrategy());
        this.homeY = y;
        this.minX = x - ARENA_RANGE;
        this.maxX = x + ARENA_RANGE;
        this.phase = new AimingPhase();
        phase.enter(this);
    }

    @Override
    public void update(double dt, World world) {
        phase.update(this, world, dt);
        getStrategy().move(this, world, dt);
    }

    /** Change de phase et trace la transition : {@code Warden#9: AIMING -> SLAM}. */
    void setPhase(WardenPhase next) {
        GameLogger.getInstance().state(getName(), phase.name(), next.name());
        phase = Objects.requireNonNull(next, "next");
        next.enter(this);
    }

    /**
     * Un coup ne compte que si le boss est assommé ; sinon il est sans effet.
     *
     * @return vrai si ce coup le détruit
     */
    @Override
    public boolean takeHit(String cause) {
        if (!isVulnerable()) {
            return false;
        }
        hitsTaken++;
        GameLogger.getInstance().collision(getName() + " hit (" + getHp() + "/" + MAX_HP + " HP left)");
        if (hitsTaken >= MAX_HP) {
            destroy(cause);
            return true;
        }
        setPhase(new AimingPhase());
        return false;
    }

    /** Plus il est touché, plus il vise vite et se déplace rapidement. */
    double rage() {
        return 1 + 0.3 * hitsTaken;
    }

    @Override
    public boolean isVulnerable() {
        return phase.vulnerable();
    }

    @Override
    public boolean isHarmful() {
        return phase.harmful();
    }

    @Override
    public boolean isStompable() {
        return phase.vulnerable();
    }

    @Override
    public boolean isBoss() {
        return true;
    }

    @Override
    public int getScoreValue() {
        return POINTS_PER_HIT;
    }

    public int getHp() {
        return MAX_HP - hitsTaken;
    }

    /** Nom de la phase courante (HUD, tests). */
    public String getPhaseName() {
        return phase.name();
    }

    double getHomeY() {
        return homeY;
    }

    double getMinX() {
        return minX;
    }

    double getMaxX() {
        return maxX;
    }

    // ---------------------------------------------------------------- rendu

    @Override
    public void render(Graphics2D g, double time) {
        int ix = (int) x;
        int iy = (int) y;
        if (phase.warning()) {
            int alpha = 50 + (int) (40 * Math.abs(Math.sin(time * 14)));
            g.setColor(new Color(BEAM.getRed(), BEAM.getGreen(), BEAM.getBlue(), alpha));
            g.fillRect(ix + 10, iy + HEIGHT, WIDTH - 20, (int) BEAM_LENGTH);
        }
        drawRotors(g, ix, iy, time);
        g.setColor(HULL);
        g.fillRoundRect(ix, iy + 8, WIDTH, HEIGHT - 8, 18, 18);
        g.setColor(TRIM);
        g.setStroke(new BasicStroke(3f));
        g.drawRoundRect(ix, iy + 8, WIDTH, HEIGHT - 8, 18, 18);
        g.setStroke(new BasicStroke(1f));
        g.fillRect(ix + 8, iy + HEIGHT - 8, WIDTH - 16, 4);
        if (phase.vulnerable()) {
            drawStunned(g, ix, iy, time);
        } else {
            drawEye(g, ix, iy);
        }
    }

    private void drawRotors(Graphics2D g, int ix, int iy, double time) {
        int blade = phase.vulnerable() ? 10 : 18 + (int) (Math.abs(Math.sin(time * 40)) * 10);
        g.setColor(ROTOR);
        g.fillRect(ix + 14 - blade / 2, iy, blade, 3);
        g.fillRect(ix + WIDTH - 14 - blade / 2, iy, blade, 3);
        g.fillRect(ix + 13, iy + 2, 2, 7);
        g.fillRect(ix + WIDTH - 15, iy + 2, 2, 7);
    }

    private void drawEye(Graphics2D g, int ix, int iy) {
        int cx = ix + WIDTH / 2;
        int cy = iy + 28;
        g.setColor(EYE_WHITE);
        g.fillOval(cx - 13, cy - 11, 26, 22);
        g.setColor(EYE_RED);
        g.fillOval(cx - 6 + getFacing() * 5, cy - 6, 12, 12);
    }

    /** Assommé : cœur jaune clignotant et arcs électriques. */
    private void drawStunned(Graphics2D g, int ix, int iy, double time) {
        int cx = ix + WIDTH / 2;
        int cy = iy + 28;
        boolean flash = ((int) (time * 10)) % 2 == 0;
        g.setColor(flash ? STUN_CORE : EYE_WHITE);
        g.fillOval(cx - 12, cy - 10, 24, 20);
        g.setColor(STUN_CORE);
        for (int i = 0; i < 3; i++) {
            double angle = time * 6 + i * 2.1;
            int sx = cx + (int) (Math.cos(angle) * 30);
            int sy = iy + 2 + (int) (Math.sin(angle) * 6);
            g.fillRect(sx - 2, sy - 2, 4, 4);
        }
    }
}
