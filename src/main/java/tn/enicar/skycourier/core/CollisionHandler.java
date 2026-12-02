package tn.enicar.skycourier.core;

import java.awt.Color;
import java.awt.geom.Rectangle2D;
import java.util.List;
import tn.enicar.skycourier.audio.Sound;
import tn.enicar.skycourier.enemy.Enemy;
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
 * organisation interne (sous-groupes d'ennemis).
 */
public final class CollisionHandler {

    /** Tolérance (px) pour considérer qu'un contact par le dessus est un écrasement. */
    private static final double STOMP_TOLERANCE = 14;
    private static final Color CHIP_SPARK = new Color(76, 201, 240);
    private static final Color DEBRIS = new Color(220, 225, 240);
    private static final Color BLAST = new Color(255, 190, 60);
    private static final Color SCORE_TEXT = new Color(255, 236, 160);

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
                    .ifPresent(enemy -> {
                        log.collision(shot.getName() + " hit " + enemy.getName() + " (+" + enemy.getScoreValue() + ")");
                        shot.destroy("hit " + enemy.getName());
                        enemy.destroy("shot down");
                        game.addScore(enemy.getScoreValue());
                        Sound.STOMP.play();
                        level.getEffects().burst(enemy.getCenterX(), enemy.getCenterY(), BLAST, 18, 260);
                        level.getEffects().popup("+" + enemy.getScoreValue(), enemy.getCenterX(), enemy.getY(), SCORE_TEXT);
                        level.getEffects().shake(0.25);
                    });
        }
    }

    private void collectChips(Game game, Level level, Rectangle2D body) {
        for (DataChip chip : level.getCollectibles().entitiesOf(DataChip.class).filter(c -> c.intersects(body)).toList()) {
            log.collision("Player collected " + chip.getName() + " (+" + DataChip.POINTS + ")");
            chip.destroy("collected");
            game.addScore(DataChip.POINTS);
            Sound.CHIP.play();
            level.getEffects().burst(chip.getCenterX(), chip.getCenterY(), CHIP_SPARK, 10, 150);
            level.getEffects().popup("+" + DataChip.POINTS, chip.getCenterX(), chip.getY(), SCORE_TEXT);
        }
    }

    private void pickUpPowerUps(Game game, Level level, Player player, Rectangle2D body) {
        for (PowerUpItem item : level.getPowerUps().entitiesOf(PowerUpItem.class).filter(i -> i.intersects(body)).toList()) {
            log.collision("Player picked up " + item.getName() + " [" + item.getType() + "]");
            item.destroy("picked up");
            player.applyPowerUp(item.getType(), game.getPlayTime());
            Sound.POWER_UP.play();
            level.getEffects().burst(item.getCenterX(), item.getCenterY(), item.getType().getColor(), 20, 200);
            level.getEffects().popup(item.getType().getDisplayName(), item.getCenterX(), item.getY() - 4,
                    item.getType().getColor());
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
                enemy.destroy("stomped");
                player.bounce();
                game.addScore(enemy.getScoreValue());
                Sound.STOMP.play();
                level.getEffects().burst(enemy.getCenterX(), enemy.getY(), DEBRIS, 14, 200);
                level.getEffects().popup("+" + enemy.getScoreValue(), enemy.getCenterX(), enemy.getY() - 6, SCORE_TEXT);
                level.getEffects().shake(0.2);
            } else {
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
