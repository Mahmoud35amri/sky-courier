package tn.enicar.skycourier.player;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.util.Objects;
import java.util.Optional;
import tn.enicar.skycourier.core.Action;
import tn.enicar.skycourier.core.Input;
import tn.enicar.skycourier.event.EventBus;
import tn.enicar.skycourier.event.GameEvent;
import tn.enicar.skycourier.factory.EntityFactory;
import tn.enicar.skycourier.logging.GameLogger;
import tn.enicar.skycourier.powerup.BaseAbilities;
import tn.enicar.skycourier.powerup.PlayerAbilities;
import tn.enicar.skycourier.powerup.PowerUpDecorator;
import tn.enicar.skycourier.powerup.PowerUpType;
import tn.enicar.skycourier.world.DynamicPlatform;
import tn.enicar.skycourier.world.Level;
import tn.enicar.skycourier.world.Sprites;
import tn.enicar.skycourier.world.World;

/**
 * Le coursier contrôlé par le joueur.
 * <ul>
 *   <li>Contexte du patron <b>State</b> : son comportement dépend de {@link PlayerState}
 *       et chaque transition est tracée par {@link #setState(PlayerState)}.</li>
 *   <li>Client du patron <b>Decorator</b> : ses capacités ({@link PlayerAbilities}) sont
 *       enveloppées par les power-ups ramassés.</li>
 * </ul>
 */
public class Player {

    public static final double WIDTH = 22;
    public static final double HEIGHT = 30;
    public static final double RUN_SPEED = 230;
    // Vitesses d'impulsion réglées pour donner exactement les hauteurs de saut d'origine (calibrées à 60 i/s).
    public static final double JUMP_VELOCITY = -674;
    public static final double JUMP_CUT_VELOCITY = -244;
    public static final double STOMP_BOUNCE = -404;
    public static final double GRAVITY = 1900;
    public static final double MAX_FALL_SPEED = 900;
    public static final double FIRE_COOLDOWN = 0.3;
    /** Invulnérabilité après un coup absorbé par le bouclier. */
    public static final double HIT_GRACE = 1.0;
    /** Invulnérabilité après une réapparition. */
    public static final double RESPAWN_GRACE = 2.0;
    /** Délai pendant lequel on peut encore sauter après avoir quitté le bord d'un toit. */
    public static final double COYOTE_TIME = 0.1;
    /** Un appui sur saut juste avant l'atterrissage est retenu pendant ce délai. */
    public static final double JUMP_BUFFER = 0.12;
    /** Rendu : vitesse verticale (px/s) qui donne un étirement de 100 %, et étirement maximal. */
    private static final double STRETCH_SPEED = 6000;
    private static final double MAX_STRETCH = 0.12;
    /** Vitesse de chute (px/s) à partir de laquelle un atterrissage est signalé (poussière). */
    private static final double LANDING_EVENT_SPEED = 400;

    private static final int TILE = Level.TILE;
    private static final double EPSILON = 0.01;
    /**
     * Distance (px) sondée sous les pieds en descente : à très haute cadence, la chute d'une image est
     * plus petite qu'{@link #EPSILON} et n'atteindrait plus le sol (le coursier « décollerait » une image sur deux).
     */
    private static final double GROUND_PROBE = 0.05;
    private static final Color BODY = new Color(255, 159, 28);
    private static final Color BODY_DEAD = new Color(110, 110, 125);
    private static final Color BAG = new Color(200, 110, 20);
    private static final Color BUCKLE = new Color(255, 209, 102);
    private static final Color SCARF = new Color(239, 71, 111);
    private static final Color VISOR = new Color(11, 16, 38);
    private static final Color VISOR_TOP = new Color(40, 56, 104);
    private static final Color GLINT = new Color(255, 255, 255, 150);
    private static final Color EYE = new Color(76, 201, 240);
    private static final Color LEGS = new Color(62, 68, 104);
    private static final Color SHOE = new Color(130, 140, 190);
    private static final Color ANTENNA = new Color(255, 236, 160);
    private static final Color ANTENNA_STALK = new Color(160, 165, 195);
    private static final BasicStroke ANTENNA_STROKE = new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND);
    /** Le coursier cligne des yeux une fois par période (s). */
    private static final double BLINK_PERIOD = 3.2;

    private final GameLogger log = GameLogger.getInstance();
    private final EventBus events;
    private PlayerState state = new IdleState();
    private PlayerAbilities abilities = new BaseAbilities();
    private World world;
    private double x;
    private double y;
    private double vx;
    private double vy;
    private boolean onGround;
    private double coyoteTime;
    private double jumpBufferTime;
    private int airJumpsUsed;
    /** Plate-forme dynamique sous les pieds (le coursier suit ses déplacements), ou {@code null}. */
    private DynamicPlatform riding;
    private int facing = 1;
    private double invulnerableTime;
    private double fireCooldown;
    private double animationTime;
    private boolean dead;
    private boolean respawnReady;

    /** Coursier autonome (tests) : ses événements ne sont écoutés par personne. */
    public Player() {
        this(new EventBus());
    }

    /** @param events sujet sur lequel le coursier publie sauts, tirs, coups et mort */
    public Player(EventBus events) {
        this.events = Objects.requireNonNull(events, "events");
    }

    /** Place le coursier dans un monde, les pieds au point donné. */
    public void enterWorld(World newWorld, double footX, double footY) {
        this.world = Objects.requireNonNull(newWorld, "world");
        placeAt(footX, footY);
    }

    public void update(double dt, Input input) {
        animationTime += dt;
        invulnerableTime = Math.max(0, invulnerableTime - dt);
        fireCooldown = Math.max(0, fireCooldown - dt);
        jumpBufferTime = input.wasPressed(Action.JUMP) ? JUMP_BUFFER : Math.max(0, jumpBufferTime - dt);
        state.handleInput(this, input);
        state.update(this, dt);
    }

    /** Change d'état et trace la transition : {@code Player: IDLE -> RUNNING}. */
    public void setState(PlayerState next) {
        log.state("Player", state.name(), next.name());
        state = Objects.requireNonNull(next, "next");
        next.enter(this);
    }

    // ---------------------------------------------------------------- actions utilisées par les états

    public void run(int direction) {
        vx = direction * RUN_SPEED * abilities.speedMultiplier();
        if (direction != 0) {
            facing = direction > 0 ? 1 : -1;
        }
    }

    public void stop() {
        vx = 0;
    }

    public void jump() {
        if (!onGround && coyoteTime <= 0) {
            airJumpsUsed++; // saut en l'air (décorateur DoubleJump)
        }
        vy = JUMP_VELOCITY;
        onGround = false;
        coyoteTime = 0;
        jumpBufferTime = 0;
        events.publish(GameEvent.at(GameEvent.Type.PLAYER_JUMPED, getCenterX(), getBottom()));
    }

    /** Saut demandé récemment (tampon de saut). */
    public boolean wantsJump() {
        return jumpBufferTime > 0;
    }

    /** Au sol, vient de le quitter sans sauter (coyote time), ou dispose d'un saut en l'air. */
    public boolean canJump() {
        return onGround || coyoteTime > 0 || airJumpsUsed < abilities.extraJumps();
    }

    /** Saut à hauteur variable : relâcher la touche réduit la vitesse de montée. */
    public void cutJump() {
        if (vy < JUMP_CUT_VELOCITY) {
            vy = JUMP_CUT_VELOCITY;
        }
    }

    /** Rebond après avoir écrasé un ennemi. */
    public void bounce() {
        vy = STOMP_BOUNCE;
        onGround = false;
        coyoteTime = 0;
    }

    public boolean canFire() {
        return abilities.canShoot() && fireCooldown <= 0 && !dead;
    }

    /** Tire un projectile devant le coursier (nécessite le décorateur Blaster). */
    public void fire() {
        if (!canFire() || world == null) {
            return;
        }
        fireCooldown = FIRE_COOLDOWN;
        events.publish(GameEvent.at(GameEvent.Type.SHOT_FIRED, getCenterX(), y + HEIGHT / 2));
        double startX = facing > 0 ? x + WIDTH : x - 14;
        world.spawn(EntityFactory.createProjectile(startX, y + HEIGHT / 2, facing));
    }

    /** Gravité + déplacement avec collisions sur la grille de tuiles (axe X puis axe Y). */
    public void applyPhysics(double dt) {
        boolean wasOnGround = onGround;
        rideCarrier();
        double previousVy = vy;
        vy = Math.min(vy + GRAVITY * dt, MAX_FALL_SPEED);
        double impact = vy;
        moveHorizontally(vx * dt);
        // Vitesse moyenne sur le pas : trajectoire exacte, donc même saut à 30, 60 ou 240 images/s.
        moveVertically((previousVy + vy) / 2 * dt);
        if (onGround && !wasOnGround && impact > LANDING_EVENT_SPEED) {
            events.publish(GameEvent.at(GameEvent.Type.PLAYER_LANDED, getCenterX(), getBottom()));
        }
        coyoteTime = onGround ? COYOTE_TIME : Math.max(0, coyoteTime - dt);
        if (onGround) {
            airJumpsUsed = 0;
        }
    }

    /** Gravité sans collision (animation de mort). */
    public void applyGhostPhysics(double dt) {
        vy = Math.min(vy + GRAVITY * dt, MAX_FALL_SPEED);
        y += vy * dt;
    }

    void startDeathHop() {
        vx = 0;
        vy = -450;
        onGround = false;
    }

    void markRespawnReady() {
        respawnReady = true;
    }

    private void moveHorizontally(double dx) {
        if (dx == 0) {
            return;
        }
        x += dx;
        if (world.overlapsSolid(x, y, WIDTH, HEIGHT)) {
            x = dx > 0
                    ? Math.floor((x + WIDTH) / TILE) * TILE - WIDTH - EPSILON
                    : (Math.floor(x / TILE) + 1) * TILE + EPSILON;
            vx = 0;
        }
    }

    private void moveVertically(double dy) {
        onGround = false;
        riding = null;
        double previousBottom = y + HEIGHT;
        y += dy;
        double probe = dy >= 0 ? GROUND_PROBE : 0;
        if (world.overlapsSolid(x, y + probe, WIDTH, HEIGHT)) {
            if (dy >= 0) {
                y = Math.floor((y + probe + HEIGHT) / TILE) * TILE - HEIGHT - EPSILON;
                onGround = true;
            } else {
                y = (Math.floor(y / TILE) + 1) * TILE + EPSILON;
            }
            vy = 0;
        } else if (dy >= 0) {
            world.landingPlatform(x, WIDTH, previousBottom, y + HEIGHT + probe).ifPresent(this::landOn);
        }
    }

    /** Posé sur une plate-forme dynamique (traversable par-dessous). */
    private void landOn(DynamicPlatform platform) {
        y = platform.getY() - HEIGHT - EPSILON;
        vy = 0;
        onGround = true;
        riding = platform;
    }

    /** Suit la plate-forme sur laquelle il se tenait à l'image précédente. */
    private void rideCarrier() {
        if (riding == null) {
            return;
        }
        riding.stoodOn();
        moveHorizontally(riding.getDeltaX());
        y += riding.getDeltaY();
    }

    // ---------------------------------------------------------------- dégâts, mort, réapparition

    /**
     * Le coursier est touché : le bouclier absorbe le coup s'il est actif, sinon il meurt.
     *
     * @return vrai si le coup a coûté une vie
     */
    public boolean takeHit(String source) {
        if (dead || invulnerableTime > 0) {
            return false;
        }
        if (abilities.hasShield()) {
            log.collision("Player hit by " + source + " - absorbed by Shield");
            abilities = abilities.consumeShield();
            events.publish(GameEvent.at(GameEvent.Type.SHIELD_ABSORBED, getCenterX(), y + HEIGHT / 2));
            invulnerableTime = HIT_GRACE;
            vy = -250;
            return false;
        }
        log.collision("Player hit by " + source);
        return kill(source);
    }

    /**
     * Met le coursier hors service (ennemi, chute dans le vide) : il perd tous ses power-ups.
     *
     * @return faux s'il était déjà mort
     */
    public boolean kill(String cause) {
        if (dead) {
            return false;
        }
        dead = true;
        respawnReady = false;
        abilities.activePowerUps().forEach(p -> log.decorator(p.label() + " removed from Player (player died)"));
        abilities = new BaseAbilities();
        log.info("Player died (" + cause + ")");
        events.publish(GameEvent.at(GameEvent.Type.PLAYER_DIED, getCenterX(), y + HEIGHT / 2));
        setState(new DeadState());
        return true;
    }

    public void respawnAt(double footX, double footY) {
        dead = false;
        respawnReady = false;
        placeAt(footX, footY);
        invulnerableTime = RESPAWN_GRACE;
        log.entity("Player respawned at " + position());
        setState(new IdleState());
    }

    private void placeAt(double footX, double footY) {
        x = footX - WIDTH / 2;
        y = footY - HEIGHT;
        vx = 0;
        vy = 0;
        onGround = false;
        coyoteTime = 0;
        jumpBufferTime = 0;
        airJumpsUsed = 0;
        riding = null;
    }

    // ---------------------------------------------------------------- power-ups (Decorator)

    /** Enveloppe les capacités actuelles dans un nouveau décorateur et trace l'application. */
    public void applyPowerUp(PowerUpType type, double now) {
        PowerUpDecorator decorator = type.wrap(abilities, now);
        abilities = decorator;
        log.decorator(decorator.label() + " applied to Player (duration: "
                + PowerUpDecorator.seconds(decorator.duration()) + ") -> " + abilities.describe());
    }

    /** Retire les décorateurs arrivés à expiration (chacun trace son retrait). */
    public void expirePowerUps(double now) {
        abilities = abilities.expire(now);
    }

    // ---------------------------------------------------------------- rendu

    public void render(Graphics2D g, double now) {
        boolean blink = invulnerableTime > 0 && !dead && ((int) (animationTime * 12)) % 2 == 0;
        if (blink) {
            return;
        }
        // Étirement dans le sens du mouvement vertical (squash & stretch), ancré aux pieds.
        double stretch = dead ? 0 : Math.min(Math.abs(vy) / STRETCH_SPEED, MAX_STRETCH);
        double footX = x + WIDTH / 2;
        double footY = y + HEIGHT;
        AffineTransform saved = g.getTransform();
        g.translate(footX, footY);
        g.scale(1 - stretch, 1 + stretch);
        g.translate(-footX, -footY);
        try {
            drawCourier(g, now);
        } finally {
            g.setTransform(saved);
        }
    }

    /** Coursier dessiné tourné vers la droite (repère local), puis retourné s'il regarde à gauche. */
    private void drawCourier(Graphics2D g, double now) {
        Graphics2D s = (Graphics2D) g.create();
        try {
            s.translate(Math.round(x), Math.round(y));
            if (facing < 0) {
                s.translate(WIDTH, 0);
                s.scale(-1, 1);
            }
            double run = Math.min(Math.abs(vx) / RUN_SPEED, 1);
            drawLegs(s);
            drawBag(s);
            drawScarfTail(s, now, run);
            Sprites.shaded(s, new RoundRectangle2D.Double(0, 3, WIDTH, 22, 10, 10), dead ? BODY_DEAD : BODY);
            s.setColor(dead ? BODY_DEAD.darker() : SCARF);
            s.fill(new RoundRectangle2D.Double(-0.5, 16, WIDTH + 1, 3.5, 3, 3));
            drawVisor(s, now);
            drawAntenna(s, now, run);
        } finally {
            s.dispose();
        }
        abilities.drawEffects(g, getBounds(), facing, now);
    }

    private void drawLegs(Graphics2D g) {
        double legY = HEIGHT - 6;
        switch (state.name()) {
            case "RUNNING" -> {
                double swing = Math.sin(animationTime * 18) * 4;
                drawLeg(g, 4 + swing, legY);
                drawLeg(g, 13 - swing, legY);
            }
            case "JUMPING", "DEAD" -> {
                drawLeg(g, 3, legY - 2);
                drawLeg(g, 13, legY - 2);
            }
            default -> {
                drawLeg(g, 4, legY);
                drawLeg(g, 13, legY);
            }
        }
    }

    private static void drawLeg(Graphics2D g, double legX, double legY) {
        g.setColor(LEGS);
        g.fill(new Rectangle2D.Double(legX + 0.5, legY, 4, 5));
        g.setColor(SHOE);
        g.fill(new RoundRectangle2D.Double(legX, legY + 3.5, 6.5, 2.5, 2, 2));
    }

    /** Sacoche de livraison dans le dos. */
    private void drawBag(Graphics2D g) {
        Sprites.shaded(g, new RoundRectangle2D.Double(-5, 9, 9, 13, 4, 4), dead ? BODY_DEAD : BAG);
        g.setColor(Sprites.alpha(Sprites.OUTLINE, 120));
        g.draw(new Line2D.Double(-4.5, 13, 3.5, 13));
        g.setColor(dead ? BODY_DEAD : BUCKLE);
        g.fill(new Rectangle2D.Double(-2, 12, 3, 3));
    }

    /** Pan d'écharpe qui flotte derrière le coursier, plus long et plus agité quand il court. */
    private void drawScarfTail(Graphics2D g, double now, double run) {
        double length = 5 + 7 * run;
        double wave = Math.sin(now * (6 + 10 * run)) * (1 + run);
        Path2D tail = new Path2D.Double();
        tail.moveTo(2, 16);
        tail.quadTo(-length / 2, 15 + wave, -length, 16 + wave * 1.5);
        tail.lineTo(-length + 1, 19.5 + wave * 1.5);
        tail.quadTo(-length / 2, 19.5 - wave, 2, 19.5);
        tail.closePath();
        g.setColor((dead ? BODY_DEAD : SCARF).darker());
        g.fill(tail);
    }

    private void drawVisor(Graphics2D g, double now) {
        RoundRectangle2D visor = new RoundRectangle2D.Double(8, 7, 15, 8, 6, 6);
        g.setPaint(new GradientPaint(0, 7, VISOR_TOP, 0, 15, VISOR));
        g.fill(visor);
        Sprites.outline(g, visor);
        g.setColor(GLINT);
        g.draw(new Line2D.Double(10, 8.8, 13, 8.8));
        if (dead) {
            g.setColor(Color.RED);
            g.draw(new Line2D.Double(16.5, 9, 20, 12.5));
            g.draw(new Line2D.Double(20, 9, 16.5, 12.5));
            return;
        }
        Sprites.glow(g, 18.5, 11, 5.5, Sprites.alpha(EYE, 130));
        g.setColor(EYE);
        boolean blinking = now % BLINK_PERIOD < 0.12;
        g.fill(blinking ? new Rectangle2D.Double(16.5, 10.5, 4, 1) : new RoundRectangle2D.Double(16.5, 9, 4, 4, 1.5, 1.5));
    }

    /** Antenne penchée en arrière par la course, dont la pointe luit doucement. */
    private void drawAntenna(Graphics2D g, double now, double run) {
        double tipX = WIDTH / 2 - 3 * run;
        g.setColor(ANTENNA_STALK);
        g.setStroke(ANTENNA_STROKE);
        g.draw(new Line2D.Double(WIDTH / 2, 3, tipX, -2));
        if (!dead) {
            Sprites.glow(g, tipX, -2.5, 5, Sprites.alpha(ANTENNA, (int) (90 + 60 * Math.sin(now * 5))));
        }
        g.setColor(dead ? BODY_DEAD : ANTENNA);
        g.fill(new Ellipse2D.Double(tipX - 2, -4.5, 4, 4));
    }

    // ---------------------------------------------------------------- accesseurs

    public PlayerState getState() {
        return state;
    }

    public PlayerAbilities getAbilities() {
        return abilities;
    }

    public Rectangle2D getBounds() {
        return new Rectangle2D.Double(x, y, WIDTH, HEIGHT);
    }

    /** Boîte du joueur s'il est vivant (pour les ennemis qui le traquent). */
    public Optional<Rectangle2D> livingBounds() {
        return dead ? Optional.empty() : Optional.of(getBounds());
    }

    public String position() {
        return "(" + Math.round(x) + ", " + Math.round(y) + ")";
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getCenterX() {
        return x + WIDTH / 2;
    }

    public double getBottom() {
        return y + HEIGHT;
    }

    public double getVelocityY() {
        return vy;
    }

    public double getVelocityX() {
        return vx;
    }

    public boolean isOnGround() {
        return onGround;
    }

    public boolean isMoving() {
        return vx != 0;
    }

    public int getFacing() {
        return facing;
    }

    public boolean isDead() {
        return dead;
    }

    public boolean isRespawnReady() {
        return respawnReady;
    }

    public boolean isInvulnerable() {
        return invulnerableTime > 0;
    }
}
