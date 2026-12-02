package tn.enicar.skycourier.core;

import java.awt.geom.Rectangle2D;
import java.util.List;
import tn.enicar.skycourier.enemy.Enemy;
import tn.enicar.skycourier.event.GameEvent;
import tn.enicar.skycourier.logging.GameLogger;
import tn.enicar.skycourier.player.Player;
import tn.enicar.skycourier.powerup.PowerUpItem;
import tn.enicar.skycourier.world.Checkpoint;
import tn.enicar.skycourier.world.DataChip;
import tn.enicar.skycourier.world.Entity;
import tn.enicar.skycourier.world.Level;
import tn.enicar.skycourier.world.Projectile;

/**
 * Détecte et résout les collisions importantes entre entités, et les trace dans le log.
 * Les groupes du Composite ({@link Level#getEnemies()}...) sont parcourus sans connaître leur
 * organisation interne (sous-groupes d'ennemis). Chaque résultat est publié comme
 * {@link GameEvent} : le son et les particules sont l'affaire des observateurs.
 */
public final class CollisionHandler {

    /** Tolérance (px) pour considérer qu'un contact par le dessus est un écrasement. */
    private static final double STOMP_TOLERANCE = 14;

    private final GameLogger log = GameLogger.getInstance();

    public void resolve(Game game) {
        Level level = game.getLevel();
        Player player = game.getPlayer();
        shootEnemies(game, level);
        if (player.isDead()) {
            return;
        }
        Rectangle2D body = player.getBounds();
        collectChips(game, level, body);
        pickUpPowerUps(game, level, player, body);
        reachCheckpoints(game, level, body);
        touchEnemies(game, level, player, body);
    }

    private void shootEnemies(Game game, Level level) {
        List<Enemy> enemies = level.getEnemies().entitiesOf(Enemy.class).toList();
        for (Projectile shot : level.getProjectiles().entitiesOf(Projectile.class).toList()) {
            enemies.stream()
                    .filter(Entity::isAlive)
                    .filter(enemy -> enemy.intersects(shot.getBounds()))
                    .findFirst()
                    .ifPresent(enemy -> shotHits(game, shot, enemy));
        }
    }

    private void shotHits(Game game, Projectile shot, Enemy enemy) {
        if (!enemy.isVulnerable()) {
            log.collision(shot.getName() + " deflected by " + enemy.getName());
            shot.destroy("deflected by " + enemy.getName());
            return;
        }
        log.collision(shot.getName() + " hit " + enemy.getName() + " (+" + enemy.getScoreValue() + ")");
        shot.destroy("hit " + enemy.getName());
        strike(game, enemy, "shot down", GameEvent.Type.ENEMY_SHOT, enemy.getCenterY());
    }

    /** Coup porté (tir ou écrasement) : points, puis l'événement qui correspond au résultat. */
    private static void strike(Game game, Enemy enemy, String cause, GameEvent.Type defeat, double eventY) {
        boolean destroyed = enemy.takeHit(cause);
        game.addScore(enemy.getScoreValue());
        GameEvent.Type type = !destroyed ? GameEvent.Type.BOSS_HIT
                : enemy.isBoss() ? GameEvent.Type.BOSS_DEFEATED : defeat;
        game.getEvents().publish(GameEvent.scored(type, enemy.getCenterX(), eventY, enemy.getScoreValue()));
    }

    private void collectChips(Game game, Level level, Rectangle2D body) {
        for (DataChip chip : level.getCollectibles().entitiesOf(DataChip.class).filter(c -> c.intersects(body)).toList()) {
            log.collision("Player collected " + chip.getName() + " (+" + DataChip.POINTS + ")");
            chip.destroy("collected");
            game.addScore(DataChip.POINTS);
            game.getEvents().publish(GameEvent.scored(GameEvent.Type.CHIP_COLLECTED,
                    chip.getCenterX(), chip.getCenterY(), DataChip.POINTS));
        }
    }

    private void pickUpPowerUps(Game game, Level level, Player player, Rectangle2D body) {
        for (PowerUpItem item : level.getPowerUps().entitiesOf(PowerUpItem.class).filter(i -> i.intersects(body)).toList()) {
            log.collision("Player picked up " + item.getName() + " [" + item.getType() + "]");
            item.destroy("picked up");
            player.applyPowerUp(item.getType(), game.getPlayTime());
            game.getEvents().publish(new GameEvent(GameEvent.Type.POWER_UP_TAKEN, item.getCenterX(), item.getCenterY(),
                    0, item.getType().getDisplayName(), item.getType().getColor()));
        }
    }

    private void reachCheckpoints(Game game, Level level, Rectangle2D body) {
        level.getCheckpoints().entitiesOf(Checkpoint.class)
                .filter(flag -> !flag.isActive() && flag.intersects(body))
                .toList()
                .forEach(game::reachCheckpoint);
    }

    private void touchEnemies(Game game, Level level, Player player, Rectangle2D body) {
        for (Enemy enemy : level.getEnemies().entitiesOf(Enemy.class).filter(e -> e.intersects(body)).toList()) {
            if (enemy.isStompable() && isStomp(player, enemy)) {
                log.collision("Player stomped " + enemy.getName() + " (+" + enemy.getScoreValue() + ")");
                player.bounce();
                strike(game, enemy, "stomped", GameEvent.Type.ENEMY_STOMPED, enemy.getY());
            } else if (enemy.isHarmful()) {
                game.hurtPlayer(enemy.getName());
                if (player.isDead()) {
                    return;
                }
            }
        }
    }

    /** Le coursier retombe sur le dessus de l'ennemi. */
    private static boolean isStomp(Player player, Enemy enemy) {
        return player.getVelocityY() > 0 && player.getBottom() - enemy.getY() < STOMP_TOLERANCE;
    }
}
