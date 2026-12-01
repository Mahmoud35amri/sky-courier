package tn.enicar.skycourier.enemy;

import tn.enicar.skycourier.world.World;

/**
 * Stratégie concrète : marche au sol et fait demi-tour devant un mur ou au bord du toit.
 */
public final class PatrolStrategy implements MovementStrategy {

    private final double speed;
    private int direction = -1;

    public PatrolStrategy(double speed) {
        this.speed = speed;
    }

    @Override
    public void move(Enemy enemy, World world, double dt) {
        double step = direction * speed * dt;
        double nextX = enemy.getX() + step;
        boolean wallAhead = world.overlapsSolid(nextX, enemy.getY(), enemy.getWidth(), enemy.getHeight() - 2);
        double footX = direction > 0 ? nextX + enemy.getWidth() - 1 : nextX;
        boolean groundAhead = world.overlapsSolid(footX, enemy.getY() + enemy.getHeight() + 1, 1, 2);
        if (wallAhead || !groundAhead) {
            direction = -direction;
        } else {
            enemy.moveBy(step, 0);
        }
    }
}
