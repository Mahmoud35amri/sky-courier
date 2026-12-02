package tn.enicar.skycourier.factory;

import tn.enicar.skycourier.boss.Warden;
import tn.enicar.skycourier.enemy.Crawler;
import tn.enicar.skycourier.enemy.Drone;
import tn.enicar.skycourier.enemy.Enemy;
import tn.enicar.skycourier.enemy.EnemyType;
import tn.enicar.skycourier.enemy.HoverStrategy;
import tn.enicar.skycourier.enemy.Hunter;
import tn.enicar.skycourier.enemy.PatrolStrategy;
import tn.enicar.skycourier.logging.GameLogger;
import tn.enicar.skycourier.platform.CrumblingPlatform;
import tn.enicar.skycourier.platform.MovingPlatform;
import tn.enicar.skycourier.powerup.PowerUpItem;
import tn.enicar.skycourier.powerup.PowerUpType;
import tn.enicar.skycourier.world.Checkpoint;
import tn.enicar.skycourier.world.DataChip;
import tn.enicar.skycourier.world.Entity;
import tn.enicar.skycourier.world.ExitGate;
import tn.enicar.skycourier.world.Level;
import tn.enicar.skycourier.world.Projectile;

/**
 * Patron <b>Factory</b> : point unique de création des entités du jeu.
 * <p>
 * Les clients ({@link LevelFactory}, le joueur pour ses tirs) demandent un <i>type</i>
 * ({@link EnemyType}, {@link PowerUpType}) et ne connaissent jamais les classes concrètes ni
 * leur configuration (taille, placement dans la tuile, stratégie de déplacement initiale).
 * Chaque création est tracée dans le log.
 */
public final class EntityFactory {

    private static final int TILE = Level.TILE;
    private static final double MOVING_RANGE = 3.0 * TILE;
    private static final double MOVING_SPEED = 60;

    private EntityFactory() {
    }

    /**
     * Crée un ennemi posé dans la tuile dont le coin supérieur gauche est ({@code tileX}, {@code tileY}).
     */
    public static Enemy createEnemy(EnemyType type, double tileX, double tileY) {
        Enemy enemy = switch (type) {
            case CRAWLER -> new Crawler(tileX + (TILE - Crawler.WIDTH) / 2.0, tileY + TILE - Crawler.HEIGHT,
                    new PatrolStrategy(Crawler.SPEED));
            case DRONE -> new Drone(tileX + (TILE - Drone.WIDTH) / 2.0, tileY + (TILE - Drone.HEIGHT) / 2.0,
                    new HoverStrategy(80, 60, 14));
            case HUNTER -> new Hunter(tileX + (TILE - Hunter.SIZE) / 2.0, tileY + (TILE - Hunter.SIZE) / 2.0,
                    Hunter.idleStrategy());
            case WARDEN -> new Warden(tileX + (TILE - Warden.WIDTH) / 2.0, tileY);
        };
        return traced(enemy, " [" + enemy.getStrategy().name() + "]");
    }

    public static PowerUpItem createPowerUp(PowerUpType type, double tileX, double tileY) {
        PowerUpItem item = new PowerUpItem(tileX + (TILE - PowerUpItem.SIZE) / 2.0,
                tileY + TILE - PowerUpItem.SIZE - 2, type);
        return traced(item, " [" + type + "]");
    }

    public static DataChip createChip(double tileX, double tileY) {
        return traced(new DataChip(tileX + (TILE - DataChip.SIZE) / 2.0, tileY + (TILE - DataChip.SIZE) / 2.0), "");
    }

    /** La balise de sortie repose sur le sol de la tuile et dépasse vers le haut. */
    public static ExitGate createExit(double tileX, double tileY) {
        return traced(new ExitGate(tileX, tileY + TILE - ExitGate.HEIGHT), "");
    }

    /** Le drapeau est centré dans la tuile et planté sur son sol. */
    public static Checkpoint createCheckpoint(double tileX, double tileY) {
        return traced(new Checkpoint(tileX + (TILE - Checkpoint.WIDTH) / 2.0, tileY + TILE - Checkpoint.HEIGHT), "");
    }

    /** Plate-forme mobile de {@code tiles} tuiles, en haut de sa tuile ; va-et-vient sur 3 tuiles. */
    public static MovingPlatform createMovingPlatform(double tileX, double tileY, int tiles) {
        MovingPlatform platform = new MovingPlatform(tileX, tileY, tiles * TILE,
                new HoverStrategy(MOVING_RANGE, MOVING_SPEED, 0));
        return traced(platform, " [" + platform.getStrategy().name() + "]");
    }

    /** Dalle fragile de {@code tiles} tuiles, en haut de sa tuile. */
    public static CrumblingPlatform createCrumblingPlatform(double tileX, double tileY, int tiles) {
        return traced(new CrumblingPlatform(tileX, tileY, tiles * TILE), "");
    }

    public static Projectile createProjectile(double x, double y, int direction) {
        return traced(new Projectile(x, y, direction), direction > 0 ? " [right]" : " [left]");
    }

    private static <T extends Entity> T traced(T entity, String details) {
        GameLogger.getInstance().entity("Created " + entity.getName() + " at " + entity.position() + details);
        return entity;
    }
}
