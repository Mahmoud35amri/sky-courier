package tn.enicar.skycourier.world;

import java.awt.geom.Rectangle2D;
import java.util.Comparator;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;
import tn.enicar.skycourier.event.EventBus;
import tn.enicar.skycourier.event.GameEvent;
import tn.enicar.skycourier.logging.GameLogger;

/**
 * Racine du patron <b>Composite</b> : un niveau est un groupe qui contient d'autres groupes.
 * <pre>
 * Level 1
 *  ├── Terrain          (plates-formes)
 *  ├── Dynamic platforms (mobiles, fragiles)
 *  ├── Collectibles     (puces de données)
 *  ├── Power-ups        (objets bonus)
 *  ├── Enemies
 *  │    ├── Ground patrol   (Crawlers)
 *  │    └── Air squad       (Drones, Hunters)
 *  ├── Projectiles
 *  ├── Checkpoints      (drapeaux de réapparition)
 *  ├── Effects          (particules, feuille purement visuelle)
 *  └── ExitGate         (feuille directement sous la racine)
 * </pre>
 * Le niveau est aussi le {@link World} vu par ses composants : grille de tuiles solides pour les
 * collisions avec le décor, position du joueur, apparition de projectiles.
 */
public final class Level extends GameGroup implements World {

    /** Taille d'une tuile en pixels. */
    public static final int TILE = 32;
    /** Tolérance (px) sur la hauteur des pieds à l'image précédente pour se poser. */
    private static final double LANDING_TOLERANCE = 1.0;

    private final int number;
    private final String title;
    private final boolean[][] solid;
    private final double spawnX;
    private final double spawnY;

    private final GameGroup terrain = new GameGroup("Terrain");
    private final GameGroup dynamicPlatforms = new GameGroup("Dynamic platforms");
    private final GameGroup collectibles = new GameGroup("Collectibles");
    private final GameGroup powerUps = new GameGroup("Power-ups");
    private final GameGroup enemies = new GameGroup("Enemies");
    private final GameGroup projectiles = new GameGroup("Projectiles");
    private final GameGroup checkpoints = new GameGroup("Checkpoints");
    private final Effects effects = new Effects();
    private ExitGate exit;
    private Supplier<Optional<Rectangle2D>> playerTracker = Optional::empty;
    private EventBus events = new EventBus();
    private boolean exitWasLocked;

    public Level(int number, String title, boolean[][] solid, double spawnX, double spawnY) {
        super("Level " + number);
        if (solid.length == 0 || solid[0].length == 0) {
            throw new IllegalArgumentException("Level " + number + " : la carte est vide");
        }
        this.number = number;
        this.title = Objects.requireNonNull(title, "title");
        this.solid = new boolean[solid.length][];
        for (int row = 0; row < solid.length; row++) {
            this.solid[row] = solid[row].clone();
        }
        this.spawnX = spawnX;
        this.spawnY = spawnY;
        super.add(terrain);
        super.add(dynamicPlatforms);
        super.add(collectibles);
        super.add(powerUps);
        super.add(enemies);
        super.add(projectiles);
        super.add(checkpoints);
        super.add(effects);
    }

    /** Met à jour tout l'arbre du niveau, le niveau servant lui-même de {@link World}. */
    public void update(double dt) {
        update(dt, this);
        boolean locked = exit != null && exit.isLocked();
        if (exitWasLocked && !locked) {
            GameLogger.getInstance().level(getName() + " exit unlocked (guardian destroyed)");
            publish(GameEvent.at(GameEvent.Type.EXIT_OPENED, exit.getCenterX(), exit.getY()));
        }
        exitWasLocked = locked;
    }

    /** Relie le niveau au sujet du jeu : les événements de ses composants y sont publiés. */
    public void connectEvents(EventBus bus) {
        this.events = Objects.requireNonNull(bus, "bus");
    }

    @Override
    public void publish(GameEvent event) {
        events.publish(event);
    }

    public void setExit(ExitGate gate) {
        if (exit != null) {
            throw new IllegalStateException(getName() + " possède déjà une sortie");
        }
        exit = Objects.requireNonNull(gate, "gate");
        super.add(gate);
    }

    /** Branche le suivi du joueur (fourni par le jeu) sans dépendre de la classe Player. */
    public void trackPlayer(Supplier<Optional<Rectangle2D>> tracker) {
        this.playerTracker = Objects.requireNonNull(tracker, "tracker");
    }

    public boolean isExitReachedBy(Rectangle2D playerBounds) {
        return exit != null && !exit.isLocked() && exit.intersects(playerBounds);
    }

    @Override
    public boolean overlapsSolid(double x, double y, double width, double height) {
        int firstCol = (int) Math.floor(x / TILE);
        int lastCol = (int) Math.floor((x + width - 0.001) / TILE);
        int firstRow = (int) Math.floor(y / TILE);
        int lastRow = (int) Math.floor((y + height - 0.001) / TILE);
        for (int row = firstRow; row <= lastRow; row++) {
            for (int col = firstCol; col <= lastCol; col++) {
                if (isSolidTile(col, row)) {
                    return true;
                }
            }
        }
        return false;
    }

    /** Hors carte : murs à gauche/droite, ciel ouvert en haut, vide en bas (chute mortelle). */
    public boolean isSolidTile(int col, int row) {
        if (col < 0 || col >= getColumns()) {
            return true;
        }
        if (row < 0 || row >= getRows()) {
            return false;
        }
        return solid[row][col];
    }

    @Override
    public Optional<Rectangle2D> getPlayerBounds() {
        return playerTracker.get();
    }

    @Override
    public void spawn(Projectile projectile) {
        projectiles.add(projectile);
    }

    @Override
    public Optional<DynamicPlatform> landingPlatform(double x, double width, double previousBottom, double bottom) {
        return dynamicPlatforms.entitiesOf(DynamicPlatform.class)
                .filter(DynamicPlatform::isSolid)
                .filter(p -> x < p.getX() + p.getWidth() && x + width > p.getX())
                .filter(p -> previousBottom <= p.getY() + LANDING_TOLERANCE && bottom >= p.getY())
                .min(Comparator.comparingDouble(DynamicPlatform::getY));
    }

    public int getNumber() {
        return number;
    }

    public String getTitle() {
        return title;
    }

    public double getSpawnX() {
        return spawnX;
    }

    public double getSpawnY() {
        return spawnY;
    }

    public int getColumns() {
        return solid[0].length;
    }

    public int getRows() {
        return solid.length;
    }

    public double getWidthPx() {
        return getColumns() * (double) TILE;
    }

    public double getHeightPx() {
        return getRows() * (double) TILE;
    }

    public GameGroup getTerrain() {
        return terrain;
    }

    public GameGroup getDynamicPlatforms() {
        return dynamicPlatforms;
    }

    public GameGroup getCollectibles() {
        return collectibles;
    }

    public GameGroup getPowerUps() {
        return powerUps;
    }

    public GameGroup getEnemies() {
        return enemies;
    }

    public GameGroup getProjectiles() {
        return projectiles;
    }

    public GameGroup getCheckpoints() {
        return checkpoints;
    }

    public Effects getEffects() {
        return effects;
    }

    public ExitGate getExit() {
        return exit;
    }
}
