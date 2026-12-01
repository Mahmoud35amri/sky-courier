package tn.enicar.skycourier.enemy;

import java.awt.geom.Rectangle2D;
import tn.enicar.skycourier.world.World;

/**
 * Stratégie concrète : fonce en ligne droite vers le joueur (traverse le décor).
 */
public final class ChaseStrategy implements MovementStrategy {

    private final double speed;

    public ChaseStrategy(double speed) {
        this.speed = speed;
    }

    @Override
    public void move(Enemy enemy, World world, double dt) {
        world.getPlayerBounds().ifPresent(target -> moveToward(enemy, target, dt));
    }

    private void moveToward(Enemy enemy, Rectangle2D target, double dt) {
        double dx = target.getCenterX() - enemy.getCenterX();
        double dy = target.getCenterY() - enemy.getCenterY();
        double distance = Math.hypot(dx, dy);
        if (distance < 1) {
            return;
        }
        double step = Math.min(distance, speed * dt);
        enemy.moveBy(dx / distance * step, dy / distance * step);
    }
}
